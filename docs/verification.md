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

## Live

```text
mvn -pl dialect test "-Dxugu.run.integration=true"
→ BUILD SUCCESS, IT skipped (29 skipped) — SKIPPED_INFRA
```

Probes:

- `127.0.0.1:5138` — unreachable  
- `192.168.2.239:5138` — unreachable  

## Design §10 checklist

| Item | Status |
|---|---|
| Parent + dialect + demo modules build | PASS (offline) |
| tables_xugu.sql parity with v2.3.2-xugu | PASS (DDL body match; header documents XuguDelegate) |
| XuguDelegate published | PASS |
| contracts published | PASS |
| regression matrix domains | PASS (entrypoints; live→covered-live pending infra) |
| Unit tests offline | PASS |
| Gated IT suite present | PASS (SKIPPED_INFRA) |
| Demo user path | PASS offline mocks; live IT pending infra |
| Zero unexplained gap | PASS (Q_TRG_005 known-limit documented) |
| No upstream Quartz sources vendored | PASS |

**Human Gate:** Promote rows to `covered-live` when XuguDB lab is available.
