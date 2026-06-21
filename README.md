# 💾 BACS2063-ADT: Donation System

This repository contains the solution for the **BACS2063** course assignment, focusing on the implementation and application of **Abstract Data Types (ADT)** and algorithms.

The project is a **console-based Donation Management System** designed to demonstrate proficiency in data structure concepts by organizing, tracking, and managing donation records, donors, donees, volunteers, and events efficiently.

---

## ✨ Project Highlights

- **Course Context:** BACS2063 — Data Structures and Algorithms
- **Core Focus:** Practical implementation of several custom Abstract Data Types
- **Application:** A fully functional console-based system for managing donation activities across five subsystems:
  - Donor Management
  - Donee Management
  - Donation Management
  - Volunteer Management
  - Event Management

---

## 🧱 Data Structures Used

The system is built upon custom ADT implementations located in `src/adt/`. Each subsystem applies these structures to handle different data components:

| Data Component | ADT Implemented | Purpose in Donation System |
|---|---|---|
| Donation Records | Doubly Linked List, Array List, Array Stack | Store and manage individual donations; filter by donation type; display recent records in LIFO order |
| Donor Profiles | Doubly Linked List, Array List, Array Stack | CRUD operations, type-based filtering, summary reports, and reverse-order listing |
| Donee Profiles | Doubly Linked List, Array List, Array Stack | Manage donee records, link donations to donees, and generate ordered reports |
| Volunteer Profiles | Doubly Linked List, Array List, Array Stack | Maintain volunteer data, filter by type, and retrieve the most recently added volunteers |
| Events & Campaigns | Doubly Linked List, Array List | Manage event details, volunteer assignments, and event registration records |
| Event Registrations | Doubly Linked List | Track which volunteers are registered for which events |

### Custom ADT Implementations

| ADT | File | Key Features |
|---|---|---|
| **Array List** | `src/adt/ArrayList.java` | Dynamic resizing array; supports iteration, sorting, and indexed access |
| **Doubly Linked List** | `src/adt/DoublyLinkedList.java` | Bidirectional traversal; supports `where()` filtering and `orderBy()` sorting |
| **Array Stack** | `src/adt/ArrayStack.java` | LIFO structure for reverse-order display and recent-record retrieval |

---

## 📁 Project Structure

```
src/
├── adt/          # Custom ADT implementations (ArrayList, DoublyLinkedList, ArrayStack)
├── entity/       # Domain models (Donor, Donee, Donation, Event, Volunteer)
├── control/      # Business logic and application driver
├── boundary/     # Console user interface classes
├── dao/          # Data access layer and text-file persistence
└── utility/      # Shared helpers (scanner, messages, console colors)
```

---

## 🛠 Technology & Setup

This is a standalone console application built with Java and Apache Ant.

| Item | Details |
|---|---|
| **Main Language** | Java |
| **Build Tool** | Apache Ant (`build.xml`) |
| **IDE** | NetBeans (recommended) |
| **Persistence** | Plain text files in `src/dao/` |

### Installation and Building

**1. Clone the Repository**

```bash
git clone https://github.com/Waihong-dev/BACS2063-ADT.git
cd BACS2063-ADT
```

**2. Build and Run**

Using Apache Ant from the project root:

```bash
ant run
```

Or open the project in **NetBeans** and press **Run** (`F6`).

**3. Main Menu**

On launch, the application presents a main menu with access to all five management subsystems. Data is persisted automatically to text files under `src/dao/`.

---

## 📋 Requirements

- Java JDK 8 or later
- Apache Ant (included with NetBeans) or NetBeans IDE
