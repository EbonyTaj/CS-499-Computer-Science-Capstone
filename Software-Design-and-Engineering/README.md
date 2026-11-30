# Software Design and Engineering

## Android Inventory Management Application

**Developer:** Ebony Anderson, PMP®  
**Institution:** Southern New Hampshire University  
**Course:** CS 499 – Computer Science Capstone  
**Original Course:** CS 360 – Mobile Architecture and Programming  
**Enhancement:** Software Design and Engineering  

## Project Overview

The Android Inventory Management Application allows users to create
an account, log in, and manage inventory records using a mobile
interface. The application uses SQLite for local data storage and
supports optional SMS alerts for low inventory.

I selected this project because it provided an opportunity to
improve an existing application rather than develop a new one.
My goal was to make the application easier to maintain, test,
and modify without disrupting its existing functionality.

## Problem and Solution

The original InventoryFragment.java handled multiple responsibilities,
including user interaction, input validation, and database operations.

Combining these responsibilities made the application more difficult
to maintain and test independently.

To address this problem, I introduced separate repository and
validation classes and refactored the inventory interface to use
these components.

## Key Enhancements

| Component | Improvement |
|---|---|
| InventoryFragment.java | Refactored to separate responsibilities |
| InventoryRepository.java | Introduced a dedicated inventory data access layer |
| InventoryValidator.java | Centralized item name and quantity validation |
| InventoryValidatorTest.java | Added 11 automated validation tests |
| Error handling | Improved handling of invalid input and integer overflow |
| Database operations | Preserved existing inventory functionality and persistence |

## Software Design Principles

- Separation of concerns
- Modular software architecture
- Maintainability and reusability
- Input validation and defensive programming
- Automated unit testing
- Regression testing
- Scope management

## Application Architecture

The enhanced application separates inventory responsibilities
into distinct components:

    InventoryFragment
        |
        +-- InventoryValidator
        |       Input validation
        |
        +-- InventoryRepository
                |
                +-- DatabaseHelper
                        |
                        +-- SQLite Database

This structure makes it easier to identify where problems originate
and modify individual components without unnecessarily affecting
unrelated functionality.

## Technologies and Tools

- Java
- Android Studio
- Android SDK
- SQLite
- Gradle
- JUnit 4
- XML
- PowerShell
- GitHub

## Testing and Verification

### Original Enhancement Testing

| Test Category | Result |
|---|---|
| Inventory validation unit tests | 11 of 11 passed |
| Functional and persistence tests | 7 of 7 passed |
| SMS alert generation | Passed |
| End-to-end SMS delivery | Not independently verified |

### Final Publication Verification

Additional verification was completed on November 29, 2026.

| Verification | Result |
|---|---|
| Original source file integrity | 51 of 51 matched |
| Enhanced source file integrity | 54 of 54 matched |
| Original application build | Successful |
| Enhanced application build | Successful |
| Enhanced application unit tests | 12 of 12 passed |
| Unit test failures, errors, or skipped tests | 0 |

SHA-256 hashing was used to verify that the publication source
files matched their respective archived source files.

Preliminary security screening was also performed before publication.
This screening was not a comprehensive security audit.

The final verification did not repeat the earlier device-based
functional tests.

## Project Documentation

- [Enhancement Narrative](Documentation/Software_Design_and_Engineering_Narrative.pdf)
- [Software Testing Report](Documentation/Software_Design_and_Engineering_Testing_Report.pdf)

## Source Code

- [Original Source Code](Original-Source-Code/)
- [Enhanced Source Code](Enhanced-Source-Code/)

## Testing Evidence

| Evidence | Screenshot |
|---|---|
| Automated unit testing | [View results](Testing-Evidence/InventoryValidator_UnitTest_Results.png) |
| Invalid quantity validation | [View results](Testing-Evidence/Invalid_Quantity_Validation.png) |
| Inventory data persistence | [View results](Testing-Evidence/Inventory_DataPersistence_Results.png) |
| Inventory edit persistence | [View results](Testing-Evidence/Inventory_EditPersistence_Results.png) |
| Inventory delete persistence | [View results](Testing-Evidence/Inventory_DeletePersistence_Results.png) |
| SMS alert generation | [View results](Testing-Evidence/SMS_Regression_Test_Results.png) |

### Application Preview

![Inventory input validation](Testing-Evidence/Invalid_Quantity_Validation.png)

## Build and Test Instructions

Open either source code directory as an Android Studio project.

The Android SDK and a compatible Java development environment
must be installed and configured.

To build the application on Windows:

```powershell
.\gradlew.bat assembleDebug --no-daemon
```

To build the enhanced application and execute its local unit tests:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest --no-daemon
```

## Scope and Limitations

This enhancement focuses on software design and engineering.
The existing database schema was intentionally preserved so that
database improvements could be addressed in a separate capstone
enhancement.

These historical source versions should not be treated as
production-ready applications. Password storage and database
security improvements are addressed in the separate Databases
enhancement.

SMS alert generation was verified, but delivery to a separate
device was not independently confirmed.

## Professional Reflection

My experience as a Product Owner has taught me that software
needs to be maintainable as well as functional.

This enhancement demonstrates how thoughtful software design
can improve code organization, reliability, and testability
without unnecessarily increasing the scope of a project.

It also reflects my ability to connect business needs with
technical implementation, evaluate design decisions, and
communicate results to both technical and nontechnical audiences.

## Academic Evaluation

**Milestone Two: 40/40 (A)**

Instructor feedback recognized the readability of the enhanced
program and the clarity of the narrative explaining my design
decisions.

## ePortfolio

[Return to my Computer Science Capstone ePortfolio](https://ebonytaj.github.io/CS-499-Computer-Science-Capstone/)
