# Xugu Quartz Dialect — Design Spec

> **Status:** Draft for user review (design sections 1–3 approved in session)  
> **Date:** 2026-07-21  
> **Baseline upstream:** [Xugu-Open-Source/quartz `v2.3.2-xugu`](https://github.com/Xugu-Open-Source/quartz/releases/tag/v2.3.2-xugu)  
> **Reference layouts:** `E:\Work\java\hibernate-test`, `E:\Work\java\shardingsphere-dialect-xugu`  
> **Workspace:** `E:\Work\java\Quartz` (independent dialect repo — **not** a Quartz fork)

---

## 1. Goal

Build a **standalone XuguDB dialect / adapter library** for Apache Quartz so applications depend on:

```text
org.quartz:quartz:2.3.2
  + com.xugu:xugu-quartz-dialect:2.3.2
  + xugu-jdbc
```

Align behavior with the latest Xugu open-source Quartz release (`v2.3.2-xugu`), then iterate. Do **not** maintain a full Quartz source fork in this repository.

### Non-goals (baseline)

- Forking or vendoring upstream Quartz sources as the main product
- Spring Boot Starter auto-configuration module (later iteration)
- Multi-version matrix for Quartz 1.8–2.2 / 2.4+ (later iteration; document baseline = 2.3.2)
- Claiming support for RAMJobStore / Terracotta JobStore

---

## 2. Upstream relationship (no Quartz source changes required)

### Facts from `v2.3.2-xugu`

| Item | Reality |
|---|---|
| Product delta vs Quartz 2.3.2 | Single file: `tables_xugu.sql` |
| Runtime delegate | Official `org.quartz.impl.jdbcjobstore.StdJDBCDelegate` |
| Java dialect class in fork | None |
| Official Xugu docs | “程序中代码无需变更；执行初始化 SQL 即可” |

### Decision

| Situation | Action |
|---|---|
| DDL, config, or `DriverDelegate` override solves it | Change **this dialect repo only** |
| Engine bug cannot be overridden via SPI | Prefer workaround in dialect; upstream PR only if unavoidable |
| Desire official Quartz jar to ship `tables_xugu.sql` | Optional upstream contribution — **not** a delivery prerequisite |

**Baseline rule:** dialect iteration **does not** require modifying upstream Quartz source.

---

## 3. Maven coordinates & modules

### Coordinates

| Item | Value |
|---|---|
| `groupId` | `com.xugu` |
| dialect `artifactId` | `xugu-quartz-dialect` |
| `version` | `2.3.2` (tracks Quartz; patch line may become `2.3.2-xugu.N` later) |
| Root package | `com.xugu.quartz` |
| Primary class | `com.xugu.quartz.XuguDelegate` |
| Schema resource | `org/quartz/impl/jdbcjobstore/tables_xugu.sql` (classpath path parity with Xugu fork / Spring `platform=xugu`) |

### Module layout (hibernate-test style)

```text
Quartz/
├── pom.xml                          # parent
├── dialect/                         # com.xugu:xugu-quartz-dialect
│   ├── src/main/java/com/xugu/quartz/XuguDelegate.java
│   ├── src/main/resources/org/quartz/impl/jdbcjobstore/tables_xugu.sql
│   └── src/test/java/...            # unit + gated IT
├── demo-spring-boot/                # user-path / consumer demo
├── contracts/                       # public contracts + regression SSOT
├── docs/user-guide/                 # install / configure / verify / troubleshoot
└── docs/superpowers/specs/          # this design + later plans
```

### Dependency direction

```text
demo-spring-boot → dialect → (provided/compile) org.quartz:quartz:2.3.2
                           → (provided/system as decided) xugu-jdbc
docs / contracts describe truth; harness/docs never reverse-depend for runtime
```

`XuguDelegate` **extends** `StdJDBCDelegate`. Baseline may fully delegate to the parent; the class exists so future BLOB/lock overrides and a stable config FQCN do not churn consumers.

---

## 4. Functional coverage (“all features”)

### Precise boundary

**In scope:** every capability of Quartz **2.3.2 JDBC JobStore** when persisted on XuguDB, and at least everything claimed by Xugu docs + `v2.3.2-xugu` (schema + JDBC JobStore + Spring Boot demo lifecycle).

**Out of scope (explicit, no fake coverage):**

- RAMJobStore / Terracotta
- Quartz APIs that never touch JDBC JobStore
- Quartz versions other than 2.3.2 (until a later matrix initiative)

### Capability domains (must appear in regression SSOT)

1. **DDL / Schema** — all `QRTZ_*` tables, types, PK/FK, idempotent/re-run policy  
2. **Job lifecycle** — add / get / update / delete; durable; requests-recovery; nonconcurrent; JobDataMap (BLOB + `useProperties`)  
3. **Trigger types** — Simple, Cron, CalendarInterval, DailyTimeInterval, Blob; state machine; replace; cascading delete  
4. **Calendar** — CRUD + bind to triggers  
5. **Pause / resume** — job, trigger, group  
6. **Scheduling execution** — fire, completion write-back, concurrency constraints  
7. **Misfire** — threshold + instruction paths  
8. **Cluster / locks** — `QRTZ_LOCKS`, `QRTZ_SCHEDULER_STATE`, dual-instance check-in  
9. **JobStore modes** — `JobStoreTX` and Spring `LocalDataSourceJobStore`  
10. **Config contract** — `XuguDelegate` / `StdJDBCDelegate`, `platform=xugu`, table prefix  
11. **User path (demo)** — create / pause / resume / update / delete + observable listeners  
12. **Negative rows** — documented non-support with assertions (no invented capability)

Parity source for DDL: extract/compare against  
`https://github.com/Xugu-Open-Source/quartz/blob/2.3.2-xugu/quartz-core/src/main/resources/org/quartz/impl/jdbcjobstore/tables_xugu.sql`.

---

## 5. Quality bar (strictly above the Xugu Quartz fork)

The Xugu fork’s delta is essentially a SQL script; it does **not** ship a Xugu-specific regression matrix. This repo’s quality bar is higher by design.

### Hard gates

| Gate | Requirement |
|---|---|
| **Unit** | Default `mvn test` must pass offline |
| **Integration** | Real XuguDB; gated by `XUGU_RUN_IT=true` or `-Dxugu.run.integration=true`; unreachable DB → **skip**, never fake-green |
| **User** | `demo-spring-boot` path automatable + documented manual checklist matching user guide |
| **Regression** | Every in-scope capability has a stable `matrix_id` + entrypoint (`Class#method`) that can be re-run |

### Status vocabulary (SSOT)

| status | Meaning |
|---|---|
| `covered` | Automated entrypoint exists (unit/IT/demo) |
| `covered-live` | Live gated IT/demo PASS on real XuguDB |
| `known-limit-documented` | Wired or explicitly limited; documented + negative/waiver evidence |
| `gap` | Missing entrypoint or missing live proof on an in-scope row |
| `negative-only` | Explicit non-support / deferred — must not claim support |

### Baseline done definition

- All **in-scope** matrix rows are `covered` or `covered-live` (or `known-limit-documented` with formal note)
- **Zero unexplained `gap`**
- Full suite re-runnable via documented commands in `docs/user-guide/03-verify.md`
- User-guide steps map 1:1 to demo entrypoints

### SSOT files (to be created in implementation)

| File | Role |
|---|---|
| `contracts/xugu-quartz-dialect.contract.md` | Public GAV, package, config surface |
| `contracts/quartz-xugu-regression-baseline.md` | Regression matrix (row-level) |
| `docs/user-guide/README.md` | Install → configure → verify → troubleshoot |

---

## 6. Testing layout

```text
dialect/src/test/java/com/xugu/quartz/*Test.java
dialect/src/test/java/com/xugu/quartz/it/*IT.java
demo-spring-boot/src/test/java/.../it/*IT.java
contracts/quartz-xugu-regression-baseline.md
docs/user-guide/03-verify.md
```

### Suggested verify commands

```text
mvn -q test
XUGU_RUN_IT=true mvn -q test
mvn -q -pl demo-spring-boot -am test -Dxugu.run.integration=true
```

Connection credentials: prefer env (`XUGU_JDBC_URL`, `XUGU_USER`, `XUGU_PASSWORD`). Do not commit production secrets.

---

## 7. Consumer configuration (baseline)

Minimal Quartz properties:

```properties
org.quartz.jobStore.class = org.quartz.impl.jdbcjobstore.JobStoreTX
org.quartz.jobStore.driverDelegateClass = com.xugu.quartz.XuguDelegate
# equivalently acceptable for baseline: org.quartz.impl.jdbcjobstore.StdJDBCDelegate
org.quartz.jobStore.tablePrefix = QRTZ_
```

Spring Boot (documented path):

```yaml
spring:
  quartz:
    job-store-type: jdbc
    jdbc:
      initialize-schema: NEVER   # or ALWAYS once; prefer NEVER after first init
      platform: xugu
    properties:
      org.quartz.jobStore.driverDelegateClass: com.xugu.quartz.XuguDelegate
```

Schema: ship `tables_xugu.sql` on the classpath at the Quartz-standard resource path so `platform=xugu` can resolve it when the dialect jar is present.

---

## 8. Iteration plan (after baseline)

| Phase | Focus |
|---|---|
| **Baseline (this design)** | Dialect jar + SQL parity + full JDBC JobStore regression matrix + demo user path |
| **I+1** | Spring Boot starter / richer autoconfigure (optional) |
| **I+2** | Multi-version Quartz matrix (2.4/2.5) if product needs it |
| **I+3** | Upstream contribution of `tables_xugu.sql` (optional) |

---

## 9. Risks & mitigations

| Risk | Mitigation |
|---|---|
| Spring Boot looks for schema on a different classpath | Dual-check Boot 2.x resolution; document manual SQL apply; optionally duplicate resource under Boot path in a later starter module |
| BOOLEAN / BLOB semantics differ under load | Cover in IT; override in `XuguDelegate` when proven necessary |
| “All features” scope creep into non-JDBC Quartz | Enforce §4 boundary in contract reviews |
| Live DB flaky CI | Gate IT; skip when unreachable; keep unit suite always green |

---

## 10. Acceptance checklist (baseline)

- [ ] Parent + `dialect` + `demo-spring-boot` modules build
- [ ] `tables_xugu.sql` matches `v2.3.2-xugu` (or documented intentional delta)
- [ ] `XuguDelegate` published and configurable
- [ ] `contracts/xugu-quartz-dialect.contract.md` published
- [ ] `contracts/quartz-xugu-regression-baseline.md` has row-level coverage for all §4 domains
- [ ] Unit tests pass offline
- [ ] Gated IT suite covers Job/Trigger/Calendar/pause-resume/misfire/cluster paths on real Xugu
- [ ] Demo user path covers create/pause/resume/update/delete with verify doc
- [ ] Zero unexplained `gap` on in-scope rows
- [ ] No upstream Quartz sources vendored as product code

---

## 11. Open implementation details (resolved at plan time, not design blockers)

- Exact `xugu-jdbc` dependency style (`systemPath` like hibernate-test vs Maven coordinate `com.xugudb:xugu-jdbc`) — prefer the same convention as sibling Xugu dialect repos in this workspace
- JDK level for baseline — match Quartz 2.3.2 consumer norm (**8** unless demo forces higher)
- Spring Boot version for demo — choose a line that still pulls Quartz 2.3.2 (or force Quartz 2.3.2 explicitly)

---

## Document history

| Date | Change |
|---|---|
| 2026-07-21 | Initial design from approved brainstorming sections 1–3; quality bar = regressable full JDBC JobStore coverage above Xugu fork |
