# Examples of a solution

These cases are illustrations, not facts about the app.

<example type="good">
Home reads one stream of data, with today's date, the habits due today and what is
already done. When any of them changes, the stream sends a new list and Home
redraws. The screen never works out dates or decides what is done.

A new date restarts the query, so yesterday's checks disappear by themselves:

```kotlin
todayProvider.today.flatMapLatest { date ->
    combine(habits.dueOn(date), completions.doneOn(date)) { due, done -> … }
}
```
</example>

<example type="bad" why="It lists files, and does not say how it works">
Create HomeViewModel, HomeScreen and HomeUIState. Change NavHost. Add the strings.
</example>

<example type="bad" why="It is the final code. A mistake here would be copied without thinking, and nobody can review it">
```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor( … 120 lines … )
```
</example>

<example type="bad" why="It states as a fact something that was not checked">
The repository probably already saves the date, so we only need to read it.
</example>
