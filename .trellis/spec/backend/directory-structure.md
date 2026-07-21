# Directory Structure

> How this dialect library is organized.

---

## Overview

Independent Maven multi-module repo (not a Quartz fork). Product code lives in `dialect/`; consumer proof lives in `demo-spring-boot/`; truth docs live in `contracts/` and `docs/user-guide/`.

---

## Repository layout

```text
Quartz/
├── pom.xml                          # parent: com.xugu:xugu-quartz-dialect-parent:2.3.2
├── dialect/                         # com.xugu:xugu-quartz-dialect
│   ├── src/main/java/com/xugu/quartz/XuguDelegate.java
│   ├── src/main/resources/org/quartz/impl/jdbcjobstore/tables_xugu.sql
│   └── src/test/java/com/xugu/quartz/
│       ├── *Test.java               # offline unit
│       ├── it/*IT.java              # gated live IT
│       ├── it/jobs/, it/triggers/   # IT fixtures
│       └── support/                 # XuguITGate, schema apply, connections
├── demo-spring-boot/                # Spring Boot consumer + user-path IT
│   ├── src/main/java/com/xugu/quartz/demo/
│   └── src/test/java/com/xugu/quartz/demo/
├── contracts/
│   ├── xugu-quartz-dialect.contract.md
│   └── quartz-xugu-regression-baseline.md   # matrix SSOT
├── docs/
│   ├── user-guide/                  # install → configure → verify → troubleshoot
│   └── superpowers/specs/           # design / plans
└── .trellis/                        # Trellis workflow + this spec tree
```

---

## Module roles

| Path | Role | Depends on |
|---|---|---|
| `dialect/` | Ship `XuguDelegate` + `tables_xugu.sql`; unit + gated IT | `org.quartz:quartz:2.3.2`, `xugu-jdbc` (test/runtime) |
| `demo-spring-boot/` | User-path demo (`TaskService` / REST) + gated demo IT | `dialect` |
| `contracts/` | Public contract + regression matrix SSOT | none (docs only) |
| `docs/user-guide/` | Consumer runbooks | none (docs only) |

**Dependency direction:** `demo-spring-boot` → `dialect` → Quartz / xugu-jdbc. Docs and contracts must never reverse-depend for runtime.

---

## Package naming

| Area | Package |
|---|---|
| Public API | `com.xugu.quartz` (`XuguDelegate`) |
| Dialect tests | `com.xugu.quartz`, `com.xugu.quartz.it`, `com.xugu.quartz.support` |
| Demo | `com.xugu.quartz.demo` (+ `config`, `job`, `listener`, `service`, `web`) |
| Demo tests | `com.xugu.quartz.demo`, `com.xugu.quartz.demo.it`, `com.xugu.quartz.demo.support` |

---

## Naming conventions

- Unit tests: `*Test.java` (always run offline).
- Integration / live: `*IT.java` under `…/it/` (gated by `XUGU_RUN_IT` / `-Dxugu.run.integration=true`).
- Matrix methods: include `matrix_id` suffix where practical (e.g. `storeAndRetrieveJob_Q_JOB_001`).
- Schema classpath path must stay: `org/quartz/impl/jdbcjobstore/tables_xugu.sql` (Spring `platform=xugu` parity).

---

## Forbidden layout moves

- Do not vendor or modify upstream Quartz sources under this repo as product code.
- Do not put runtime product logic under `contracts/` or `docs/`.
- Do not add a frontend app module; this library has no UI product surface.
