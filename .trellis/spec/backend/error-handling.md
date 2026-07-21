# Error Handling

> Failure patterns for dialect, JobStore, and gated tests.

---

## Overview

This library does not define a custom application error hierarchy. Runtime failures come from Quartz JobStore / JDBC. Tests and docs must distinguish **skip** (gate/DB unavailable) from **fail** (assertion or unexpected exception with gate on).

---

## Error sources

| Source | Typical types | Handling |
|---|---|---|
| Quartz JobStore API | `SchedulerException`, `JobPersistenceException` | Propagate to caller; do not swallow in dialect |
| JDBC / Xugu driver | `SQLException` | Surface via Quartz persistence layer |
| Live IT gate off / DB down | N/A | JUnit **skip** via Assumptions / Conditions |
| Documented non-support | N/A | Contract + matrix `negative-only` — do not throw “unsupported” for RAM/Terracotta claims |

---

## Patterns

1. **Dialect (`XuguDelegate`)** — prefer parent `StdJDBCDelegate` behavior unless an override is required; document any override in contracts / matrix notes.
2. **IT support** — `XuguITGate.isEnabled()` false → skip; connection failure with gate on → skip (never assert green).
3. **Demo** — service layer (`TaskService`) lets Spring / Quartz exceptions propagate to the controller; do not invent silent success.
4. **User guide** — map common failures in `docs/user-guide/05-troubleshooting.md` (driver, `platform=xugu`, BOOLEAN, skip vs fail).

---

## API / consumer responses

Demo REST (`TaskController`) is a **sample** consumer, not a product API contract. Prefer clear HTTP/error status from Spring defaults; do not invent a parallel error DTO unless a future starter module requires it.

---

## Common mistakes

| Mistake | Fix |
|---|---|
| Treating skipped IT as regression PASS | Keep matrix at `covered`; promote only after live PASS |
| Catching and ignoring `SchedulerException` in dialect | Let Quartz surface persistence failures |
| Asserting green when JDBC URL is wrong | Gate + skip policy |
| Documenting RAMJobStore as “error if used” as if supported | Keep `Q_NEG_*` / non-claim wording |
