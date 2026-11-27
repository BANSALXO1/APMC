# APMC Mandi Auction & Billing System

Menu-driven Java console project for **Programming in Java (25CSE0202)**. It does
the normal work of an APMC mandi: farmers and traders register, farmers list
produce lots, traders bid on them, the auction is closed and a bill is printed
with mandi fee and commission.

**Status:** Phase 1 (core prototype) is done. Phase 2 work is listed at the end.

## Problem Statement

Crop auctions in a mandi still run on paper. Lot details, trader details, bid
amounts and final sale prices go into registers, and at the end of the day the
bill is worked out by hand. This causes some usual problems:

- lot and bid records get lost or written twice,
- there is no easy proof of which bid was the highest,
- nothing stops an unregistered person from bidding,
- mandi fee and commission are added by hand, so mistakes happen,
- all records of one mandi day are gone the next morning.

This program keeps all of it in one place. The auction rules and the bill
calculation are done in code, and everything is saved to text files so the next
run starts from where the last one stopped.

## Objectives & Scope

1. Register farmers and traders and give them simple IDs (`F1`, `T1`, ...).
2. Let a farmer add a lot with crop name, quantity in quintals and base price per quintal.
3. Accept bids only from registered traders, and only if the bid is above the base price and the current highest bid.
4. Close the auction, take the highest bid as the winning bid and mark the lot `SOLD`.
5. Print a bill: Produce Total + Mandi Fee (2%) + Commission (1.5%) = Net Payable.
6. Save and reload all data using plain CSV files in `data/`.
7. Use the Java topics from the syllabus: OOP, collections, exceptions and file handling.

**Not included:** GUI, database, login, online payment, GST invoice, SMS or email
alerts, auction timer and multi-day reports.

## Features (Phase 1)

| # | Menu option | What it does |
|---|---|---|
| 1 | Register Farmer | Takes name, phone and village, gives `F1`, `F2`, ... |
| 2 | Register Trader | Takes name, phone and shop name, gives `T1`, `T2`, ... |
| 3 | View Registered Users | Prints all users from one `List<User>` using `getRole()` |
| 4 | Add Produce Lot | Checks the farmer ID, quantity and base price, gives `L1`, `L2`, ... |
| 5 | List Active Lots | Shows open lots with the current highest bid |
| 6 | Place Bid | Rejects closed lots, unknown traders and bids that are too low |
| 7 | Close Auction & Generate Bill | Picks the winning bid, marks the lot `SOLD`, prints the bill |
| 8 | View Bills | Prints all bills generated so far |
| 9 | Exit | Saves all data before closing |

**Bill formula** (constants in `BillingService`):

```
Produce Total = quantity (quintals) x winning bid per quintal
Mandi Fee     = 2.0%   of Produce Total
Commission    = 1.5%   of Produce Total
Net Payable   = Produce Total + Mandi Fee + Commission
```

Money is always printed as `INR 2,500.00`. The rupee symbol is not used because
the Windows console does not show it on every code page.

## Technology Used

- Java 17 or newer (JDK only, no external libraries)
- Core Java and OOP: inheritance, encapsulation, polymorphism
- Collections Framework (`ArrayList`, `HashMap`)
- Custom checked exceptions and safe `Scanner` input
- File handling with `java.nio.file`
- Git and GitHub for version control

## Package & Class Structure

16 classes, one job each.

```
src/
└── com/apmc/
    ├── Main.java                          Starts the program, loads data, saves on exit
    ├── ui/
    │   ├── ConsoleMenu.java               Menu loop and all console output
    │   └── InputHelper.java               Safe input for int, positive double, text, phone
    ├── model/
    │   ├── User.java                      Abstract base: id, name, phone, getRole()
    │   ├── Farmer.java                    Extends User, adds village
    │   ├── Trader.java                    Extends User, adds shop name
    │   ├── ProduceLot.java                Lot details, status OPEN/SOLD, highest bid
    │   ├── Bid.java                       Bid amount per quintal and time
    │   └── Bill.java                      Bill fields and static formatInr(double)
    ├── exception/
    │   ├── InvalidBidException.java       Low bid, closed lot, or closing with no bids
    │   └── ResourceNotFoundException.java Unknown farmer, trader or lot ID
    ├── service/
    │   ├── UserService.java               Farmers and traders in HashMaps, getAllUsers()
    │   ├── AuctionService.java            addLot, listActiveLots, placeBid, closeAuction
    │   ├── BillingService.java            Fee rates, bill calculation, list of bills
    │   └── FileStorageService.java        loadAll() and saveAll() over the CSV files
    └── util/
        └── IdGenerator.java               F1/T1/L1/B1/BILL1 IDs, restored from saved data
```

### Where each rubric item appears

| Rubric item | Location |
|---|---|
| Inheritance | `User` → `Farmer`, `Trader` |
| Polymorphism | `User.getRole()` overridden; `getAllUsers()` prints both types |
| Encapsulation | Private fields with getters in every model class |
| Collections | `HashMap` in `UserService` and `AuctionService`, `ArrayList` in `BillingService` |
| Custom exceptions | `InvalidBidException`, `ResourceNotFoundException` |
| Safe input | `InputHelper` (parse with try/catch, retry, clean exit on end of input) |
| File handling | `FileStorageService` (CSV save/load, skips a bad line) |

## Data Files

Created in `data/` when the program exits and read back on startup. If there is
no saved record, there is no file, so the first run starts empty.

| File | Columns |
|---|---|
| `farmers.csv` | `id,name,phone,village` |
| `traders.csv` | `id,name,phone,shopName` |
| `bids.csv` | `bidId,lotId,traderId,amountPerQuintal,bidTime` |
| `lots.csv` | `lotId,farmerId,cropName,quantity,basePrice,status,highestBidId` |
| `bills.csv` | `billId,lotId,farmerId,traderId,crop,quantity,rate,total,fee,commission,net,date` |

Text input rejects commas, so no quoting is needed. Put only sample data in these
files, never real farmer or trader details.

## How to Compile & Run

Run these from the project root, the folder that contains `src`.

**Windows PowerShell**

```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out com.apmc.Main
```

**Git Bash, macOS or Linux**

```bash
javac -d out $(find src -name "*.java")
java -cp out com.apmc.Main
```

`out/` is ignored by Git, so compiled files never reach the repository.

## Current Status

**Phase 1 is complete.**

- All 16 classes compile with `javac` and need no external libraries.
- Registration, lot listing, bid rules, auction closing, billing, CSV save and
  reload, ID continuity after a restart and safe input all work in testing.
- Wrong input gives a short message and the menu comes back, never a stack trace.

## Pending Work (Phase 2)

- Bid history for each lot, and a "view all lots" option that also shows sold lots.
- Edit and delete records with a confirmation prompt.
- Search lots by crop and farmers by village.
- Day report: lots sold, total mandi fee and commission collected.
- Checks for duplicate phone numbers, and unit tests if time allows.

## Contributors

| Name | Role |
|---|---|
| BANSALXO1 | Design, coding and documentation |

Course: Programming in Java (25CSE0202).
