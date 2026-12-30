# Review and implementation roadmap

The educational car-rental workflow was reviewed before creating this independent portfolio edition. The rebuild retains the login, registration, catalogue selection and sixth-vehicle detail concepts, but uses newly implemented, self-contained supporting code and synthetic vehicle illustrations.

| Review concern | Updated implementation | Verification |
|---|---|---|
| Account and identity data handling | Username-only accounts, salted PBKDF2 hashes, no customer information | Registration, duplicate, password, salt and persistence checks |
| Misleading payment prompts | Explicitly simulated confirmation, no payment fields | Confirmation-gating regression |
| Missing validation and cost calculation | Date rules, exclusive return, 30-day limit, exact BDT totals | Quote and boundary tests |
| Missing booking integrity | Stable IDs, user ownership and per-vehicle overlap checks | Overlap, adjacent date, different vehicle and cross-account checks |
| No reliable cancellation or history | Owner-scoped cancellation and released availability | Cancellation and restart tests |
| Storage safety | Validated single-instance snapshots | Lock, corrupt data and restart checks |
| Inconsistent UI and assets | Swing pages, generated vehicle art, local previews | Panel construction/rendering on the event-dispatch thread |
| Reproducibility | JDK 21, no third-party libraries, portable check scripts | Compile, JAR build and 33 automated regression checks |

## Remaining improvements

- Add automated full-window interaction tests on a graphical runner; current GUI tests construct and render the actual panels in headless mode.
- Add optional date-picker controls, catalog filters and accessibility/keyboard-flow user testing.
- If moving beyond an educational demo, replace local properties persistence with migrations and transactional relational storage, add real user/session boundaries, and implement reservation authorization and audit logs.
- Do not add real-payment support without a properly integrated payment provider, security review and applicable legal/compliance requirements.

The default demo is appropriate as a small Java engineering portfolio project, not a production booking service.
