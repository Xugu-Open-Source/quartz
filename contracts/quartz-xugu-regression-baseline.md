# Quartz × Xugu — Regression Baseline Matrix (SSOT)

> **Status:** Baseline closed; live promotion on node1 2026-07-21  
> **Date:** 2026-07-21  
> **Public contract:** [`xugu-quartz-dialect.contract.md`](xugu-quartz-dialect.contract.md)  
> **Design reference:** [`docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md`](../docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md)  
> **Verify runbook:** [`docs/user-guide/03-verify.md`](../docs/user-guide/03-verify.md)

Row-level truth for Quartz **2.3.2 JDBC JobStore** on XuguDB. This file is the SSOT; do not duplicate matrix state elsewhere.

**Baseline (Task 14):** every design §4 in-scope row is `covered` or `negative-only`. **Zero `gap`.** No row may be inventively marked `covered-live` without a proven live PASS.

---

## Status vocabulary

| status | Meaning |
|---|---|
| `covered` | Automated entrypoint exists (unit / IT / demo) — **does not** imply live DB PASS |
| `covered-live` | Live gated IT or demo **PASS** on real XuguDB (gate on; not skip) |
| `known-limit-documented` | Wired or explicitly limited; documented + negative/waiver evidence |
| `gap` | Missing entrypoint or missing live proof on an in-scope row — **must be zero** for baseline done |
| `negative-only` | Explicit non-support / deferred — must not claim support (`Q_NEG_*` only) |

---

## Promoting to `covered-live` (required)

Do **not** elevate any row from `covered` → `covered-live` unless **all** of the following are true:

1. Gate enabled: `XUGU_RUN_IT=true` **or** Maven `-Dxugu.run.integration=true` (see `XuguITGate` / demo `XuguIntegrationGate`).
2. Real XuguDB reachable; the named entrypoint method **PASS**es (assertion success), not skip.
3. Evidence recorded in the matrix notes / document history for that promotion.

Offline `mvn test` (gate off) and “DB unreachable → skip” are **never** sufficient for `covered-live`.

```bash
# Live prove (example; see docs/user-guide/03-verify.md)
XUGU_RUN_IT=true mvn -q test
# or:
mvn -q test -Dxugu.run.integration=true
```

---

## Gate vocabulary

| gate | Requirement |
|---|---|
| **unit** | Default `mvn test` — offline, always required |
| **integration** | Real XuguDB; `XUGU_RUN_IT=true` or `-Dxugu.run.integration=true`; unreachable DB → **skip**, never fake-green |
| **user** | `demo-spring-boot` automatable + documented manual checklist |
| **negative** | Asserts documented non-support |

---

## Matrix

Columns: `matrix_id | capability | status | entrypoint | gate | notes`

### DDL / Schema (`Q_DDL_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_DDL_001 | Create all QRTZ_* tables from tables_xugu.sql | covered-live | `com.xugu.quartz.it.XuguSchemaIT#applyTablesXuguSql_Q_DDL_001` | integration | Entrypoint: live apply `tables_xugu.sql` + assert all 11 QRTZ_* tables. Offline unit still in `XuguSchemaResourceTest`. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_DDL_002 | BOOLEAN / BIGINT types accepted by Xugu | covered-live | `com.xugu.quartz.it.XuguSchemaIT#booleanColumnsExist_Q_DDL_002` | integration | Entrypoint: live column metadata BOOLEAN/BIT on JOB_DETAILS, BIGINT on TRIGGERS. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_DDL_003 | FK relationships intact | covered-live | `com.xugu.quartz.it.XuguSchemaIT#foreignKeysIntact_Q_DDL_003` | integration | Entrypoint: live `getImportedKeys` QRTZ_TRIGGERS → QRTZ_JOB_DETAILS. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |

### Job lifecycle (`Q_JOB_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_JOB_001 | storeJob / retrieveJob | covered-live | `com.xugu.quartz.it.XuguJobLifecycleIT#storeAndRetrieveJob_Q_JOB_001` | integration | Entrypoint: addJob + getJobDetail JobDataMap round-trip. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_JOB_002 | storeJob replace / update JobDetail | covered-live | `com.xugu.quartz.it.XuguJobLifecycleIT#replaceJobDetail_Q_JOB_002` | integration | Entrypoint: addJob replace=true updates JobDetail. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_JOB_003 | deleteJob cascading | covered-live | `com.xugu.quartz.it.XuguJobLifecycleIT#deleteJobCascading_Q_JOB_003` | integration | Entrypoint: deleteJob removes job + associated triggers. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_JOB_004 | durable job without trigger | covered-live | `com.xugu.quartz.it.XuguJobLifecycleIT#durableJobWithoutTrigger_Q_JOB_004` | integration | Entrypoint: durable JobDetail persists with no triggers. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_JOB_005 | requestsRecovery flag persist | covered-live | `com.xugu.quartz.it.XuguJobLifecycleIT#requestsRecoveryFlagPersist_Q_JOB_005` | integration | Entrypoint: requestsRecovery round-trip via JobDetail getter. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_JOB_006 | concurrentExectionDisallowed (nonconcurrent) persist | covered-live | `com.xugu.quartz.it.XuguJobLifecycleIT#nonconcurrentFlagsPersist_Q_JOB_006` | integration | Entrypoint: RecordingJob annotations → isConcurrentExectionDisallowed / isPersistJobDataAfterExecution. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_JOB_007 | JobDataMap BLOB round-trip | covered-live | `com.xugu.quartz.it.XuguJobLifecycleIT#jobDataMapBlobRoundTrip_Q_JOB_007` | integration | Entrypoint: Serializable List JobDataMap via JDBC BLOB. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_JOB_008 | useProperties string map round-trip | covered-live | `com.xugu.quartz.it.XuguJobLifecycleIT#usePropertiesStringMapRoundTrip_Q_JOB_008` | integration | Entrypoint: jobStore.useProperties=true string map path. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |

### Trigger types (`Q_TRG_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_TRG_001 | SimpleTrigger persist/fire schedule | covered-live | `com.xugu.quartz.it.XuguTriggerTypesIT#simpleTriggerRoundTrip_Q_TRG_001` | integration | Entrypoint: SimpleTrigger repeatCount/interval round-trip. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_TRG_002 | CronTrigger persist | covered-live | `com.xugu.quartz.it.XuguTriggerTypesIT#cronTriggerRoundTrip_Q_TRG_002` | integration | Entrypoint: Cron expression + TimeZone round-trip. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_TRG_003 | CalendarIntervalTrigger persist | covered-live | `com.xugu.quartz.it.XuguTriggerTypesIT#calendarIntervalTriggerRoundTrip_Q_TRG_003` | integration | Entrypoint: CalendarInterval interval unit/value round-trip. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_TRG_004 | DailyTimeIntervalTrigger persist | covered-live | `com.xugu.quartz.it.XuguTriggerTypesIT#dailyTimeIntervalTriggerRoundTrip_Q_TRG_004` | integration | Entrypoint: days-of-week + TimeOfDay round-trip. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_TRG_005 | BlobTrigger persist | covered-live | `com.xugu.quartz.it.XuguTriggerTypesIT#blobTriggerRoundTrip_Q_TRG_005` | integration | Entrypoint: custom `CustomBlobTrigger` (AbstractTrigger) → QRTZ_BLOB_TRIGGERS; Quartz 2.3.2 has no BlobTriggerImpl. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_TRG_006 | trigger state transitions (WAITING/PAUSED/…) | covered-live | `com.xugu.quartz.it.XuguTriggerTypesIT#triggerPauseState_Q_TRG_006` | integration | Entrypoint: pause/resume; API NORMAL↔PAUSED (DB WAITING). Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_TRG_007 | replace trigger for job | covered-live | `com.xugu.quartz.it.XuguTriggerTypesIT#rescheduleJob_Q_TRG_007` | integration | Entrypoint: rescheduleJob replaces SimpleTrigger fields. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |

### Calendar (`Q_CAL_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_CAL_001 | store/retrieve/remove Calendar | covered-live | `com.xugu.quartz.it.XuguCalendarAndPauseIT#calendarStoreRetrieveRemove_Q_CAL_001` | integration | HolidayCalendar add/get/delete via JobStore. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_CAL_002 | calendar bound to trigger excludes fire | covered-live | `com.xugu.quartz.it.XuguCalendarAndPauseIT#calendarBoundToCronSkipsExcluded_Q_CAL_002` | integration | Cron + modifiedByCalendar skips excluded noon. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |

### Pause / resume (`Q_PSE_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_PSE_001 | pause/resume job | covered-live | `com.xugu.quartz.it.XuguCalendarAndPauseIT#pauseResumeJob_Q_PSE_001` | integration | pauseJob / resumeJob → trigger PAUSED/NORMAL. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_PSE_002 | pause/resume trigger | covered-live | `com.xugu.quartz.it.XuguCalendarAndPauseIT#pauseResumeTrigger_Q_PSE_002` | integration | pauseTrigger / resumeTrigger. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_PSE_003 | pause/resume trigger group | covered-live | `com.xugu.quartz.it.XuguCalendarAndPauseIT#pauseResumeTriggerGroup_Q_PSE_003` | integration | pauseTriggers/resumeTriggers(GroupMatcher). Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |

### Scheduling execution (`Q_EXE_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_EXE_001 | job executes and FiredTriggers bookkeeping | covered-live | `com.xugu.quartz.it.XuguExecutionMisfireIT#jobExecutesNearTerm_Q_EXE_001` | integration | Near-term SimpleTrigger → RecordingJob.EXECUTIONS via spin-wait. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_EXE_002 | @DisallowConcurrentExecution respected | covered-live | `com.xugu.quartz.it.XuguExecutionMisfireIT#disallowConcurrentRespectsOverlap_Q_EXE_002` | integration | SlowNonConcurrentJob overlapping fires; MAX_ACTIVE ≤ 1. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |

### Misfire (`Q_MIS_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_MIS_001 | misfire instruction applied after threshold | covered-live | `com.xugu.quartz.it.XuguExecutionMisfireIT#misfireInstructionApplied_Q_MIS_001` | integration | Short misfireThreshold + past trigger FIRE_NOW → execute. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |

### Cluster / locks (`Q_CLU_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_CLU_001 | QRTZ_LOCKS rows usable | covered-live | `com.xugu.quartz.it.XuguClusterIT#locksRowsUsable_Q_CLU_001` | integration | Clustered JobStoreTX uses StdRowLockSemaphore: scheduleJob acquires TRIGGER_ACCESS after check-in STATE_ACCESS; both rows present in QRTZ_LOCKS. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_CLU_002 | scheduler state check-in | covered-live | `com.xugu.quartz.it.XuguClusterIT#schedulerStateCheckIn_Q_CLU_002` | integration | Clustered start → QRTZ_SCHEDULER_STATE instance row. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_CLU_003 | two schedulers same tables cluster mode | covered-live | `com.xugu.quartz.it.XuguClusterIT#dualClusteredSchedulersExclusiveFire_Q_CLU_003` | integration | Dual AUTO instances same sched name; both check in; one-shot fires once. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |

### JobStore modes (`Q_JST_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_JST_001 | JobStoreTX standalone | covered-live | `com.xugu.quartz.it.XuguJobLifecycleIT#storeAndRetrieveJob_Q_JOB_001` | integration | Representative gated IT via `QuartzSchedulerTestSupport` (`jobStore.class=JobStoreTX` + XuguDelegate). Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_JST_002 | Spring LocalDataSourceJobStore path (demo) | covered-live | `com.xugu.quartz.demo.it.DemoTaskLifecycleIT#springJdbcJobStore_Q_JST_002` | user | Spring Boot JDBC JobStore (LocalDataSourceJobStore). Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |

### Config contract (`Q_CFG_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_CFG_001 | XuguDelegate FQCN configurable | covered | `com.xugu.quartz.XuguJobStoreConfigTest#driverDelegateClass_Q_CFG_001` | unit | Offline JobStoreTX set/get `driverDelegateClass` (Task 11); inheritance/FQCN still in `XuguDelegateTest`. |
| Q_CFG_002 | platform=xugu resolves schema resource | covered-live | `com.xugu.quartz.demo.it.DemoTaskLifecycleIT#platformXuguSchemaResource_Q_CFG_002` | user | Live classpath assert `tables_xugu.sql` (offline smoke remains in `DemoOfflineSmokeTest`). Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_CFG_003 | tablePrefix honored | covered | `com.xugu.quartz.XuguJobStoreConfigTest#tablePrefixHonored_Q_CFG_003` | unit | Offline JobStoreTX `tablePrefix` set/get (Task 11). Live prefix usage via IT support props. |

### User path — demo (`Q_USR_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_USR_001 | demo create simple job | covered-live | `com.xugu.quartz.demo.it.DemoTaskLifecycleIT#createSimpleJob_Q_USR_001` | user | TaskService create. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_USR_002 | demo pause job | covered-live | `com.xugu.quartz.demo.it.DemoTaskLifecycleIT#pauseJob_Q_USR_002` | user | TaskService pause. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_USR_003 | demo resume job | covered-live | `com.xugu.quartz.demo.it.DemoTaskLifecycleIT#resumeJob_Q_USR_003` | user | TaskService resume. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_USR_004 | demo update/reschedule | covered-live | `com.xugu.quartz.demo.it.DemoTaskLifecycleIT#reschedule_Q_USR_004` | user | TaskService reschedule interval. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_USR_005 | demo delete job | covered-live | `com.xugu.quartz.demo.it.DemoTaskLifecycleIT#deleteJob_Q_USR_005` | user | TaskService delete. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |
| Q_USR_006 | demo global listeners observable | covered-live | `com.xugu.quartz.demo.it.DemoTaskLifecycleIT#globalTriggerListenerObservable_Q_USR_006` | user | DemoTriggerListener fire flag. Live PASS 2026-07-21 on node1 (`192.168.2.239:5287`). |

### Negative — explicit non-support (`Q_NEG_*`)

| matrix_id | capability | status | entrypoint | gate | notes |
|---|---|---|---|---|---|
| Q_NEG_001 | RAMJobStore not claimed | negative-only | `contracts/xugu-quartz-dialect.contract.md` §5; `docs/user-guide/04-feature-matrix.md` | negative | Documented non-claim — must not advertise RAMJobStore support. |
| Q_NEG_002 | Terracotta not claimed | negative-only | `contracts/xugu-quartz-dialect.contract.md` §5; `docs/user-guide/04-feature-matrix.md` | negative | Documented non-claim — must not advertise Terracotta JobStore support. |

---

## Summary (live promotion 2026-07-21)

| status | count |
|---|---|
| covered | 2 (`Q_CFG_001`, `Q_CFG_003` — unit-only) |
| covered-live | 38 |
| known-limit-documented | 0 |
| negative-only | 2 (`Q_NEG_001`, `Q_NEG_002`) |
| gap | **0** |
| **Total rows** | **42** |

**Design §4 domains covered:** DDL, Job lifecycle, Trigger types, Calendar, Pause/resume, Execution, Misfire, Cluster/locks, JobStore modes, Config contract, User path (demo), Negative rows.

Live elevation: dialect IT 35/35 PASS + demo IT 11/11 PASS on node1 (`192.168.2.239:5287`). Unit-only config rows remain `covered`.

---

## Document history

| Date | Change |
|---|---|
| 2026-07-21 | Live node1: promote 38 rows → `covered-live` after dialect 35/35 + demo 11/11 PASS; Q_CLU_001 fixed (lazy TRIGGER_ACCESS); summary 2 covered / 38 covered-live / 2 negative-only / 0 gap |
| 2026-07-21 | Task 14: close matrix audit — document `covered-live` promotion requires live gate PASS; summary 40 covered / 0 covered-live / 2 negative-only / 0 gap |
| 2026-07-21 | Task 13: Q_NEG_001/002 → `negative-only` (documented non-claims); summary 40 covered / 2 negative-only / 0 gap |
| 2026-07-21 | Task 12: Q_USR_001–006 + Q_JST_002 + Q_CFG_002 → `covered` via demo-spring-boot (not `covered-live`); summary 40/2 |
| 2026-07-21 | Task 11 review fix: Q_JST_001 entrypoint → `XuguJobLifecycleIT#storeAndRetrieveJob_Q_JOB_001` (`Class#method`) |
| 2026-07-21 | Task 11: Q_CFG_001/003 → `covered` via `XuguJobStoreConfigTest`; Q_JST_001 → `covered` via JobStoreTX in IT support (not `covered-live`); summary 32/10 |
| 2026-07-21 | Task 10: Q_CLU_001–003 → `covered` via `XuguClusterIT` (entrypoint exists; live PASS not proven); summary 30/12 |
| 2026-07-21 | Task 9: Q_EXE_001–002 + Q_MIS_001 → `covered` via `XuguExecutionMisfireIT` (entrypoint exists; live PASS not proven); summary 27/15 |
| 2026-07-21 | Task 8: Q_CAL_001–002 + Q_PSE_001–003 → `covered` via `XuguCalendarAndPauseIT` (entrypoint exists; live PASS not proven); summary 24/18 |
| 2026-07-21 | Task 7: Q_TRG_001–007 → `covered` via `XuguTriggerTypesIT` (entrypoint exists; live PASS not proven; Blob via CustomBlobTrigger); summary 19/23 |
| 2026-07-21 | Task 6: Q_JOB_001–008 → `covered` via `XuguJobLifecycleIT` (entrypoint exists; live PASS not proven); summary 12/30 |
| 2026-07-21 | Task 5 fix: Q_DDL_001–003 demoted to `covered` (entrypoint exists; live PASS not proven); summary 4/38 |
| 2026-07-21 | Task 5: Q_DDL_001–003 entrypoints via `XuguSchemaIT` (status corrected to `covered`) |
| 2026-07-21 | Initial matrix SSOT — 42 rows, Task 2 unit coverage for Q_CFG_001 / Q_DDL_001 |
