# Thinking Guides

> **Purpose**: Expand thinking before changing dialect, contracts, demo, or docs.

---

## Why Thinking Guides?

Most defects here come from **boundary drift**, not missing Java skill:

- Matrix status invents `covered-live` without live PASS
- Demo config drifts from `contracts/xugu-quartz-dialect.contract.md`
- Schema classpath path breaks Spring `platform=xugu`
- Negative rows get marketed as supported

---

## Available Guides

| Guide | Purpose | When to Use |
|-------|---------|-------------|
| [Code Reuse Thinking Guide](./code-reuse-thinking-guide.md) | Prefer existing IT support / fixtures | New IT or helper |
| [Cross-Layer Thinking Guide](./cross-layer-thinking-guide.md) | dialect ↔ contracts ↔ demo ↔ docs | Any capability change |

---

## Quick Reference: Thinking Triggers

### When to think about cross-layer issues

- [ ] Changing `XuguDelegate`, schema SQL, or JobStore properties
- [ ] Adding/updating a matrix row in `contracts/quartz-xugu-regression-baseline.md`
- [ ] Demo Spring config or `TaskService` behavior
- [ ] User-guide verify commands vs actual Surefire entrypoints
- [ ] Promoting status to `covered-live`

→ Read [Cross-Layer Thinking Guide](./cross-layer-thinking-guide.md)

### When to think about reuse

- [ ] New gated IT — check `dialect/.../support/QuartzSchedulerTestSupport`, `XuguITGate`, `XuguSchemaApplier`
- [ ] New demo IT — check `demo-spring-boot/.../support/`
- [ ] New job/trigger fixture — check `it/jobs/`, `it/triggers/`
- [ ] Duplicating connection/env defaults — centralize in support helpers

→ Read [Code Reuse Thinking Guide](./code-reuse-thinking-guide.md)

---

## Pre-Modification Rule (CRITICAL)

> Before changing ANY config value, FQCN, schema path, or matrix status, search first.

```bash
# Examples
rg "XuguDelegate" .
rg "tables_xugu.sql" .
rg "covered-live" contracts/
```

---

## How to Use

1. **Before coding**: skim the relevant guide + `.trellis/spec/backend/index.md`
2. **During coding**: if repeating IT setup, reuse support helpers
3. **After bugs**: capture prevention in backend guidelines (not frontend templates)

---

**Core Principle**: Matrix truth and live gate discipline beat speculative coverage.
