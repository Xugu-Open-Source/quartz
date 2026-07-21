# Code Reuse Thinking Guide

> **Purpose**: Prefer existing dialect/demo test support before inventing new helpers.

---

## The Problem

Duplicated JobStore setup and JDBC gate logic causes inconsistent skips, connection defaults, and schema apply paths.

---

## Before writing new code

### Step 1: Search first

```bash
rg "XuguITGate" dialect/
rg "QuartzSchedulerTestSupport" dialect/
rg "XuguSchemaApplier" .
rg "XuguIntegrationGate" demo-spring-boot/
```

### Step 2: Prefer these shared pieces

| Need | Reuse |
|---|---|
| Live gate (dialect) | `com.xugu.quartz.support.XuguITGate` |
| Scheduler props / JobStoreTX + XuguDelegate | `com.xugu.quartz.support.QuartzSchedulerTestSupport` |
| Apply `tables_xugu.sql` | `com.xugu.quartz.support.XuguSchemaApplier` (dialect) or demo `…demo.support.XuguSchemaApplier` |
| JDBC connection helpers | `XuguTestConnection` / `DemoXuguConnection` |
| Recording / slow jobs | `it/jobs/RecordingJob`, `SlowNonConcurrentJob`, `NoOpJob` |
| Blob trigger fixture | `it/triggers/CustomBlobTrigger` |
| Demo gate | `com.xugu.quartz.demo.support.XuguIntegrationGate` |

### Step 3: Ask

| Question | If yes |
|---|---|
| Does support already start a Scheduler with XuguDelegate? | Extend `QuartzSchedulerTestSupport` |
| Is this another matrix IT in the same domain? | Add a method to the existing `*IT` class |
| Am I copying env URL/user/password parsing? | Centralize in connection helper |
| Is this a documented non-feature? | Matrix `Q_NEG_*` + docs — do not add fake tests that claim support |

---

## Where new shared code belongs

| Kind | Location |
|---|---|
| Dialect IT helpers | `dialect/src/test/java/com/xugu/quartz/support/` |
| Dialect fixtures | `dialect/src/test/java/com/xugu/quartz/it/jobs/` or `…/triggers/` |
| Demo IT helpers | `demo-spring-boot/src/test/java/com/xugu/quartz/demo/support/` |
| Product API | `dialect/src/main/java/com/xugu/quartz/` only |

Do not put runtime helpers under `contracts/` or `docs/`.

---

## Anti-patterns

- Copy-paste full Scheduler factory into each IT method
- Second live-gate implementation with different env names
- Parallel matrix tables in README (link SSOT instead)
- New “utility” that re-implements `StdJDBCDelegate` wholesale

---

## Checklist

- [ ] Searched support packages
- [ ] Extended existing `*IT` when domain matches
- [ ] Matrix entrypoint points at one canonical method
- [ ] No duplicate gate semantics
