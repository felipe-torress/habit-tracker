# Examples of tests

These cases are illustrations, not facts about the app.

<example type="good" why="It checks what the person gets, and fails if the days are lost">
```kotlin
// C-4
@Test
fun `renaming a habit keeps the days already done`() = runTest {
    repository.saveHabit(id = "1", name = "Read")
    repository.markDone(habitId = "1", day = monday)

    repository.renameHabit(id = "1", name = "Read 10 pages")

    assertEquals(listOf(monday), repository.getDaysDone(habitId = "1"))
}
```
</example>

<example type="bad" why="It only checks that a function was called. It passes even if the days are lost">
```kotlin
@Test
fun `rename calls the repository`() = runTest {
    viewModel.onRename("Read 10 pages")

    assertEquals(1, repository.renameCalls)
}
```
</example>

<example type="bad" why="The expected value was copied from what the code returned, not from the spec">
```kotlin
// The spec says "1 habit left"
assertEquals("1 habits left", state.title)
```
</example>

<example type="bad" why="The spec does not say how many times to try. The test makes a rule out of a guess">
```kotlin
assertEquals(3, repository.saveAttempts)
```
</example>
