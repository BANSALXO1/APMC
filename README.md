# APMC Mandi Crop Auction & Farmer Trading Management System

A college-level **Java console application** that simulates agricultural crop
registration, merchant participation, crop auctions and highest-bidder selection
for an Agricultural Produce Market Committee (APMC) mandi.

> **Project status:** setup phase. The repository currently contains project
> documentation and configuration only. Application modules are **not yet
> implemented**; the features listed below describe the planned scope.

---

## Project Overview

| Item | Detail |
| --- | --- |
| Project name | APMC Mandi Crop Auction & Farmer Trading Management System |
| Project type | Java Console-Based Application |
| Language | Java 17 or newer |
| Interface | Command-line (console menus) |
| Data storage | Local files (no database server) |
| Repository | `APMC` |

The system models the day-to-day workflow of a mandi: a farmer registers a crop
lot, the lot is announced for auction, registered merchants place bids during the
auction window, and the highest valid bid is selected to close the lot. The
application is built with Core Java and object-oriented design so that it can be
extended module by module during the semester.

## Problem Statement

In a traditional mandi, crop auctions are handled manually. Lot details, merchant
entries, bid amounts and final sale prices are recorded on paper or in scattered
spreadsheets. This causes:

- lost or duplicated lot records,
- disputes over which bid was highest,
- no reliable way to verify that a bidder was a registered merchant,
- difficulty in producing a simple transaction summary at the end of an auction day.

A console application that records lots, merchants and bids in one place, and that
selects the highest bidder using a defined rule, removes most of this manual
bookkeeping.

## Objectives

1. Model farmers, crops/lots, merchants and bids as clear object-oriented entities.
2. Provide a menu-driven console interface for each user role.
3. Register crop lots with crop name, quantity, minimum (reserve) price and farmer details.
4. Allow only registered merchants to participate in an auction.
5. Record bids in order and determine the highest bidder for a lot.
6. Persist records to files so data survives application restarts.
7. Handle invalid input and file errors gracefully instead of crashing.
8. Produce simple summaries (lots, bids, final sale price) for review.

## Features

Planned features, grouped by module. None of these are implemented yet.

**Crop lot registration**
- Add a crop lot with crop name, quantity (quintals), reserve price and farmer name.
- List all registered lots with their current status.

**Merchant participation**
- Register merchants with a unique merchant ID.
- Validate that a merchant exists before accepting a bid.
- List registered merchants.

**Auction and bidding**
- Open an auction for a selected lot.
- Accept bids from registered merchants until the auction is closed.
- Reject bids below the reserve price or below the current highest bid.

**Highest-bidder selection**
- Determine the winning merchant from the recorded bids.
- Mark the lot as sold with the final price, or unsold if no valid bid was received.

**Data handling**
- Save and load records through Java file handling.
- Graceful exception handling for missing files, malformed records and invalid input.

> **Not implemented yet:** user authentication, online payments, GST/invoicing,
> SMS or email notifications, a graphical interface and database integration are
> outside the current scope of this console application.

## Technology Stack

| Layer | Technology |
| --- | --- |
| Language | Java 17 or newer (JDK) |
| Paradigm | Core Java, Object-Oriented Programming (classes, inheritance, interfaces, encapsulation) |
| Data structures | Java Collections Framework (`ArrayList`, `HashMap`, `List`, `Map`) |
| Error handling | Exception handling (`try`/`catch`/`finally`, custom exceptions) |
| Persistence | Java File Handling (`java.io`, `java.nio.file`) |
| Build/run | `javac` and `java` from the JDK (command line) |
| Version control | Git, hosted on GitHub |

No external libraries or frameworks are required.

## Project Structure

Target layout for the application. The Java source tree is **not created yet**;
this section documents where code will live as modules are added.

```
APMC/
├── src/
│   └── apmc/
│       ├── Main.java              # entry point, console menu
│       ├── model/                 # Farmer, CropLot, Merchant, Bid
│       ├── service/               # registration, auction, bid evaluation
│       ├── storage/               # file read/write helpers
│       ├── exception/             # custom exceptions
│       └── util/                  # input validation, formatting
├── data/                          # runtime data files (tracked, no real personal data)
├── docs/                          # design notes and reports
├── README.md
├── .gitignore
└── .gitattributes
```

Files that currently exist in the repository:

- `README.md` — this document.
- `.gitignore` — excludes build output, IDE files, logs and secrets.
- `.gitattributes` — normalizes line endings for a Windows development machine.
- `data/.gitkeep` — keeps the data directory in version control while empty.

## Setup Instructions

1. **Install the JDK.** Install JDK 17 or newer (for example Eclipse Temurin or
   Oracle JDK) and confirm the installation:

   ```bash
   java -version
   javac -version
   ```

2. **Install Git** (already required for this repository) and clone it:

   ```bash
   git clone https://github.com/BANSALXO1/APMC.git
   cd APMC
   ```

3. **Open the project** in your preferred IDE (IntelliJ IDEA, Eclipse or VS Code
   with the Java extension), or work directly from a terminal.

4. **No dependency installation is needed** — the application uses only the JDK
   standard library.

## How to Run

Once the Java sources exist under `src/`, compile and run from the project root:

```bash
# Compile all sources into the excluded build directory
javac -d out $(find src -name "*.java")

# Run the console application
java -cp out apmc.Main
```

On Windows PowerShell, compile with:

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out apmc.Main
```

Expected result: an interactive console menu. **This command will only work after
`src/apmc/Main.java` has been implemented.** Until then, compilation reports that
the source files do not exist.

## Development Phases

| Phase | Scope | Status |
| --- | --- | --- |
| 0 | Environment setup, Git repository, documentation | In progress |
| 1 | Domain model: `Farmer`, `CropLot`, `Merchant`, `Bid` | Not started |
| 2 | Registration module: crop lots and merchants | Not started |
| 3 | Auction module: open auction, accept and validate bids | Not started |
| 4 | Highest-bidder selection and lot closure | Not started |
| 5 | File handling: save/load records, exception handling | Not started |
| 6 | Reporting: auction summaries and final sale results | Not started |
| 7 | Testing, documentation and final submission | Not started |

## Contributors

| Name | Role |
| --- | --- |
| BANSALXO1 | Developer — design, implementation, documentation |

Add further contributors here as the team grows.
