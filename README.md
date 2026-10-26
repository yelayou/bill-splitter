# Bill Splitter

A Java console application that tracks shared expenses in a group and settles balances with the fewest payments.

Built as part of the Obsidi Academy Java / Spring Boot full-stack bootcamp.

## Features

- Create up to 5 groups with 2–10 members each
- Add expenses split equally among everyone, equally among selected members, or by custom amounts
- View, edit and delete expenses
- See each member's net balance
- Settle up with the fewest possible payments

## Tech stack

- Java 21
- Maven
- JUnit 5
- Console UI (`java.util.Scanner`), data kept in memory

## Getting started

Requires Java 21+ and Maven.

```bash
git clone https://github.com/yelayou/bill-splitter.git
cd bill-splitter
mvn package
java -jar target/bill-splitter-1.0.0.jar
```

Run the tests with:

```bash
mvn test
```

## Project structure

```
src/main/java/com/billsplitter/
├── BillSplitterApp.java   // entry point
├── model/                 // Member, Group, Expense, Settlement, SplitStrategy
├── service/               // group, expense and settlement logic
├── ui/                    // console menus and input
└── util/                  // money formatting
src/test/java/com/billsplitter/   // JUnit 5 tests
docs/diagrams/                    // class diagram and user flows
```

## Design

### Class diagram

![Class diagram](docs/diagrams/class-diagram.png)

### User flows

![User flows](docs/diagrams/user-flow.png)
