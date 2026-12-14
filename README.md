# Study room bookings: lecture demo

A small Java desktop app and Maven/JUnit exercise for the TUM Introduction to Programming (CIT5230000) guest lecture, 14 December 2026 at 17:00. Students can participate from the projected screen; only the presenter needs the project.

Open `pom.xml` as a Maven project in IntelliJ IDEA, select a JDK 17 or newer and language level 17, and allow Maven to import its dependencies. The existing IDE settings may initially request JDK 26. From the project root, run:

```sh
mvn test
java -cp target/classes com.woutwerkman.debuggingworkshop.BookingApp
```

Alternatively, run `BookingApp.main` from IntelliJ. Add whole-hour bookings, remove a selected booking, filter for morning starts, see the visible count, or clear all bookings. The list is in memory and resets when the app closes. `DatePeriod` holds the hours; `BookingStore` is the in-memory data access object. The morning filter uses the Stream API.

The checkout starts with the proposed **partial patch** and a passing starter suite. It intentionally still rejects one valid back-to-back booking: use [PRESENTER.md](PRESENTER.md) for the exercise and the four selectable states.
