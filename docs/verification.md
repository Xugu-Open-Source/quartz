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

## Live (lab XuguDB, 2026-07-21)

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

**Command:**

```text
mvn -pl dialect test "-Dxugu.run.integration=true"
→ BUILD FAILURE
→ Tests run: 35, Failures: 1, Errors: 0, Skipped: 0
```

IT connected to real DB (not skipped). Breakdown: 34 passed, 1 failed.

**Failure:**

- `com.xugu.quartz.it.XuguClusterIT.locksRowsUsable_Q_CLU_001`
- Root cause: expected `TRIGGER_ACCESS` lock row in `QRTZ_LOCKS`, observed only `[STATE_ACCESS]`
  (`AssertionFailedError` at line 52)

**Not run:** full reactor / `demo-spring-boot` live IT (blocked by dialect module failure).

**Earlier probe (obsolete for this lab):** `*:5138` unreachable — superseded by 5287/5288/5289 above.

**Matrix note:** Do **not** promote rows to `covered-live` until the live dialect suite is green (Q_CLU_001 still failing).

## Design §10 checklist

| Item | Status |
|---|---|
| Parent + dialect + demo modules build | PASS (offline) |
| tables_xugu.sql parity with v2.3.2-xugu | PASS (DDL body match; header documents XuguDelegate) |
| XuguDelegate published | PASS |
| contracts published | PASS |
| regression matrix domains | PASS (entrypoints; live→covered-live blocked by Q_CLU_001) |
| Unit tests offline | PASS |
| Gated IT suite present | PARTIAL LIVE — 34/35 pass on node1; 1 fail (Q_CLU_001) |
| Demo user path | PASS offline mocks; live IT not re-run (dialect gate failed) |
| Zero unexplained gap | PASS (Q_TRG_005 known-limit documented) |
| No upstream Quartz sources vendored | PASS |

**Human Gate:** Re-run live suite after Q_CLU_001 fix; only then promote matrix rows to `covered-live`.
