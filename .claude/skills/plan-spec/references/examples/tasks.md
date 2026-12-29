# Examples of tasks

These cases are illustrations, not facts about the app. The `…` shortens a path here. In
a plan, write the whole path, because `task-graph.py` compares them.

<example type="good">
### T-1 · Habits done are saved by day

- **Does:** the new table and its migration, and saving and reading what is done on
  a day.
- **Size:** large. New table and migration
- **Criteria:** C-1
- **Depends on:** nothing
- **Touches:** `data/src/main/java/…/database`, `data/src/main/java/…/repositories`

### T-2 · Home shows what is left today

- **Does:** the screen with its states, checking and unchecking, and the texts.
- **Size:** large. A whole new screen
- **Criteria:** C-1, C-2, C-4
- **Depends on:** T-1
- **Touches:** `app/src/main/java/…/ui/screens/home`, `app/src/main/res/values/strings.xml`

### T-3 · The reminder skips habits already done

- **Does:** the reminder checks what is done today before it appears.
- **Size:** small. One check, in one place
- **Criteria:** C-3
- **Depends on:** T-1
- **Touches:** `app/src/main/java/…/reminders`

T-2 and T-3 can be built at the same time: both need only T-1, and they touch
different files.
</example>

<example type="bad" why="Divided by layer. Nothing can be checked until the last one ends">
- T-1 · Create the entities
- T-2 · Create the repositories
- T-3 · Create the view models
- T-4 · Create the screens
- T-5 · Write the tests
</example>

<example type="bad" why="Two results in one commit, and the risk comes last">
- T-1 · Home, celebration and reminders
- T-2 · Change the database
</example>

<example type="bad" why="Both change the same screen file, so one would run over the other">
- T-2 · Home shows what is left. **Touches:** `…/home/HomeScreen.kt`
- T-3 · Home shows what is done. **Touches:** `…/home/HomeScreen.kt`. **Depends on:**
  nothing
</example>

<example type="bad" why="T-3 needs the table of T-1, and does not say so. It would start too early">
- T-1 · Habits done are saved by day. **Depends on:** nothing
- T-3 · The reminder skips habits already done. **Depends on:** nothing
</example>
