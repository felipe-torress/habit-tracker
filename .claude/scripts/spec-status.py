#!/usr/bin/env python3
"""Shows where every spec is, reading state.json from all the branches.

    python3 .claude/scripts/spec-status.py
    python3 .claude/scripts/spec-status.py --fetch

It only reads. When a spec is in more than one branch, the state in the spec's own
branch counts, and then the newest one.
"""

import argparse
import json
import subprocess
import sys

SPECS = "memory-bank/specs"
EXECUTION = ("implement", "review", "validate")


def git(*args):
    result = subprocess.run(["git", *args], capture_output=True, text=True)
    return result.stdout if result.returncode == 0 else ""


def branches():
    refs = git("for-each-ref", "--format=%(refname)", "refs/heads", "refs/remotes")
    return [ref for ref in refs.split("\n") if ref and not ref.endswith("/HEAD")]


def states(ref):
    for path in git("ls-tree", "-r", "--name-only", "--full-tree", ref, SPECS).split("\n"):
        if path.endswith("/state.json"):
            try:
                yield json.loads(git("show", f"{ref}:{path}"))
            except json.JSONDecodeError:
                print(f"PROBLEM: {ref}:{path} is not valid JSON", file=sys.stderr)


def main():
    parser = argparse.ArgumentParser(description="Shows where every spec is.")
    parser.add_argument("--fetch", action="store_true", help="get the remote branches first")
    if parser.parse_args().fetch:
        fetch = subprocess.run(["git", "fetch", "--all", "--quiet"], capture_output=True, text=True)
        if fetch.returncode:
            print("PROBLEM: could not fetch. Remote branches may be old.", file=sys.stderr)

    newest = {}
    for ref in branches():
        for state in states(ref):
            own = ref.endswith(f"/{state.get('branch')}")
            rank = (own, state.get("updated_at") or "")
            name = state.get("spec", "?")
            if name not in newest or rank > newest[name][0]:
                newest[name] = (rank, ref, state)

    if not newest:
        print("No spec found in any branch.")
        return 0

    running, finished = [], []
    for name, (_, ref, state) in sorted(newest.items()):
        if state.get("status") == "done":
            finished.append(name)
            continue
        merged = state.get("approvals", {}).get("pull_request")
        print(f"{name}: {state.get('phase')}, {state.get('status')}")
        print(f"  branch: {ref.split('/', 2)[2]}")
        print(f"  next: {state.get('next_step')}")
        if state.get("phase") in EXECUTION and not merged:
            running.append(name)

    if finished:
        print(f"\nFinished: {', '.join(finished)}")
    print(f"\nIn execution: {len(running)}" + (f" ({', '.join(running)})" if running else ""))
    return 0


if __name__ == "__main__":
    sys.exit(main())
