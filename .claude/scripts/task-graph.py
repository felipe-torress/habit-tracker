#!/usr/bin/env python3
"""Checks the dependencies between the tasks of a plan, and says what can run now.

    python3 .claude/scripts/task-graph.py --spec 05-name

It reads plan.md and state.json, and changes nothing. It prints:
- the graph, ready to paste in plan.md
- the order: the tasks in the same step do not depend on each other
- the tasks that can start now, together

Two tasks run together only when neither depends on the other, they touch different
files and at most one of them is large.
"""

import argparse
import json
import re
import sys
from pathlib import Path

SPECS = Path(__file__).resolve().parents[2] / "memory-bank" / "specs"
MAX_TOGETHER = 3


def read_tasks(plan):
    tasks = {}
    for part in re.split(r"^### (?=T-\d+)", plan, flags=re.M)[1:]:
        part = re.split(r"^## ", part, flags=re.M)[0]
        name = re.match(r"T-\d+", part).group()

        def field(label):
            found = re.search(rf"^- \*\*{label}:\*\*(.*?)(?=^- \*\*|^\s*$|\Z)", part, re.M | re.S)
            return " ".join(found.group(1).split()) if found else ""

        tasks[name] = {
            "title": part.split("\n")[0].partition("·")[2].strip(),
            "needs": re.findall(r"T-\d+", field("Depends on")),
            "touches": [path.rstrip("/") for path in re.findall(r"`([^`]+)`", field("Touches"))],
            "large": field("Size").lower().startswith("large"),
        }
    return tasks


def order(tasks):
    """The tasks in steps. What is left in a cycle comes back in the second value."""
    steps, placed = [], set()
    while len(placed) < len(tasks):
        step = [name for name in tasks if name not in placed and placed.issuperset(tasks[name]["needs"])]
        if not step:
            break
        steps.append(step)
        placed.update(step)
    return steps, [name for name in tasks if name not in placed]


def shared(a, b):
    return [x for x in a for y in b if x == y or x.startswith(y + "/") or y.startswith(x + "/")]


def graph(tasks):
    lines = ["```mermaid", "flowchart LR"]
    for name, task in tasks.items():
        title = task["title"].replace('"', "'")
        lines.append(f'  {name.replace("-", "")}["{name} · {title}"]')
    for name, task in tasks.items():
        lines += [f'  {need.replace("-", "")} --> {name.replace("-", "")}' for need in task["needs"]]
    return "\n".join(lines + ["```"])


def problems(tasks, plan):
    found = []
    for name, task in tasks.items():
        found += [f"{name} depends on {need}, which is not in the plan" for need in task["needs"] if need not in tasks]
        if not task["touches"]:
            found.append(f'{name} has no "Touches", so it runs alone')
    if not found or all("runs alone" in text for text in found):
        stuck = order(tasks)[1]
        if stuck:
            found.append(f"these tasks wait for each other: {', '.join(stuck)}")
    if len(tasks) > 1:
        drawn = {(f"T-{a}", f"T-{b}") for a, b in re.findall(r"^\s*T(\d+)\S*\s*-->\s*T(\d+)", plan, re.M)}
        written = {(need, name) for name, task in tasks.items() for need in task["needs"]}
        nodes = {f"T-{n}" for n in re.findall(r'^\s*T(\d+)\["T-', plan, re.M)}
        if drawn != written or nodes != set(tasks):
            found.append("the graph in plan.md does not match the tasks. Paste the one below")
    return found


def can_start(tasks, status):
    running = [name for name in tasks if status.get(name) == "in_progress"]
    chosen, waiting = [], []
    for name, task in tasks.items():
        if status.get(name, "pending") != "pending" or any(status.get(need) != "done" for need in task["needs"]):
            continue
        reason = ""
        for other in running + chosen:
            both = shared(task["touches"], tasks[other]["touches"])
            if both:
                reason = f"touches the same as {other}: {both[0]}"
            elif not task["touches"] or not tasks[other]["touches"]:
                reason = f'{other} is running, and one of them has no "Touches"'
            elif task["large"] and tasks[other]["large"]:
                reason = f"{other} is large too"
            if reason:
                break
        if not reason and len(running) + len(chosen) >= MAX_TOGETHER:
            reason = f"{MAX_TOGETHER} tasks at once is the limit"
        if reason:
            waiting.append(f"{name} waits: {reason}")
        else:
            chosen.append(name)
    return running, chosen, waiting


def main():
    parser = argparse.ArgumentParser(description="Checks the dependencies between the tasks of a plan.")
    parser.add_argument("--spec", required=True, help="folder of the spec, such as 05-name")
    folder = SPECS / parser.parse_args().spec
    if not (folder / "plan.md").is_file():
        print(f"PROBLEM: {folder.name} has no plan.md", file=sys.stderr)
        return 1

    # The examples of the template are comments, and are not tasks.
    plan = re.sub(r"<!--.*?-->", "", (folder / "plan.md").read_text(), flags=re.S)
    tasks = read_tasks(plan)
    if not tasks:
        print("PROBLEM: no task found in plan.md", file=sys.stderr)
        return 1

    found = problems(tasks, plan)
    for text in found:
        print(f"PROBLEM: {text}")
    if len(tasks) > 1:
        print(f"\n{graph(tasks)}")
    steps, stuck = order(tasks)
    print("\nOrder: " + ", then ".join(" + ".join(step) for step in steps))

    state = folder / "state.json"
    status = json.loads(state.read_text()).get("tasks", {}) if state.is_file() else {}
    running, chosen, waiting = can_start(tasks, status)
    if running:
        print(f"Running: {', '.join(running)}")
    if not stuck:
        print(f"Can start now: {', '.join(chosen) or 'nothing'}")
        for text in waiting:
            print(f"  {text}")
    return 1 if found else 0


if __name__ == "__main__":
    sys.exit(main())
