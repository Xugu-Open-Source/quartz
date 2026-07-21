# Database & JobStore Guidelines

> Schema, JDBC JobStore, and live XuguDB rules for this dialect library.

---

## Overview

Persistence is **Quartz JDBC JobStore** on XuguDB — not an application ORM. Schema truth is the classpath SQL script shipped with the dialect jar.

---

## Schema resource

| Item | Value |
|---|---|
| Resource path | `org/quartz/impl/jdbcjobstore/tables_xugu.sql` |
| Source tree | `dialect/src/main/resources/org/quartz/impl/jdbcjobstore/tables_xugu.sql` |
| Upstream parity | Xugu-Open-Source/quartz `v2.3.2-xugu` |
| Offline assert | `com.xugu.quartz.XuguSchemaResourceTest` |
| Live apply | `com.xugu.quartz.support.XuguSchemaApplier` / demo equivalent |

Any intentional DDL delta vs upstream must be documented in contracts / user guide — never silent.

---

## JobStore configuration

Minimal standalone properties (see `contracts/xugu-quartz-dialect.contract.md` §4):

```properties
org.quartz.jobStore.class = org.quartz.impl.jdbcjobstore.JobStoreTX
org.quartz.jobStore.driverDelegateClass = com.xugu.quartz.XuguDelegate
org.quartz.jobStore.tablePrefix = QRTZ_
```

Spring Boot demo uses JDBC JobStore (`LocalDataSourceJobStore` path) with `platform=xugu` / schema resource visibility — see `demo-spring-boot/` and `docs/user-guide/02-configuration.md`.

`XuguDelegate` extends `StdJDBCDelegate`. Baseline may fully delegate to the parent; keep the FQCN stable for consumers.

---

## Live integration gate

| Mechanism | Location |
|---|---|
| Env `XUGU_RUN_IT=true` | `dialect/.../support/XuguITGate.java` |
| System property `xugu.run.integration=true` | Parent POM → Surefire |
| Demo gate | `demo-spring-boot/.../support/XuguIntegrationGate.java` |

Rules:

1. Gate **off** → IT **skip** (offline `mvn test` must stay green).
2. Gate **on**, DB unreachable → **skip**, never fake-green.
3. Gate **on**, DB reachable, assertion fails → **fail**.
4. Matrix `covered-live` requires proven PASS under gate on (see `contracts/quartz-xugu-regression-baseline.md`).

Connection defaults (override via env): `XUGU_JDBC_URL`, `XUGU_USER`, `XUGU_PASSWORD`. Do not commit production secrets.

One-time: `CREATE DATABASE quartz_it;` (see `docs/user-guide/03-verify.md`).

---

## Naming conventions

- Quartz tables: `QRTZ_*` with configurable `tablePrefix`.
- Prefer BOOLEAN / BIGINT types as defined in `tables_xugu.sql` (matrix `Q_DDL_002`).

---

## Common mistakes

| Mistake | Correct approach |
|---|---|
| Promoting matrix to `covered-live` after skip | Keep `covered` until live PASS |
| Claiming RAMJobStore / Terracotta | Use `Q_NEG_*` + `negative-only` only |
| Editing upstream Quartz jars in-repo | Change dialect / SQL / docs only |
| Hard-coding secrets in POM or YAML committed | Use env vars / local overrides |
