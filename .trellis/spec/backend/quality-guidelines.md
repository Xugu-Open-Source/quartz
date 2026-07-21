# Quality Guidelines

> Quality bar for the Xugu Quartz dialect library.

---

## Overview

Quality must stay **strictly above** the Xugu Quartz fork (SQL-only delta). Regression is enforced by the matrix SSOT in `contracts/quartz-xugu-regression-baseline.md` and the verify runbook in `docs/user-guide/03-verify.md`.

---

## Forbidden patterns

| Pattern | Why |
|---|---|
| Invent `covered-live` without live PASS | False confidence; skip ≠ PASS |
| Leave unexplained `gap` on in-scope design §4 rows | Baseline incomplete |
| Advertise RAMJobStore / Terracotta support | Explicit non-support (`Q_NEG_*`) |
| Vendor / modify upstream Quartz sources as product | Repo is dialect-only |
| Fake-green IT when DB down | Must skip when unreachable |
| Duplicate matrix state outside the SSOT | Drift |

---

## Required patterns

- Every in-scope capability has a stable `matrix_id` and re-runnable `Class#method` entrypoint.
- Unit tests under `*Test.java` pass offline with default `mvn test`.
- Live tests under `*IT.java` honor `XuguITGate` / demo gate.
- Public GAV / FQCN / schema path match `contracts/xugu-quartz-dialect.contract.md`.
- User-guide verify steps map to demo / IT entrypoints.

---

## Testing requirements

| Gate | Command | Expectation |
|---|---|---|
| **unit** | `mvn -q test` (gate off) | All units PASS; ITs skip |
| **integration** | `mvn -q test -Dxugu.run.integration=true` or `XUGU_RUN_IT=true` | Live ITs PASS or skip only if DB down |
| **user** | Demo IT + `docs/user-guide/03-verify.md` manual checklist | Create / pause / resume / update / delete + listeners |

Optional Maven Wrapper (when `mvn` not on `PATH`):

```text
E:\Work\java\hibernate-dialect\mvnw.cmd -f E:\Work\java\Quartz\pom.xml test
```

PowerShell: quote `-D` flags, e.g. `"-Dxugu.run.integration=true"`.

---

## Matrix status rules

| status | When to use |
|---|---|
| `covered` | Entrypoint exists (unit/IT/demo) |
| `covered-live` | **Only** after gate-on live PASS on real XuguDB |
| `known-limit-documented` | Formal limit + evidence |
| `negative-only` | Documented non-support (`Q_NEG_*`) |
| `gap` | Must be **zero** for baseline done |

---

## Code review checklist

- [ ] Module boundary respected (demo → dialect → Quartz)
- [ ] Schema classpath path unchanged unless intentional + documented
- [ ] New/changed capability updates matrix row + history
- [ ] No secrets in committed files
- [ ] Offline suite still green
- [ ] Status vocabulary used correctly (`covered` vs `covered-live`)
