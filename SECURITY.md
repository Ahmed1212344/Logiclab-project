# Security Policy

## Supported Versions

| Version | Supported          |
| ------- | ------------------ |
| 1.x     | :white_check_mark: |

## Security Controls in Logic Lab

- **Password Storage**: User and organization passwords are hashed locally using `PBKDF2WithHmacSHA256` with a per-account 16-byte `SecureRandom` salt (12,000 iterations) and verified with constant-time `MessageDigest.isEqual`.
- **Key & OTP Generation**: Organization login keys, member enrollment keys, team keys, temporary member passwords, and OTP codes are generated using `java.security.SecureRandom`.
- **Owner vs. Enrollment Key Separation**: Organization owners authenticate with a masked owner login key (`XXXX-XXXX-XXXX`), while regular members enroll using a separate, rotatable enrollment key (`XXXX-XXXX`).
- **Backup & Data Protection**: `android:allowBackup="false"`, `backup_rules.xml`, and `data_extraction_rules.xml` exclude local DataStore account records and key material from cloud backup and device-to-device transfer.
- **File Export & Intent Handling**: Exported `.md` / `.logiclab` files are shared via scoped `FileProvider` URIs and Android Storage Access Framework (SAF) rather than broad storage permissions.

## Reporting a Vulnerability

Please **do not** open a public GitHub issue for security vulnerabilities.
Instead, report security issues privately through GitHub Security Advisories (**Security -> Advisories -> Report a vulnerability**) or contact the repository maintainer directly with steps to reproduce.
