# Database Enhancement

**Ebony Anderson | CS 499 | Southern New Hampshire University**

## Project Overview

For my database enhancement, I continued working on the Android inventory management application I originally developed in CS 360 and improved during my Software Design and Engineering enhancement.

The original application allowed users to create accounts, log in, add, update, and delete inventory items, and receive optional SMS notifications when inventory quantities were low.

Although the application performed these functions, I identified several areas where the database could be improved. Passwords were stored as readable text, existing information could be lost during database upgrades, and there was no record of previous inventory changes.

My goal was to address these problems while preserving the application's existing functionality.

## Original and Enhanced Comparison

| Capability | Original | Enhanced |
|---|---|---|
| Database version | 1 | 3 |
| Tables / columns | 2 / 6 | 3 / 14 |
| Password storage | Plaintext | Salted PBKDF2-HMAC-SHA256, 600,000 iterations |
| Database upgrades | Destructive | Nondestructive migrations |
| Data integrity | Limited constraints | Expanded constraints and foreign keys |
| Transaction history | None | Persistent ADD, UPDATE, DELETE records |
| Coordinated inventory and history writes | Not implemented | Atomic transactions with rollback |
| Automated tests | 13 | 48 |

## Technical Implementation

I implemented the database enhancements primarily by modifying `DatabaseHelper.java` and introducing `PasswordHasher.java`.

### Password Security

The original application stored passwords as readable text. I replaced plaintext storage with salted password hashing using PBKDF2-HMAC-SHA256 and 600,000 iterations.

When a user logs in, the application uses the hashing process to verify the password they entered without needing to store the original password as readable text.

### Nondestructive Database Migration

The original application deleted and recreated its database tables during an upgrade. This could cause users to lose their existing accounts and inventory records.

I implemented a migration process that updates the database structure and converts existing passwords into hashes while preserving user accounts and inventory information.

### Database Integrity

I added database-level constraints to prevent empty item names and invalid quantities from being stored. I also implemented foreign key relationships and retained parameterized queries to reduce the risk of SQL injection.

Database indexes were added to help the application locate transaction records more efficiently. However, I did not perform testing to measure performance improvements.

### Inventory Transaction History

I introduced a third database table, `inventory_transactions`, to maintain a record of inventory additions, updates, and deletions.

Each transaction record includes the inventory item information, operation type, previous quantity, new quantity, and transaction timestamp. The table also retains the original inventory identifier so historical records remain available after an item is deleted.

### Atomic Transactions and Rollback

When a user changes an inventory item, the database must save both the inventory change and its corresponding transaction history record.

If either operation fails, the database rolls back the changes so neither operation is saved. This prevents the inventory and its transaction history from becoming inconsistent.

### Implementation Scope

Rather than rebuilding the application, I focused my changes on the areas necessary to improve the database.

| Source File Measurement | Result |
|---|---|---|
| Original files | 54 |
| Enhanced files | 59 |
| Existing files unchanged | 53 |
| Existing files modified | 1 |
| New files added | 5 |
| Original files retained unchanged | 98.15% |

These measurements reflect the historical enhancement submitted for grading. Publication-specific safeguards are separate from these results.

## Tools

Java, SQLite, Android Studio, Gradle, JUnit, Android instrumented testing, Database Inspector, PowerShell, and SHA-256.

## Testing and Validation

I expanded the automated test suite from 13 to 48 tests, an increase of approximately 269.2%.

| Test Category | Passed | Failed | Skipped |
|---|---|---|
| Unit tests | 21 | 0 | 0 |
| Android instrumented tests | 27 | 0 | 0 |
| **Total** | **48** | **0** | **0** |

I also ran seven database migration tests and fourteen inventory transaction tests. All of these tests passed. Since they were already part of the automated test suite, I did not count them as additional tests.

In addition to automated testing, I performed manual testing and used Android Studio's Database Inspector to examine the database directly.

The testing and inspection evidence supported:

- Inventory persistence after restarting the application.

- Rejection of invalid inventory quantities.

- The expected password hashing storage format.

- The enhanced database structure.

- Preservation of transaction history after inventory deletion.

- Rollback of unsuccessful database operations.

The results presented here are from my original milestone testing. I did not perform new builds or rerun the automated test suite during publication preparation.

Additional testing details and limitations are available in the Database Testing and Validation Report.

## Security and Limitations

Although I improved password storage, database integrity, and transaction management, additional work would be necessary before the application could be considered ready for production.

### Original Application Limitations

The original application stores passwords as readable text and deletes existing database tables during upgrades. I preserved this version to demonstrate the changes made during my enhancement, not as an example of recommended database practices.

### Android Security Considerations

The original Android configuration allows application data to be backed up without specifically excluding the database or SMS notification preferences.

I also identified a need to evaluate how the application verifies a user's authentication status when an existing activity is restored.

I did not independently examine actual backup contents, verify the effective merged Android manifest, or test runtime restoration behavior.

### Gradle and Dependency Verification

My review of the Gradle configuration did not identify the targeted embedded credentials or external configuration overrides within the areas inspected. However, this review did not establish dependency authenticity, vulnerability status, or effective application signing behavior.

I also identified that the historical Gradle wrapper JAR matched an earlier official Gradle release than the configured version of 9.6.0. This difference is not evidence of tampering, but it would require further investigation before production use.

### Testing and Production Readiness

Although all 48 automated tests passed during milestone development, these results do not establish that every possible application behavior or security concern was tested.

I did not perform a comprehensive security audit, measure code coverage, conduct database performance benchmarks, or independently recreate the complete Android development environment during publication preparation.

Both versions are presented as educational software artifacts and should not be used to store real credentials or sensitive information without further security evaluation.

## Academic and Professional Relevance

I received 40/40 for Milestone Four, and my instructor confirmed that I had met all five CS 499 course outcomes.

My primary focus was designing and evaluating computing solutions, applying appropriate computing techniques and tools, and developing a security mindset. Preparing the technical documentation and testing evidence also allowed me to demonstrate professional communication and develop skills that support collaboration.

Although this was an individual academic project, the process relates closely to my professional experience as a product owner in healthcare technology.

In product ownership, I have worked with developers, quality assurance teams, and business stakeholders to define requirements, evaluate risks, and verify that delivered functionality meets business needs.

This enhancement allowed me to approach those responsibilities from a developer's perspective. I gained a better understanding of the technical decisions involved in protecting information, preserving existing data, and developing reliable software.

## Artifact Navigation

- [Original source](Original-Source-Code/)
- [Enhanced source](Enhanced-Source-Code/)
- [Database narrative](Documentation/Databases_Narrative.pdf)
- [Testing report](Documentation/Databases_Testing_Report.pdf)
- [Testing evidence](Testing-Evidence/)
- [Return to portfolio](https://ebonytaj.github.io/CS-499-Computer-Science-Capstone/)

## Academic Provenance

Before preparing this enhancement for publication, I wanted to make sure I was working with the same files I had submitted for grading.

I used SHA-256 to generate and compare digital fingerprints of the preserved files and their corresponding files in my original milestone submission archive.

| Verification Activity | Matching Files |
|---|---|---|
| Original source files | 54/54 |
| Enhanced source files | 59/59 |
| Historical testing evidence | 55/55 |
| Total archived files | 168/168 |
| Brightspace submission attachments | 2/2 |
| Publication preparation source copies | 113/113 |

No content discrepancies were detected within these comparisons.

I created separate publication preparation directories to preserve the original academic artifacts without modification.

These verification activities confirm that the compared file contents matched. They do not independently establish application security, production readiness, or the ability to reproduce the complete development environment.