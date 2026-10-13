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
- Console UI (`java.util.Scanner`), data kept in memory

## Getting started

Requires Java 21+ and Maven.

```bash
git clone <your-repo-url>
cd bill-splitter
mvn package
java -jar target/bill-splitter-1.0.0.jar
```

## Project structure

```
src/main/java/com/billsplitter/
├── BillSplitterApp.java   // entry point
├── model/                 // Member, Expense, Group
├── service/               // expense and settlement logic
├── ui/                    // console menus and input
└── util/                  // money formatting
