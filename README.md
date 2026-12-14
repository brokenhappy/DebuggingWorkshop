# Study room bookings: lecture demo

[![Java tests](https://github.com/brokenhappy/DebuggingWorkshop/actions/workflows/tests.yml/badge.svg?branch=main)](https://github.com/brokenhappy/DebuggingWorkshop/actions/workflows/tests.yml)

A small Java desktop app and Maven/JUnit exercise for the TUM Introduction to Programming (CIT5230000) guest lecture, 14 December 2026 at 17:00. Students can participate from the projected screen; only the presenter needs the project.

Open `pom.xml` as a Maven project in IntelliJ IDEA, select a JDK 17 or newer and language level 17, and allow Maven to import its dependencies. The existing IDE settings may initially request JDK 26. From the project root, run:

```sh
mvn test
java -cp target/classes com.woutwerkman.debuggingworkshop.BookingApp
```

To check the window's close and save behavior, run `mvn -Dtest=BookingAppShutdownIT test` on a graphical desktop.

Alternatively, run `BookingApp.main` from IntelliJ. Add whole-hour bookings or up to three examples, remove a selected booking, filter by morning or afternoon start, or clear all bookings. The list is sorted by start time and shows the visible count and total hours. The examples are added to the current list; existing bookings are not replaced. `Booking` holds the hours and checks for overlaps; `BookingStore` is the in-memory data access object. The filter, ordering, and total use the Stream API.

Bookings load from `~/.study-room-bookings.csv` when the app opens. Click **Save location** to see the file path and **Save changes** to write them; if there are unsaved edits when closing, choose Yes to save, No to discard those edits, or Cancel to keep the window open. A failed save keeps the edits in the window. An invalid or unreadable saved file stops the app from opening without changing that file.

For a separate demo file, choose a path with the `booking.file` system property, for example:

```sh
java -Dbooking.file=/tmp/tum-room-demo.csv -cp target/classes com.woutwerkman.debuggingworkshop.BookingApp
```

The checkout contains the completed fix and a passing suite. Before presenting, run `sh demo-state.sh partial` to load the proposed partial patch and its passing starter suite. Use [PRESENTER.md](PRESENTER.md) for the exercise and the four selectable states.

The project uses [GitHub issues](https://github.com/brokenhappy/DebuggingWorkshop/issues) and [pull requests](https://github.com/brokenhappy/DebuggingWorkshop/pulls). GitHub Actions runs `mvn test` on pushes and pull requests.
