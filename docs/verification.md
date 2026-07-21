# Baseline verification evidence

**Date:** 2026-07-21  
**Branch:** `feature/xugu-quartz-dialect-baseline`

## Offline

```text
mvn -q test
→ BUILD SUCCESS
```

Includes dialect unit tests + gated IT (skipped when gate off) + demo offline smoke.  
`DemoTaskLifecycleIT` disabled offline via `@EnabledIf`.

## Live (lab XuguDB, 2026-07-21) — GREEN

**TCP probes (all succeeded):**

- `192.168.2.239:5287` → reachable (node1)
- `192.168.2.239:5288` → reachable (node2)
- `192.168.2.239:5289` → reachable (node3)

**URL used (node1):**  
`jdbc:xugu://192.168.2.239:5287/SYSTEM?compatiblemode=NONE&charset=UTF8`  
User: `SYSDBA` / Database: `SYSTEM` (lab defaults; password not recorded here)

**Env:**

```text
XUGU_JDBC_URL=jdbc:xugu://192.168.2.239:5287/SYSTEM?compatiblemode=NONE&charset=UTF8
XUGU_USER=SYSDBA
XUGU_PASSWORD=<lab>
XUGU_RUN_IT=true
```

### Dialect module

```text
mvn -pl dialect test "-Dxugu.run.integration=true"
→ BUILD SUCCESS
→ Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
```

### Demo module

```text
mvn -pl demo-spring-boot -am test "-Dxugu.run.integration=true"
→ BUILD SUCCESS
→ dialect: Tests run: 35, Failures: 0, Errors: 0, Skipped: 0
→ demo-spring-boot: Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
  (DemoOfflineSmokeTest 3 + DemoTaskLifecycleIT 8)
```

### Q_CLU_001 fix (same day)

**Earlier failure:** `XuguClusterIT.locksRowsUsable_Q_CLU_001` expected `TRIGGER_ACCESS` immediately after clustered `start()`, observed only `[STATE_ACCESS]`.

**Root cause:** `StdRowLockSemaphore` inserts lock rows lazily on first acquire. Cluster check-in inserts `STATE_ACCESS`; `TRIGGER_ACCESS` appears only after a trigger-path lock (e.g. `scheduleJob` with `lockOnInsert`).

**Fix:** After clustered start, `scheduleJob` a far-future one-shot job to force `TRIGGER_ACCESS`, then spin-wait until both standard lock rows exist in `QRTZ_LOCKS`.

**Matrix:** 38 integration/user rows promoted to `covered-live`; unit-only `Q_CFG_001` / `Q_CFG_003` remain `covered`. See `contracts/quartz-xugu-regression-baseline.md`.

**Earlier probe (obsolete for this lab):** `*:5138` unreachable — superseded by 5287/5288/5289 above.

## Design §10 checklist

| Item | Status |
|---|---|
| Parent + dialect + demo modules build | PASS (offline + live) |
| tables_xugu.sql parity with v2.3.2-xugu | PASS (DDL body match; header documents XuguDelegate) |
| XuguDelegate published | PASS |
| contracts published | PASS |
| regression matrix domains | PASS (38 `covered-live` on node1; 2 unit `covered`; 2 `negative-only`) |
| Unit tests offline | PASS |
| Gated IT suite present | PASS LIVE — dialect 35/35 on node1 |
| Demo user path | PASS LIVE — demo 11/11 on node1 |
| Zero unexplained gap | PASS (Q_TRG_005 CustomBlobTrigger path documented) |
| No upstream Quartz sources vendored | PASS |

**Human Gate:** Live suite green on node1; matrix rows promoted only where live PASS was proven.
