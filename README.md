# Car Rental Management System

**Java 21 · Swing · Object-Oriented Programming · Local File Persistence**

[**Open the live browser demo ↗**](https://musfiq53062.github.io/Car-Rental-management/) · [Java desktop build instructions](#requirements)

An independent desktop portfolio edition of a car-rental system, developed around account registration, sign-in, vehicle selection and reservation management. This rebuilt version uses a fresh, synthetic catalogue and safe demonstration workflows.

> **Educational desktop demo.** All cars and rates are illustrative. Checkout is a simulation; this application does not process payments, collect card details, or request national identification information.

![Vehicle catalogue rendered from the application](docs/screenshots/vehicle-catalogue.png)

## Features

- Register and sign in with a unique, validated username and a salted PBKDF2-HMAC-SHA256 password hash.
- Browse six vehicles with their category, seat count and illustrative BDT daily rate.
- Validate pickup and return dates, calculate rental cost using `BigDecimal`, and check overlapping reservations.
- Explicitly confirm a simulated booking; no payment integration or payment credentials.
- View your own reservation history, cancel confirmed reservations, and release dates for future bookings.
- Preserve accounts and reservations in a local file across restarts; enforce a single open instance per data directory.
- Keyboard-accessible Swing controls, labelled inputs, readable errors, and responsive desktop layouts.
- Dependency-free regression tests, JAR packaging, and a GitHub Actions check workflow.

## Live browser companion

[**Try RentDrive in your browser**](https://musfiq53062.github.io/Car-Rental-management/)

The interactive GitHub Pages demo mirrors the Java application's six-vehicle catalogue, date constraints, pricing, overlap rules and cancellation behavior through a standalone HTML/CSS/JavaScript implementation. No Java server, real payment, authentication or personally identifying information is involved. Demo reservations are synthetic and remain in the visitor’s own browser storage. The Java Swing application is still the primary implementation.

Run the companion locally:

```bash
python3 -m http.server 8000 --directory demo
# Open http://localhost:8000
node --test demo/tests/rental.test.mjs
```

The web tests cross-check the catalogue directly against the Java source, and GitHub Pages publication is gated by model and browser-flow checks.

## Application previews

<table>
<tr><td><img src="docs/screenshots/sign-in.png" alt="Java Swing sign-in screen" width="100%"></td><td><img src="docs/screenshots/vehicle-details.png" alt="Vehicle information and simulated reservation screen" width="100%"></td></tr>
<tr><td>Sign-in and registration flow</td><td>Details, date selection and mock checkout</td></tr>
</table>

These previews are generated directly from the Swing panels with synthetic UI state. They are not photos or screenshots of actual customer records.

## Architecture

```mermaid
flowchart TD
  A[App and navigation] --> B[SignIn / SignUp]
  A --> C[SelectCar1 / CarDetails / Car6]
  A --> D[MyBookings]
  B --> E[AuthService]
  C --> F[RentalService]
  D --> F
  E --> G[RentalStore]
  E --> H[PasswordHasher]
  F --> I[Car / Reservation]
  F --> G
  G --> J[Local properties snapshot]
```

| Layer | Responsibilities |
|---|---|
| Presentation | Swing forms, navigation, catalogue, booking and cancellation views |
| Domain | Immutable vehicles, reservations, reservation state and date intervals |
| Services | Authentication, password hashing, rental quote and reservation rules |
| Storage | Single-instance local store, validated reload, atomic snapshot replacement where supported |
| Verification | Regression suite and headless Swing panel rendering |

## Requirements

- JDK 21, with `java`, `javac` and `jar` installed
- A graphical desktop for the Swing application (Windows, Linux or macOS)
- No external database, API keys, or imported customer information

### Windows (PowerShell)

```powershell
git clone https://github.com/Musfiq53062/Car-Rental-management.git
cd Car-Rental-management
powershell -ExecutionPolicy Bypass -File scripts/check.ps1
java -jar build/car-rental.jar
```

### Linux / macOS / Git Bash

```bash
git clone https://github.com/Musfiq53062/Car-Rental-management.git
cd Car-Rental-management
bash scripts/check.sh
java -jar build/car-rental.jar
```

By default the application stores its **local demonstration data** under `~/.car-rental-management-demo/`, outside the repository. To run using an isolated directory:

```bash
java -jar build/car-rental.jar --data-dir ./demo-data
```

The first run opens an empty store. Create a new synthetic account using the registration screen. Do not reuse a real password or submit real customer information. The `demo-data/` directory is ignored by Git.

## Workflow

1. Create a demonstration account and sign in.
2. Choose a vehicle and enter an ISO-format pickup and return date.
3. Check the estimated cost; return date is exclusive.
4. Select the simulated-booking acknowledgement and confirm.
5. Open My Reservations to see your own history or cancel a confirmed booking.

## Quality checks

The regression runner covers account validation, duplicate usernames, hash verification and salts, rental cost and dates, overlapping versus adjacent bookings, account ownership, cancellation, persisted state, store locking, invalid storage and headless UI construction.

Run the platform check script to compile from source and run the checks. See [review and limitations](docs/REVIEW.md) and [privacy/security design](docs/SECURITY.md).

## Repository structure

```text
src/main/java/rental/    application, UI, models, services, storage
src/test/java/rental/    regression tests and preview renderer
scripts/                Windows and POSIX build/check scripts
docs/                   review notes, privacy boundaries and UI previews
demo/                   separate static browser simulation and its tests
.github/workflows/       automated checks
```

### Scope and limitations

This is a solo, independent portfolio version built for demonstrating Java desktop engineering. It is not a production rental platform, a payment processor, or a public backend. The local store is deliberately single-process; it is not a multi-user server database. Real rentals would require a production-grade database, identity management, availability and payment services, authorization and compliance review.

**Maintained by Md. Musfiqur Rahman** · [Portfolio](https://musfiq53062.github.io/Portfolio/) · [GitHub](https://github.com/Musfiq53062)
