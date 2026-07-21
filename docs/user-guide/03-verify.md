# 03 — Verify (regression runbook)

Commands below match the [public contract](../../contracts/xugu-quartz-dialect.contract.md) §6 and exercise rows in the [regression matrix SSOT](../../contracts/quartz-xugu-regression-baseline.md).

## Environment

| Variable / property | Purpose |
|---|---|
| `XUGU_RUN_IT=true` | Enable live IT gate (env) |
| `-Dxugu.run.integration=true` | Enable live IT gate (Maven) |
| `XUGU_JDBC_URL` | JDBC URL (default `jdbc:xugu://127.0.0.1:5138/quartz_it?compatiblemode=NONE`) |
| `XUGU_USER` | DB user (default `SYSDBA`) |
| `XUGU_PASSWORD` | DB password (default `SYSDBA`) |

### One-time DB setup

```sql
CREATE DATABASE quartz_it;
```

Apply Quartz tables from classpath resource `org/quartz/impl/jdbcjobstore/tables_xugu.sql` (or temporarily set `spring.quartz.jdbc.initialize-schema=ALWAYS` for the demo).

Gate **off** or unreachable DB → tests **skip** (never fake-green). Skip ≠ fail; fail means assertion/runtime error with the gate on and a reachable DB.

### Maven Wrapper (optional)

If `mvn` is not on `PATH`:

```text
E:\Work\java\hibernate-dialect\mvnw.cmd -f E:\Work\java\Quartz\pom.xml ...
```

PowerShell: quote `-D` flags, e.g. `"-Dxugu.run.integration=true"`.

---

## Automated commands → matrix domains

### 1) Offline unit suite (always required)

```bash
mvn -q test
```

| Domains exercised | Examples |
|---|---|
| Config (`Q_CFG_*` unit rows) | `Q_CFG_001`, `Q_CFG_003` |
| Offline schema/resource unit | `XuguSchemaResourceTest`, demo `Q_CFG_002` classpath assert |
| Demo offline smoke | `DemoOfflineSmokeTest` |
| Live IT / demo IT | **Skipped** when gate off |

### 2) Full reactor with live integration gate

```bash
mvn -q test -Dxugu.run.integration=true
```

Equivalent: `XUGU_RUN_IT=true mvn -q test`

| Domains exercised | Examples |
|---|---|
| DDL | `Q_DDL_001`–`003` |
| Job lifecycle | `Q_JOB_001`–`008` |
| Triggers | `Q_TRG_001`–`007` |
| Calendar / pause | `Q_CAL_*`, `Q_PSE_*` |
| Execution / misfire | `Q_EXE_*`, `Q_MIS_*` |
| Cluster | `Q_CLU_001`–`003` |
| JobStoreTX path | `Q_JST_001` |
| Demo user-path IT (same reactor) | `Q_USR_*`, `Q_JST_002`, `Q_CFG_002` |

Promote matrix rows to `covered-live` only after a real XuguDB **PASS** (not skip).

### 3) Demo module + deps (user gate focus)

```bash
mvn -q -pl demo-spring-boot -am test -Dxugu.run.integration=true
```

| Domains exercised | Examples |
|---|---|
| Spring `LocalDataSourceJobStore` | `Q_JST_002` |
| Demo lifecycle | `Q_USR_001`–`006` |
| `platform=xugu` schema resource | `Q_CFG_002` |

---

## Manual Apifox / curl checklist (user gate)

Start the demo (after install + `quartz_it` + schema):

```bash
mvn -pl demo-spring-boot -am spring-boot:run
```

Base URL: `http://localhost:8080`

| # | Method | Path | Example | Expect | Matrix |
|---|---|---|---|---|---|
| 1 | POST | `/task/simpleJob` | `?jobName=demo&triggerName=demoTrig&intervalSeconds=10` | `{"status":"created"}` | `Q_USR_001` |
| 2 | POST | `/task/pause` | `?jobName=demo` | `{"status":"paused"}` | `Q_USR_002` |
| 3 | POST | `/task/resume` | `?jobName=demo` | `{"status":"resumed"}` | `Q_USR_003` |
| 4 | POST | `/task/reschedule` | `?triggerName=demoTrig&intervalSeconds=5` | `{"status":"rescheduled"}` | `Q_USR_004` |
| 5 | DELETE | `/task/deleteJob` | `?jobName=demo` | `{"status":"deleted"}` | `Q_USR_005` |

Listeners (`Q_USR_006`) are covered by gated IT; optionally watch demo logs for `DemoTriggerListener` while the job fires.

### curl examples

```bash
curl -X POST "http://localhost:8080/task/simpleJob?jobName=demo&triggerName=demoTrig&intervalSeconds=10"
curl -X POST "http://localhost:8080/task/pause?jobName=demo"
curl -X POST "http://localhost:8080/task/resume?jobName=demo"
curl -X POST "http://localhost:8080/task/reschedule?triggerName=demoTrig&intervalSeconds=5"
curl -X DELETE "http://localhost:8080/task/deleteJob?jobName=demo"
```

### Apifox

Import the five rows above as a collection; use query params (not JSON body). Run in order 1→5 against a fresh job name if re-running.

Next: [04 — Feature matrix](04-feature-matrix.md).
