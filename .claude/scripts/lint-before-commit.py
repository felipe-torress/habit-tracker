#!/usr/bin/env python3
"""Runs the linter before an agent's commit, and blocks the commit if it fails.

Claude Code calls this before every shell command, as set in
.claude/settings.json. It does nothing unless the command is a `git commit` and
a Kotlin file changed. It does not build the app or run tests.
"""

import json
import os
import re
import subprocess
import sys
from pathlib import Path

COMMIT = re.compile(r"(?:^|[\s;&|(])git(?:\s+-\S+(?:\s+[^-\s]\S*)?)*\s+commit(?=[\s;&|)]|$)")
FOLDER = re.compile(r"""(?:\bcd|\bgit\s+-C)\s+("[^"]+"|'[^']+'|[^\s;&|]+)""")
LIMIT_SECONDS = 140
SHOWN = 20
BLOCK = 2


def git(folder, *args):
    result = subprocess.run(
        ["git", "-C", str(folder), *args], capture_output=True, text=True
    )
    return result.stdout if result.returncode == 0 else ""


def commit_folder(command, start):
    """The folder where the commit runs, following `cd` and `git -C`."""
    folder = Path(start)
    for match in FOLDER.finditer(command[: COMMIT.search(command).end()]):
        folder = folder / os.path.expanduser(match.group(1).strip("\"'"))
    return folder


def environment(root):
    """Finds Java 17 and the Android SDK when they are not set."""
    env = dict(os.environ)
    finder = Path("/usr/libexec/java_home")
    if finder.exists():
        found = subprocess.run([finder, "-v", "17"], capture_output=True, text=True)
        if found.returncode == 0:
            env["JAVA_HOME"] = found.stdout.strip()
    if "ANDROID_HOME" not in env and not (root / "local.properties").exists():
        for sdk in ("Library/Android/sdk", "Android/Sdk"):
            if (Path.home() / sdk).is_dir():
                env["ANDROID_HOME"] = str(Path.home() / sdk)
                break
    return env


def block(message):
    print(message, file=sys.stderr)
    return BLOCK


def run_linter(root, *options):
    return subprocess.run(
        ["sh", "gradlew", "ktlintCheck", "-q", "--continue", *options],
        cwd=root, env=environment(root), timeout=LIMIT_SECONDS,
        stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True,
    )


def errors(root):
    """The first errors in the linter's reports, one per line."""
    found = []
    for report in sorted(root.glob("*/build/reports/ktlint/**/*.txt")):
        text = re.sub(r"\x1b\[\d*m", "", report.read_text())
        found += re.findall(r"^.*\.kts?:\d+:\d+:.*$", text, re.MULTILINE)
    lines = [line.replace(f"{root}/", "") for line in found[:SHOWN]]
    if len(found) > SHOWN:
        lines.append(f"… and {len(found) - SHOWN} more")
    return "\n".join(lines)


def main():
    call = json.load(sys.stdin)
    command = call.get("tool_input", {}).get("command", "")
    if not COMMIT.search(command):
        return 0

    top = git(commit_folder(command, call.get("cwd") or os.getcwd()),
              "rev-parse", "--show-toplevel").strip()
    if not top or not (Path(top) / "gradlew").exists():
        return 0
    root = Path(top)

    changed = git(root, "status", "--porcelain", "--untracked-files=all")
    if not re.search(r'\.kts?"?$', changed, re.MULTILINE):
        return 0

    try:
        lint = run_linter(root)
        if lint.returncode != 0:
            # The linter plugin keeps reporting the errors of a file that was
            # deleted. Running everything again shows only the real ones.
            lint = run_linter(root, "--rerun-tasks")
    except subprocess.TimeoutExpired:
        return block(f"Commit blocked: the linter did not end in {LIMIT_SECONDS} seconds.")

    if lint.returncode == 0:
        return 0
    return block(
        "Commit blocked: the linter failed. Run `sh gradlew ktlintFormat`, fix what "
        "is left, add the files again and commit.\n\n"
        + (errors(root) or lint.stdout[:3000])
    )


if __name__ == "__main__":
    sys.exit(main())
