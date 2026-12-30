# Security and privacy boundaries

This is a local demonstration, not a hardened commercial system.

## Implemented safeguards

- No national IDs, emails, phone numbers, card numbers, wallet PINs or real payment fields are collected.
- Usernames are syntactically validated and normalized; account passwords are salted PBKDF2-HMAC-SHA256 hashes, not stored in plaintext.
- Password fields are cleared after submission. The hashing implementation clears temporary derived keys.
- Reservation access and cancellation are scoped to the signed-in username. Confirmation is explicit and simulated.
- Date intervals are half-open and end-exclusive; the store checks booking overlaps under a synchronized update.
- Local snapshots are validated on reload and are not overwritten if malformed. A file lock prevents multiple app instances from opening the same data directory.
- The snapshot is replaced atomically when the filesystem supports it. On filesystems without atomic move support, a replacement move is used. Storage failures are reported without a false success message.
- POSIX data snapshot permissions are restricted when applicable; Windows inherits the chosen directory permissions.

No original course records, passwords, identification documents, archived submissions, compiled class files or third-party car images are included.

## Residual limitations

Local accounts and reservations are readable to a person who controls the device and its file permissions. There is no encrypted database, remote authentication, centralized authorization, account recovery, rate limiting, audit chain, commercial payment integration, or formal security certification. Never use this demo for real customers or actual payments.

Report a defect through a private channel; do not put credentials, real customer records, or identifiable screenshots in public issues.
