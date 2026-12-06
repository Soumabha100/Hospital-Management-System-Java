# Hospital Management System — Project Documentation

A console-based **Core Java 17** application for managing hospital **Patient** and **Doctor** master records using the **MVC + Repository** architecture, **in-memory collections** (`LinkedHashMap`), **formatted console tables**, and **local JSON file persistence** without any external libraries.

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Folder Structure](#2-folder-structure)
3. [Architecture & Design](#3-architecture--design)
4. [Step-by-Step File & Package Explanation](#4-step-by-step-file--package-explanation)
5. [Step-by-Step Execution Flows](#5-step-by-step-execution-flows)
6. [Local JSON Storage Format](#6-local-json-storage-format)
7. [Validation Rules & Error Handling](#7-validation-rules--error-handling)
8. [Java & OOP Concepts Demonstrated](#8-java--oop-concepts-demonstrated)
9. [How to Compile and Run](#9-how-to-compile-and-run)
10. [Known Limitations & Possible Extensions](#10-known-limitations--possible-extensions)

---

## 1. Project Overview

| Specification | Details |
| :--- | :--- |
| **Language** | Core Java 17 (Standard Library only; zero external JARs) |
| **Architecture** | MVC (Model–View–Controller) + Repository Pattern |
| **In-Memory Storage** | `LinkedHashMap<ID, T>` (fast ID lookup + insertion order) |
| **Local Persistence** | `data/patients.json` and `data/doctors.json` via `SimpleJson` |
| **User Interface** | Menu-driven console application with aligned ASCII tables |

### Core Capabilities
- **Create:** Register new patients and doctors with field validation and duplicate-ID protection.
- **Read:** View all patients/doctors in formatted console tables, or search a single record by ID.
- **Update:** Inspect existing details and replace a record with validated new fields.
- **Delete:** Remove a record by ID with clear feedback if the ID does not exist.
- **Persist Locally:** Automatically load saved JSON records on startup and save every change back to disk.

---

## 2. Folder Structure

```text
Hospital_Management_System/
├── Docs.md
├── data/                                   # Auto-created on first save
│   ├── patients.json                       # Saved patient records
│   └── doctors.json                        # Saved doctor records
└── src/
    ├── Main.java                           # Entry point (wires dependencies & starts UI)
    ├── interfaces/
    │   └── IRepository.java                # Generic CRUD contract
    ├── exceptions/
    │   ├── DuplicateErrorException.java    # Thrown when saving an existing ID
    │   └── RecordNotFoundException.java    # Thrown when an ID is missing
    ├── model/
    │   ├── Person.java                     # Abstract base class (shared fields & validation)
    │   ├── Patient.java                    # Patient entity (ailment, bloodGroup)
    │   └── Doctor.java                     # Doctor entity (specialization, roomNumber)
    ├── util/
    │   └── SimpleJson.java                 # Core Java JSON stringify & parse utility
    ├── repository/
    │   ├── InMemoryRepository.java         # Generic LinkedHashMap-backed CRUD engine
    │   ├── JsonFileRepository.java         # Adds JSON file load/save on top of InMemoryRepository
    │   ├── PatientRepository.java          # Patient JSON repository (data/patients.json)
    │   └── DoctorRepository.java           # Doctor JSON repository (data/doctors.json)
    ├── controller/
    │   └── HospitalController.java         # Coordinates UI requests with repositories
    └── view/
        └── ConsoleView.java                # Console menus, input prompts, tables & error display
```

---

## 3. Architecture & Design

The application separates responsibilities across four layers so each part has a single, clear job:

```mermaid
flowchart LR
    Main["Main.java\n(Startup & Wiring)"] --> View["ConsoleView\n(Menus, Input, Tables)"]
    View --> Controller["HospitalController\n(Use-case Coordinator)"]
    Controller --> Interface["IRepository<T, ID>\n(CRUD Contract)"]
    Interface -. implemented by .-> JsonRepo["JsonFileRepository\n(Load & Save JSON)"]
    JsonRepo --> MemRepo["InMemoryRepository\n(LinkedHashMap Storage)"]
    JsonRepo --> JsonUtil["SimpleJson\n(stringify & parse)"]
    JsonUtil --> Files["data/patients.json\ndata/doctors.json"]
    Controller --> Models["Person / Patient / Doctor\n(Domain Data & Validation)"]
```

| Layer | Package | Responsibility | What It Avoids |
| :--- | :--- | :--- | :--- |
| **View** | `view` | Reads user input, prints menus/tables, catches runtime errors to display cleanly | Accessing maps or JSON files directly |
| **Controller** | `controller` | Routes CRUD actions and turns empty `Optional` lookups into `RecordNotFoundException` | Console I/O (`Scanner` / `System.out`) or storage internals |
| **Repository** | `interfaces`, `repository` | Implements generic CRUD over `LinkedHashMap` and syncs changes to JSON files | Reading user input from the console |
| **Model** | `model` | Stores record data and enforces validation rules in setters | Printing to console or managing collections |
| **Utility / Exceptions** | `util`, `exceptions` | JSON text conversion (`SimpleJson`) and domain-specific error types | Business or UI logic |

---

## 4. Step-by-Step File & Package Explanation

### Step 1: `src/interfaces/IRepository.java`
Defines the generic CRUD contract `IRepository<T, ID>`, where:
- `T` is the entity type (`Patient` or `Doctor`).
- `ID` is the primary key type (`Integer`).

Methods declared:
- `void save(T entity)`
- `List<T> findAll()`
- `Optional<T> findById(ID id)`
- `void update(ID id, T entity)`
- `void delete(ID id)`

Using an interface allows `HospitalController` to depend on `IRepository` instead of concrete storage classes (Dependency Inversion).

---

### Step 2: `src/exceptions/`
Both custom exceptions extend `RuntimeException` (unchecked exceptions), so validation and domain failures bubble cleanly up to `ConsoleView`:
- **`DuplicateErrorException.java`**: Thrown when attempting to save a record whose ID already exists in the map.
- **`RecordNotFoundException.java`**: Thrown when searching, updating, or deleting an ID that does not exist.

---

### Step 3: `src/model/`
- **`Person.java`** (`abstract`):
  - Holds common fields: `private final int id`, `name`, `age`, and `phoneNo`.
  - `id` is `final` (immutable after creation, no setter).
  - The `protected` constructor sets `this.id = id` and delegates to `setName(name)`, `setAge(age)`, and `setPhone(phoneNo)` so validation runs at construction time as well as on updates.
  - Declares `public abstract String getRole();` and a concrete `summary()` method that calls `getRole()`.
- **`Patient.java`** (`extends Person`):
  - Adds `ailment` and `bloodGroup`.
  - Validates non-blank `ailment` and standard blood groups (`A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-`, case-insensitive, normalized to uppercase).
  - Overrides `getRole()` (`"PATIENT"`) and extends `summary()`.
- **`Doctor.java`** (`extends Person`):
  - Adds `specialization` and `roomNumber`.
  - Validates that neither field is null or blank.
  - Overrides `getRole()` (`"DOCTOR"`) and extends `summary()`.

---

### Step 4: `src/util/SimpleJson.java`
Because Core Java 17 has no built-in JSON parser, `SimpleJson` provides two lightweight helpers for flat JSON object arrays (`[{...}, {...}]`):
- **`stringify(List<Map<String, Object>> rows)`**:
  - Builds a nicely indented JSON array string.
  - Writes numbers and booleans unquoted (`101`, `28`) and wraps strings in double quotes with escaping (`\\`, `\"`, `\n`, `\r`, `\t`).
- **`parse(String json)`**:
  - Uses an inner character-by-character reader (`JsonCursor`) to walk through `[` ... `]`, read `{ ... }` objects, and extract `"key": value` pairs into `List<Map<String, String>>`.
  - Parsing character-by-character instead of splitting on `,` ensures values like `"Fever, \"mild\""` are read accurately without breaking.

---

### Step 5: `src/repository/`
1. **`InMemoryRepository<T, ID>`** (implements `IRepository<T, ID>`):
   - Uses `Map<ID, T> records = new LinkedHashMap<>()` to provide fast $O(1)$ ID lookup while keeping insertion order.
   - Accepts a `Function<T, ID> idExtractor` (for example, `Patient::getId`) in its constructor so generic code knows how to read the ID from any entity `T`.
   - `save(entity)`: Checks `records.containsKey(id)`; throws `DuplicateErrorException` if present, otherwise stores the entity.
   - `findAll()`: Returns `new ArrayList<>(records.values())` — a copy, so callers cannot mutate the internal map.
   - `findById(id)`: Returns `Optional.ofNullable(records.get(id))`.
   - `update(id, entity)`: Ensures `id` exists (`RecordNotFoundException` otherwise) and verifies `id.equals(idExtractor.apply(entity))` (`IllegalArgumentException` if mismatched) before replacing.
   - `delete(id)`: Calls `records.remove(id)` and throws `RecordNotFoundException` if nothing was removed.
2. **`JsonFileRepository<T, ID>`** (extends `InMemoryRepository<T, ID>`):
   - Adds `Path filePath`, `toMap` (`T -> Map<String, Object>`), and `fromMap` (`Map<String, String> -> T`).
   - Constructor calls `loadFromFile()` to read existing JSON records into the `LinkedHashMap` on startup.
   - Overrides `save`, `update`, and `delete` to call the parent method first (preserving all validation/duplicate checks) and then write the updated list to disk via `saveToFile()`.
3. **`PatientRepository`** & **`DoctorRepository`**:
   - Specialize `JsonFileRepository<Patient, Integer>` and `JsonFileRepository<Doctor, Integer>`.
   - Default paths are `data/patients.json` and `data/doctors.json` (plus an optional `Path` constructor for testing or custom file locations).
   - Map `Patient` and `Doctor` fields to/from `LinkedHashMap` and re-construct domain objects on load so validation still runs.

---

### Step 6: `src/controller/HospitalController.java`
Acts as the bridge between `ConsoleView` and the repositories:
- Holds `IRepository<Patient, Integer> patients` and `IRepository<Doctor, Integer> doctors` injected through its constructor.
- Exposes 10 clear operations:
  - Patient: `addPatient`, `getPatients`, `getPatient(int id)`, `updatePatient(int id, Patient)`, `deletePatient(int id)`
  - Doctor: `addDoctor`, `getDoctors`, `getDoctor(int id)`, `updateDoctor(int id, Doctor)`, `deleteDoctor(int id)`
- In `getPatient` and `getDoctor`, unwraps the `Optional` using `.orElseThrow(() -> new RecordNotFoundException(...))`.

---

### Step 7: `src/view/ConsoleView.java`
Handles all terminal interaction:
- **`start()`**: Displays the application banner and main menu (`1. Patient Management`, `2. Doctor Management`, `0. Exit`).
- **`patientMenu()` & `doctorMenu()`**: Provide sub-menus (`1. Add`, `2. View all`, `3. Search by ID`, `4. Update`, `5. Delete`, `0. Back`).
- **Input Helpers**:
  - `readInt(prompt)`: Reads a full line (`input.nextLine().trim()`) and parses it with `Integer.parseInt`, catching `NumberFormatException` to re-prompt safely (and avoiding leftover-newline bugs from `Scanner.nextInt()`).
  - `readText(prompt)`: Loops until a non-blank string is entered.
- **Table Formatting (`showPatients`, `showDoctors`, `fit`)**:
  - Prints bordered ASCII tables using `System.out.printf(...)`.
  - Uses `fit(text, maxWidth)` to truncate overly long strings with `...` so columns stay aligned.
- **Error Handling**: Wraps menu `switch` blocks in `try { ... } catch (RuntimeException ex)` and prints `"Error: " + ex.getMessage()`, keeping the app running after invalid input, duplicate IDs, or missing records.

---

### Step 8: `src/Main.java`
The composition root that starts the program:
1. Instantiates `PatientRepository` and `DoctorRepository` (which immediately load saved JSON data if present).
2. Passes them into `HospitalController`.
3. Opens `Scanner(System.in)` inside `try-with-resources` so it closes cleanly on exit.
4. Creates `ConsoleView(controller, scanner)` and calls `view.start()`.

---

## 5. Step-by-Step Execution Flows

### A. Application Startup (Loading Local Data)
1. `Main.main` creates `new PatientRepository()` and `new DoctorRepository()`.
2. `JsonFileRepository` checks if `data/patients.json` / `data/doctors.json` exists.
3. If found, `Files.readString(...)` reads the file, `SimpleJson.parse(...)` converts the JSON array into maps, and `fromMap` reconstructs each `Patient` / `Doctor` into the in-memory `LinkedHashMap`.
4. `ConsoleView.start()` prints the main menu and waits for input.

### B. Adding a Patient (Create + Persist)
1. User selects `1` (Patient Management) → `1` (Add).
2. `ConsoleView.addPatient()` prompts for ID, name, age, phone, ailment, and blood group.
3. `new Patient(...)` runs `Person` and `Patient` setter validations. If any rule fails, an `IllegalArgumentException` is thrown and caught by `patientMenu()`.
4. `controller.addPatient(patient)` calls `patients.save(patient)`.
5. `InMemoryRepository.save` checks for duplicate IDs (`DuplicateErrorException` if found) and inserts the record into the `LinkedHashMap`.
6. `JsonFileRepository.save` calls `saveToFile()`, creating `data/` if needed, stringifying all records via `SimpleJson.stringify(...)`, and writing `data/patients.json`.
7. `ConsoleView` prints `"Patient added successfully."`.

### C. Viewing Records as a Table (Read)
1. User selects `2` (View all).
2. `ConsoleView` calls `controller.getPatients()` (or `getDoctors()`).
3. `InMemoryRepository.findAll()` returns a fresh `ArrayList` preserving insertion order.
4. `ConsoleView.showPatients` / `showDoctors` prints the header border, formatted rows via `printf`, and bottom border.

Example table output:
```text
+------+--------------------+-----+------------+--------------------+-------+
| ID   | Name               | Age | Phone      | Ailment            | Blood |
+------+--------------------+-----+------------+--------------------+-------+
| 101  | Riya Sen           | 28  | 9876543210 | Fever              | B+    |
+------+--------------------+-----+------------+--------------------+-------+
```

### D. Updating and Deleting Records
- **Update:** `ConsoleView` first calls `controller.getPatient(id)` (which throws `RecordNotFoundException` immediately if missing) and displays the current summary. After collecting new values, it constructs a new `Patient`/`Doctor` with the same `id`, calls `controller.updatePatient(id, updated)`, replaces the entry in the map, and re-writes the JSON file.
- **Delete:** `ConsoleView` reads an ID, calls `controller.deletePatient(id)` (or `deleteDoctor(id)`), removes it from the map (or throws `RecordNotFoundException`), and re-writes the JSON file.

---

## 6. Local JSON Storage Format

### `data/patients.json`
```json
[
  {
    "id": 101,
    "name": "Riya Sen",
    "age": 28,
    "phoneNo": "9876543210",
    "ailment": "Fever",
    "bloodGroup": "B+"
  }
]
```

### `data/doctors.json`
```json
[
  {
    "id": 201,
    "name": "Dr. Mehta",
    "age": 45,
    "phoneNo": "9123456780",
    "specialization": "Cardiology",
    "roomNumber": "102"
  }
]
```

---

## 7. Validation Rules & Error Handling

| Input / Action | Rule Enforced | Error Behaviour |
| :--- | :--- | :--- |
| Menu choice / ID / Age | Must be a valid integer (`Integer.parseInt`) | Re-prompts: `"Enter a valid whole number."` |
| Text prompts in view | Must not be blank (`!value.isEmpty()`) | Re-prompts: `"This field cannot be blank."` |
| `name` | Non-null, non-blank (trimmed) | Throws `IllegalArgumentException` |
| `age` | Between `0` and `120` inclusive | Throws `IllegalArgumentException` |
| `phoneNo` | Matches `[0-9]{10}` (10 digits) | Throws `IllegalArgumentException` |
| `ailment`, `specialization`, `roomNumber` | Non-null, non-blank (trimmed) | Throws `IllegalArgumentException` |
| `bloodGroup` | `A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-` (case-insensitive) | Throws `IllegalArgumentException` |
| Duplicate ID on `save` | ID must not already exist in map | Throws `DuplicateErrorException` |
| Missing ID on `get` / `update` / `delete` | ID must exist in map | Throws `RecordNotFoundException` |
| Mismatched ID on `update` | `id` argument must match entity's `getId()` | Throws `IllegalArgumentException` |

All `RuntimeException`s thrown during a menu operation are caught inside `ConsoleView` and printed cleanly as `Error: <message>` without terminating the application.

---

## 8. Java & OOP Concepts Demonstrated

- **Encapsulation:** Private fields in `Person`, `Patient`, and `Doctor`, modified only through validated setters.
- **Abstraction:** `Person` is `abstract`; `IRepository<T, ID>` hides storage mechanics behind a contract.
- **Inheritance & Polymorphism:** `Patient` and `Doctor` extend `Person`, override `getRole()` and `summary()`, and reuse `InMemoryRepository` / `JsonFileRepository`.
- **Generics:** `IRepository<T, ID>`, `InMemoryRepository<T, ID>`, and `JsonFileRepository<T, ID>` work across any entity and key type.
- **Method References & Functional Interfaces:** `Patient::getId`, `Doctor::getId`, `toMap`, and `fromMap` passed as `Function`.
- **Collections & `Optional`:** `LinkedHashMap` for ordered ID storage, `ArrayList` defensive copies in `findAll()`, and `Optional` in `findById()`.
- **File I/O (`java.nio.file`):** `Path`, `Files.exists`, `Files.createDirectories`, `Files.readString`, and `Files.writeString`.
- **Dependency Injection:** Repositories are constructed in `Main` and injected into `HospitalController`, which is injected into `ConsoleView`.

---

## 9. How to Compile and Run

Run all commands from the project root (`Hospital_Management_System/`).

### macOS / Linux / Git Bash
```zsh
javac -d out $(find src -name "*.java")
java -cp out Main
```

### Windows PowerShell
```powershell
$files = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -d out $files
java -cp out Main
```

> **Tip:** Compiled `.class` files are placed in `out/`, and saved records are stored in `data/patients.json` and `data/doctors.json` relative to the directory from which you run `java`.

---

## 10. Known Limitations & Possible Extensions

- **Single-user local app:** Uses local JSON files without file locking, authentication, encryption, or audit logs (not intended for real patient data).
- **Future improvements you can add:**
  - Add an `Appointment` model linking a patient ID, doctor ID, `LocalDate`, and `AppointmentStatus` enum.
  - Add search-by-name (case-insensitive) and sorting (by age or name) in `HospitalController` and `ConsoleView`.
  - Ask for confirmation (`y/n`) before deleting a record.
  - Add JUnit 5 tests for models, `SimpleJson`, and `JsonFileRepository`.
  - Swap `JsonFileRepository` for a JDBC/SQLite repository later without changing `HospitalController` or `ConsoleView`.
