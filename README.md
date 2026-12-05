# DUTCHI — Bill Splitter

A Java console application that tracks shared expenses in a group and settles balances with the fewest payments. In the terminal, the app is called **DUTCHI**.

Built by **Yelayou Endale** as part of the Obsidi Academy Java / Spring Boot full-stack bootcamp.

## Features

- Create up to 5 groups with 2–10 members each
- Add expenses split equally among everyone, equally among selected members, or by custom amounts
- View, edit and delete expenses
- See each member's net balance
- Settle up with the fewest possible payments
- Colored terminal UI (Aura theme): breadcrumb headers, box-drawn tables and ✔ / ⚠ / ✖ status messages

### Preview

```txt
DUTCHI / WEEKEND TRIP / BALANCES
────────────────────────────────────────────────
TOTAL GROUP EXPENSES                     $450.00

NET BALANCE
┌────────┬─────────────┬─────────┐
│ MEMBER │ NET BALANCE │ STATUS  │
├────────┼─────────────┼─────────┤
│ Alex   │      +$7.50 │ is owed │
│ Sarah  │     +$87.50 │ is owed │
│ John   │     -$32.50 │ owes    │
│ David  │     -$62.50 │ owes    │
└────────┴─────────────┴─────────┘
```

## Tech stack

- Java 21
- Maven
- JUnit 5
- Console UI (`java.util.Scanner`), data kept in memory

## Prerequisites

- Java 21 or later
- Maven 3.9 or later (or the Maven bundled with IntelliJ IDEA)
- IntelliJ IDEA (optional; any IDE with Maven support works)

## Setup

1. **Clone the repository**

   ```bash
   git clone https://github.com/yelayou/bill-splitter.git
   cd bill-splitter
   ```

2. **Open the project in IntelliJ IDEA** (optional)

   Choose **File → Open** and select the cloned folder. IntelliJ detects `pom.xml` and imports it as a Maven project. If `src/test/java` is not marked as a test folder, open the Maven tool window and click **Reload All Maven Projects**.

## Running the application

The entry point is `com.billsplitter.BillSplitterApp`, which starts the console menu.

**From the terminal:**

```bash
mvn package
java -jar target/bill-splitter-1.0.0.jar
```

**From IntelliJ:** open `BillSplitterApp.java` and click the green ▶ next to `main`, then choose **Run**.

**Terminal tips:** the UI uses 24-bit ANSI colors and Unicode box-drawing characters, so it looks best in a dark terminal with UTF-8 encoding, such as IntelliJ's run window, iTerm2, macOS Terminal or Windows Terminal. If you see `?` instead of `─` or `✔`, set the terminal's encoding to UTF-8.

Follow the on-screen menus to create a group, add expenses and settle up. Press `Ctrl+D` (macOS/Linux) or `Ctrl+Z` then `Enter` (Windows) to exit at any prompt.

## Running tests

Unit tests are written with JUnit 5.

**From the terminal:**

```bash
mvn test                              # all tests
mvn test -Dtest=SettlementServiceTest # one test class
```

**From IntelliJ:** right-click the `src/test/java` folder or a test class and choose **Run 'All Tests'** / **Run '<TestClass>'**.

### What is tested

102 tests in 17 classes cover every package:

| Package | Tests | What they check |
|---|---|---|
| `model` | 19 | each split strategy, leftover cents, `Expense` and `Settlement` validation; one contract test runs the same checks on every `SplitStrategy` |
| `service` | 25 | creating groups (unique names, 2–10 members, max 5), adding, editing and deleting expenses, balances, and the greedy settle-up |
| `ui` | 50 | input retries, colors and icons, box tables, screen layout, and whole scripted menu sessions |
| `util` | 6 | money formatting |
| app | 2 | `main()` start-up and closed input |

The console UI is tested without typing: each test passes a `Scanner` over a String (for example `"1\nGroceries\n120\n1\n1\n0\n"`) into the menu, and the `OutputCapture` test helper redirects `System.out` and removes the color codes, so assertions match the text the user reads.

### Code coverage

Coverage is measured with [JaCoCo](https://www.jacoco.org/jacoco/). It is not in `pom.xml`, so run it by its full plugin name:

```bash
mvn clean org.jacoco:jacoco-maven-plugin:0.8.12:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.12:report
```

Then open `target/site/jacoco/index.html` in a browser. Current result: **96.8% of lines** and **89.4% of branches**. Most of what's left is defensive `catch` blocks that the UI's own validation makes unreachable.

**From IntelliJ:** right-click `src/test/java` and choose **More Run/Debug → Run 'All Tests' with Coverage**.

## Project structure

```
src/main/java/com/billsplitter/
├── BillSplitterApp.java   // entry point
├── model/                 // Member, Group, Expense, Settlement, SplitStrategy
├── service/               // group, expense and settlement logic
├── ui/                    // console screens, layout, tables and input
└── util/                  // money formatting
src/test/java/com/billsplitter/   // JUnit 5 tests, same packages as main, plus OutputCapture
docs/diagrams/                    // class diagram and user flows
```

## Design

### Class diagram

![Class diagram](docs/diagrams/class-diagram.png)

### User flows

![User flows](docs/diagrams/user-flow.png)

## Notes

- Data is stored in memory only; groups and expenses are lost when the program exits.
- Amounts are stored as whole cents (`long`) to avoid floating-point rounding errors, and displayed in Canadian dollar format.
- Settle up only suggests payments; it does not change anyone's balance.

## Contributing

Pull requests are welcome! For major changes, please open an issue first to discuss what you would like to change.

## License

Released under the [MIT License](LICENSE). Copyright (c) 2026 Yelayou Endale.

You are free to use, copy, modify and share this code, as long as the copyright notice and license text are kept.
