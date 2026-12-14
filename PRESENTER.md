# Presenter guide

TUM Introduction to Programming (CIT5230000), 14 December 2026, 17:00. The course began in October; the first supervised exercise was 1 December, and students are now in their team-project period. Assume they can read a short Java method, but do not assume familiarity with JUnit, breakpoints, pull requests, or CI. Students need no setup: project the IDE and invite answers aloud or on paper.

## Before the session

Open `pom.xml` in IntelliJ IDEA as a Maven project and import it. In File → Project Structure → Project, select a JDK 17 or newer and language level 17; the existing IDE settings may initially request JDK 26. Resolve dependencies and run `mvn test` once before the lecture. In IntelliJ, open `src/main/java/com/woutwerkman/debuggingworkshop/Booking.java`, `BookingStore.java`, and `src/test/java/com/woutwerkman/debuggingworkshop/BookingStoreTest.java`. Zoom the editor and test results for the room. Hide this guide and the `demo-states` directory from the projection during the challenge.

`Booking` holds the start and end hours. `BookingStore` is an in-memory data access object. Its `addBooking(booking)` checks existing bookings and **changes the list** only when the request is valid and does not overlap. Create a request with `new Booking(startHour, endHour)`. `stream().anyMatch(requested::overlaps)` checks existing bookings by calling `requested.overlaps(existing)` until one overlaps. The method returns `true` when the booking was added and `false` when rejected. The store accepts whole hours from 0 to 24 and requires start to be before end; 24 means midnight at the end of the day. The `overlaps` method fits on one screen.

Optionally launch `BookingApp.main` in IntelliJ, or run `mvn test` followed by `java -cp target/classes com.woutwerkman.debuggingworkshop.BookingApp`. The window can add or remove bookings, add examples without replacing the existing list, filter by morning or afternoon start, and clear the list. It shows bookings in start-time order, with a count and total hours for the visible entries; these operations use the Stream API. Clearing removes even bookings hidden by the filter. Bookings load from `~/.study-room-bookings.csv`; **Save location** shows the path, **Save changes** writes them, and closing with unsaved edits offers save, discard or cancel. For an isolated demo, run with `-Dbooking.file=/tmp/tum-room-demo.csv` (choose a path that does not already exist if you want an empty list). Switching demo states does not reset that file. In the partial state, the UI shares the intentionally incomplete check, so the opposite boundary will be rejected until the exercise fix is applied.

### Reliable demo states

From the project root, use the commands below. Each command **replaces the active `Booking.java` and `BookingStoreTest.java`**, including any live edits; save anything you want to keep first. IntelliJ should notice the file changes; if prompted, reload from disk. Run `mvn test` or use the green gutter icon by `BookingStoreTest` to run the suite. Stop any previous debug session and remove its breakpoint before resetting. The default checkout is `fixed`; load `partial` before presenting.

| State | Command | Expected result |
| --- | --- | --- |
| Original bug | `sh demo-state.sh original` | `mvn test`: 8 tests, 1 failure: `requestStartingAtExistingEndIsAllowed`, expected `true` but got `false`. |
| Green proposed patch | `sh demo-state.sh partial` | `mvn test`: 8 tests pass. Only the first `<=` has changed to `<`. |
| Patch plus missing test | `sh demo-state.sh partial-failing` | `mvn test`: 9 tests, 1 failure: `requestEndingAtExistingStartIsAllowed`, expected `true` but got `false`. |
| Complete fix | `sh demo-state.sh fixed` | `mvn test`: all 9 tests pass; both comparisons use `<`. |

For preflight, check all four states in order and reset to `partial` before presenting. The counts above include three persistence tests in `BookingFileTest` and one direct model test in `BookingTest`; running just `BookingStoreTest` gives 4 tests in the starter states and 5 once the missing test is added. The original and partial-failing states are intentionally red. The `partial-failing` snapshot is a recovery shortcut if typing the test live goes wrong; for the exercise, ask for the inputs before revealing or loading it. No Git operations are needed to switch states. If changing other parts of `Booking`, update the three corresponding snapshots too.

## Core exercise: 30 minutes

| Time | What to do |
| --- | --- |
| 0–3 min | Begin on `partial`. A student requests 11:00–12:00; an existing booking ends at 11:00. Back-to-back bookings should be allowed, genuine overlaps rejected. Show the original `requestedStart <= existingEnd && existingStart <= requestedEnd`. In the method, those values are `startHour`, `existing.endHour`, `existing.startHour`, and `endHour`; the proposed patch changes only the first `<=` to `<`. |
| 3–6 min | Run `BookingStoreTest`: all four starter tests are green. Show `requestStartingAtExistingEndIsAllowed` as the one example to copy. Explain: `@Test` marks a JUnit test; `assertTrue` checks that the result is true and fails otherwise, `assertFalse` checks for false, and `assertEquals` compares the expected and actual values. The test first adds an existing booking, then checks the request was added and the list contains two bookings. Other starter tests reject genuine overlaps and invalid bookings. Green means these tests passed, not that every possible case was checked. |
| 6–7 min | Give pairs exactly one minute: **“What input would make you reject this patch?”** They can talk or write; no computer is needed. |
| 7–10 min | Ask for the existing and requested start and end hours and the expected result before showing the assertion. Elicit request 10:00–11:00, existing booking 11:00–12:00; `addBooking` should return `true` and add it. Draw the intervals if helpful. |
| 10–13 min | Copy the example test and type the new test below. Explain that its name describes the case, while the assertions check the return value and the changed list. |
| 13–15 min | Run the new test: it fails with expected `true`, actual `false`. Run the full suite if useful: 9 tests, 1 failure. |
| 15–20 min | Debug the failing test as described below. Ask a student which comparison gives the wrong result and why. |
| 20–24 min | Change the second `<=` to `<`, stop debugging and rerun the full suite. All 9 tests pass, including the genuine-overlap tests. |
| 24–28 min | Show [issue #1](https://github.com/brokenhappy/DebuggingWorkshop/issues/1) and [pull request #4](https://github.com/brokenhappy/DebuggingWorkshop/pull/4). Explain the reviewer and CI in the context of the team project. |
| 28–30 min | Ask the final question at the end of this guide; invite one or two answers. |

The example already in the starter suite is:

```java
@Test
void requestStartingAtExistingEndIsAllowed() {
    BookingStore store = new BookingStore();
    assertTrue(store.addBooking(new Booking(10, 11)));

    assertTrue(store.addBooking(new Booking(11, 12)));
    assertEquals(2, store.getBookings().size());
}
```

After students supply the missing inputs and expected result, type this inside `BookingStoreTest`:

```java
@Test
void requestEndingAtExistingStartIsAllowed() {
    BookingStore store = new BookingStore();
    assertTrue(store.addBooking(new Booking(11, 12)));

    assertTrue(store.addBooking(new Booking(10, 11)));
    assertEquals(2, store.getBookings().size());
}
```

To run just that test from a terminal instead of the gutter, use:

```sh
mvn -Dtest='BookingStoreTest#requestEndingAtExistingStartIsAllowed' test
```

### Debug in IntelliJ IDEA

1. In `Booking.java`, click the gutter beside `return startHour < existing.endHour && existing.startHour <= endHour;` inside `overlaps` to add **one line breakpoint**. A breakpoint pauses execution before that line runs so the current values can be inspected.
2. Click the gutter icon beside `requestEndingAtExistingStartIsAllowed` and choose **Debug**. The first call adds the existing booking without reaching the breakpoint because the list is empty; the second call pauses on the overlap line. Open the Debug tool window's **Variables** view if it is not already visible.
3. Expand `this` (the request) and `existing` in Variables. Read `this.startHour = 10`, `this.endHour = 11`, `existing.startHour = 11`, and `existing.endHour = 12`. Ask a student which comparison gives the wrong result. With these values, `10 < 12` is true and `11 <= 11` is also true. The second comparison treats touching endpoints as an overlap; `11 < 11` should be false. The method therefore rejects instead of adding the request.
4. Stop the debug session and remove the breakpoint. Replace the **second** `<=` with `<`. Run `BookingStoreTest` via the test class gutter icon (5 tests pass) or the full suite with `mvn test` (9 tests pass).

### Connect to the team project (4 minutes)

Open [issue #1](https://github.com/brokenhappy/DebuggingWorkshop/issues/1) and [pull request #4](https://github.com/brokenhappy/DebuggingWorkshop/pull/4). The pull request uses the earlier integer-parameter API, but illustrates the same boundary comparison. A pull request proposes changes for a teammate to review before merging; the reviewer checks the code and tests. GitHub Actions is the CI service and runs `mvn test` on pushes and pull requests. Show the pull request’s changes and checks, and connect this feedback loop to the students’ team project.

## Optional pair exercise: 15 additional minutes

After the core exercise, reset with `sh demo-state.sh partial` and show only the starter test and the partial method. Pairs can work on paper, explain their code to each other, or volunteer to type at the projected computer. They do not need an IDE or accounts.

| Time | Activity |
| --- | --- |
| 0–3 min | Pairs describe the two touching intervals and agree on the existing booking, requested booking and expected return value. |
| 3–7 min | Each pair writes the missing JUnit test, copying the prewritten example's shape. Partners check the order of the calls, arguments and assertions together. |
| 7–10 min | Invite a pair to dictate or type the test. Run it against the partial patch and confirm the failure. |
| 10–13 min | Pairs explain which comparison causes the failure using the four variable values; use the debugger if needed. |
| 13–15 min | Change the second comparison to `<` and run the entire suite, including the genuine-overlap case. |

What evidence would you give a teammate that this fix is ready to merge?
