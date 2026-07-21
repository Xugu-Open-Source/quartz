# Logging Guidelines

> Logging expectations for dialect and demo code.

---

## Overview

Quartz uses SLF4J. This dialect does not introduce a separate logging facade. Prefer Quartz / Spring Boot defaults; keep dialect code quiet unless an override needs diagnostics.

---

## Log levels

| Level | Use when |
|---|---|
| ERROR | Unexpected persistence / scheduler failures worth operator attention |
| WARN | Recoverable misconfiguration or degraded path |
| INFO | Demo lifecycle milestones (optional; keep sparse) |
| DEBUG | Delegate override diagnostics during development |

Do not spam INFO on every JobStore row mutation.

---

## What to log

- Demo: job create / pause / resume / delete at INFO if helpful for `docs/user-guide` manual runs.
- IT failures: rely on JUnit / Surefire output; avoid custom log noise that hides assertion messages.

---

## What NOT to log

- Passwords, JDBC URLs with embedded credentials, or production connection strings.
- Full JobDataMap contents if they may contain secrets.
- Fabricated “PASS” messages for skipped live tests.

---

## Structured fields (optional)

When adding logs in demo or support helpers, include stable identifiers:

- `schedulerName` / instance id
- `jobKey` / `triggerKey`
- `matrix_id` in test names (already in method names) rather than free-form strings

---

## Library choice

| Module | Logging |
|---|---|
| `dialect` | Inherit Quartz SLF4J; no extra framework required |
| `demo-spring-boot` | Spring Boot logging defaults |
