# Xugu Quartz Dialect — Public Contract

> **Status:** Published (baseline)  
> **Date:** 2026-07-21  
> **Regression SSOT:** [`quartz-xugu-regression-baseline.md`](quartz-xugu-regression-baseline.md)  
> **Design reference:** [`docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md`](../docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md)

---

## 1. Artifact coordinates

| Item | Value |
|---|---|
| `groupId` | `com.xugu` |
| `artifactId` | `xugu-quartz-dialect` |
| `version` | `2.3.3` (independent dialect version line since 2.3.3; Quartz target stays 2.3.2) |
| **GAV** | **`com.xugu:xugu-quartz-dialect:2.3.3`** |
| Parent POM | `com.xugu:xugu-quartz-dialect-parent:2.3.3` |

### Consumer dependencies

```xml
<dependency>
  <groupId>org.quartz-scheduler</groupId>
  <artifactId>quartz</artifactId>
  <version>2.3.3</version>
</dependency>
<dependency>
  <groupId>com.xugu</groupId>
  <artifactId>xugu-quartz-dialect</artifactId>
  <version>2.3.3</version>
</dependency>
<!-- plus xugu-jdbc at runtime -->
```

| Item | Value |
|---|---|
| Quartz artifact | `org.quartz-scheduler:quartz:2.3.2` |
| Xugu JDBC (test/runtime) | `com.xugudb:xugu-jdbc:12.3.6` |
| JDK | **8** (`1.8`) — baseline consumer norm for Quartz 2.3.2 |

---

## 2. Public API surface

| Item | Value |
|---|---|
| Root package | `com.xugu.quartz` |
| DriverDelegate FQCN | **`com.xugu.quartz.XuguDelegate`** |
| Base class | `org.quartz.impl.jdbcjobstore.StdJDBCDelegate` |
| Schema resource (classpath) | **`org/quartz/impl/jdbcjobstore/tables_xugu.sql`** |

`XuguDelegate` extends `StdJDBCDelegate` with a public no-arg constructor. Baseline behavior may fully delegate to the parent; the class exists so future BLOB/lock overrides and a stable config FQCN do not churn consumers.

---

## 3. Module boundaries

```text
demo-spring-boot  →  dialect  →  org.quartz:quartz:2.3.2
                              →  xugu-jdbc (runtime)
docs / contracts  →  describe truth only (no runtime reverse-dependency)
```

| Module | Role |
|---|---|
| `dialect` | Ship `XuguDelegate` + `tables_xugu.sql`; unit + gated IT |
| `demo-spring-boot` | Consumer demo + user-path verification (later tasks) |
| `contracts/` | Public contract + regression matrix SSOT |
| `docs/` | User guide and design specs |

**Forbidden:** vendoring or modifying upstream Quartz sources in this repository. Dialect iteration changes **this repo only**.

---

## 4. Configuration contract

### Minimal Quartz properties (standalone)

```properties
org.quartz.jobStore.class = org.quartz.impl.jdbcjobstore.JobStoreTX
org.quartz.jobStore.driverDelegateClass = com.xugu.quartz.XuguDelegate
org.quartz.jobStore.tablePrefix = QRTZ_
org.quartz.jobStore.useProperties = false
```

Baseline also accepts `org.quartz.impl.jdbcjobstore.StdJDBCDelegate` as `driverDelegateClass` when no Xugu-specific override is required; **`com.xugu.quartz.XuguDelegate` is the documented public entry**.

Integration mode: consumers must set **`driverDelegateClass` explicitly** (or equivalent Spring `properties` block). No auto-configuration starter in baseline.

### Spring Boot (demo path)

```yaml
spring:
  quartz:
    job-store-type: jdbc
    jdbc:
      initialize-schema: NEVER
      platform: xugu
    properties:
      org.quartz.jobStore.driverDelegateClass: com.xugu.quartz.XuguDelegate
```

Schema init: `platform=xugu` resolves `tables_xugu.sql` from the dialect jar classpath when present.

---

## 5. Scope boundary

### In scope

Every capability of Quartz **2.3.2 JDBC JobStore** persisted on XuguDB, aligned with Xugu `v2.3.2-xugu` (schema + JDBC JobStore + Spring Boot demo lifecycle).

### Out of scope (must not claim support)

| Area | Contract |
|---|---|
| RAMJobStore | Not supported — matrix row `Q_NEG_001` |
| Terracotta JobStore | Not supported — matrix row `Q_NEG_002` |
| Quartz versions other than 2.3.2 | Deferred until a later matrix initiative |
| APIs that never touch JDBC JobStore | Out of baseline regression |

---

## 6. Quality gates & IT environment

### Test gates

| Gate | Requirement |
|---|---|
| **unit** | Default `mvn test` passes offline; no live DB required |
| **integration** | Real XuguDB; enabled only when gate is on |
| **user** | `demo-spring-boot` automatable path + documented manual checklist |
| **negative** | Explicit non-support assertions; must not claim capability |

### Integration gate (live IT / demo)

IT and demo live tests run **only** when:

- Environment: `XUGU_RUN_IT=true`, **or**
- Maven property: `-Dxugu.run.integration=true`

When the gate is off or the database is unreachable: tests **skip** (never fake-green).

### Connection credentials (env only)

| Variable | Purpose |
|---|---|
| `XUGU_JDBC_URL` | JDBC URL (prefer `compatiblemode=NONE`) |
| `XUGU_USER` | Database user |
| `XUGU_PASSWORD` | Database password |

Do not commit production credentials.

### Suggested verify commands

```text
mvn -q test
XUGU_RUN_IT=true mvn -q test
mvn -q -pl demo-spring-boot -am test -Dxugu.run.integration=true
```

---

## 7. Baseline done definition

- All in-scope matrix rows in [`quartz-xugu-regression-baseline.md`](quartz-xugu-regression-baseline.md) are `covered`, `covered-live`, `known-limit-documented`, or `negative-only`
- **Zero unexplained `gap`**
- Full suite re-runnable via documented commands in `docs/user-guide/03-verify.md` (later task)

---

## Document history

| Date | Change |
|---|---|
| 2026-07-21 | Initial public contract (Task 3) |
