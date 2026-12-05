# Iteration 3 – Clinic appointment system

Java 17+ with SQLite. Everything is saved in a SQLite database. The diagrams and OCL constraints are in the Iteration 3 report (PDF), not here.

## Folders

| Folder | Content |
|---|---|
| `src/` | Java sources |
| `lib/` | `sqlite-jdbc`, `slf4j` jars (no Maven/Gradle needed) |
| `data/` | sample CSV files |

## Build and run

From inside `Documentation/Iteration-3` (on Windows use `;` instead of `:`):

    javac -encoding UTF-8 -cp "lib/*" -d out src/*.java
    java --enable-native-access=ALL-UNNAMED -cp "out:lib/*" Main

## Database

* The file `clinic.db` is created in the folder you run from, with all tables (`Schema.java`). Nothing to install.
* Use another file with `-Dclinic.db=path/to/file.db`. To reset, stop the program and delete `clinic.db`.
* Data survives restarts, and IDs (`A1`, `P1`, `PT1`...) continue from the highest one stored.

### Loading the sample data

Run the program and use option 1 (Import from CSV) on these files, in this order, once each:

1. `data/availabilities.csv`
2. `data/booked_appointments.csv`
3. `data/waiting_list.csv`
4. `data/services.csv`

## How persistence is built

* **Data Mapper** (`*Mapper.java`): one mapper per object type moves it to and from its table, so domain classes contain no SQL.
* **Identity Map** (`AbstractMapper`): a row becomes an object only once, so the same id always gives the same object.
* **Foreign Key Mapping:** e.g. an appointment points to its patient, professional, clinic, service and slot.
* **Association Table Mapping:** `professional_specialty` (many-to-many).
* **Embedded Value:** an availability's `RecurrencePattern` is stored inside the `availability` row.
* **Transactions** (`Database.inTransaction`): booking, CSV import and creating an availability are all-or-nothing.
* The database also enforces some business rules: start before end, one live appointment per slot, no overlapping appointments for a professional, a referral names a specialty or a professional.

## Menu

1 Import CSV, 2 Export availabilities, 3 Make availability, 4 Search availability, 5 Book an appointment, 6 Register arrival, 7 Issue a referral, 8 Close an appointment, 9 Export to iCal, 0 Exit. Every change is saved immediately.

## iCal export (option 9)

* Export the appointments of a **professional**, a **patient** or a **referral type** (SPECIALIST or FOLLOW_UP), from an optional start date (default: today). `.ics` is added to the file name if missing.
* Cancelled appointments are left out. RAMQ numbers and other medical data are never exported, and patient names are left out of a professional's calendar.
* The domain uses the `CalendarExportGateway` interface (Gateway pattern), implemented by `ICalExportGateway`.

## The final video
https://drive.google.com/file/d/1w6KxtZhd9ZUvV5rp46E7XRIZe6Qa2NQT/view?usp=sharing
