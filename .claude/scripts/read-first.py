#!/usr/bin/env python3
"""Lists the files to read before using a skill.

    python3 .claude/scripts/read-first.py refine-spec
    python3 .claude/scripts/read-first.py refine-spec --spec NN-name
    python3 .claude/scripts/read-first.py --check

The lists are in .claude/read-first.json:
  always  read before starting
  spec    files of the spec's folder, shown with --spec
  when    read only if the reason applies. "optional" means the path may not
          exist yet
"""

import argparse
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LISTS = ROOT / ".claude" / "read-first.json"
SKILLS = ROOT / ".claude" / "skills"
SPECS = "memory-bank/specs"


def exists(path):
    return (ROOT / path).exists()


def show(skill, entry, spec):
    """Prints the list. Returns the problems found."""
    problems = []

    print(f"Read before starting {skill}:")
    for path in entry.get("always", []):
        print(f"- {path}")
        if not exists(path):
            problems.append(f"{path} does not exist")

    if spec:
        folder = f"{SPECS}/{spec}"
        if exists(folder):
            for name in entry.get("spec", []):
                missing = "" if exists(f"{folder}/{name}") else " (not created yet)"
                print(f"- {folder}/{name}{missing}")
        else:
            problems.append(f"{folder} does not exist")

    if entry.get("when"):
        print("\nRead only when it applies:")
    for item in entry.get("when", []):
        path = item["path"]
        missing = "" if exists(path) else " (does not exist yet)"
        print(f"- {path}{missing}: {item['reason']}")
        if missing and not item.get("optional"):
            problems.append(f"{path} does not exist")

    return problems


def check(lists):
    """Compares the lists with the files and the skills in the repository."""
    problems = []
    for skill, entry in lists.items():
        if not (SKILLS / skill / "SKILL.md").exists():
            problems.append(f"{skill}: there is no skill with this name")
        paths = list(entry.get("always", []))
        paths += [i["path"] for i in entry.get("when", []) if not i.get("optional")]
        problems += [f"{skill}: {p} does not exist" for p in paths if not exists(p)]
    for file in sorted(SKILLS.glob("*/SKILL.md")):
        if file.parent.name not in lists:
            problems.append(f"{file.parent.name}: has no list in {LISTS.name}")
    return problems


def main():
    parser = argparse.ArgumentParser(description="Lists the files to read before using a skill.")
    parser.add_argument("skill", nargs="?")
    parser.add_argument("--spec", help="folder of the spec, such as NN-name")
    parser.add_argument("--check", action="store_true", help="check every list")
    args = parser.parse_args()
    lists = json.loads(LISTS.read_text(encoding="utf-8"))

    if args.check:
        problems = check(lists)
        if not problems:
            print(f"{len(lists)} list(s) checked. No problem found.")
    elif args.skill in lists:
        problems = show(args.skill, lists[args.skill], args.spec)
    else:
        parser.error(f"choose one of: {', '.join(lists)}")

    for problem in problems:
        print(f"PROBLEM: {problem}", file=sys.stderr)
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main())
