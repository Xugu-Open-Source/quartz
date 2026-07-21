# Cross-Layer Thinking Guide

> **Purpose**: Think through dialect ↔ contracts ↔ demo ↔ docs before implementing.

---

## The Problem

Most bugs happen at **layer boundaries**, not inside a single class.

Common cross-layer bugs in this repo:

- Contract claims FQCN A; demo wires FQCN B
- Matrix says `covered-live`; Surefire only skipped
- User guide command does not exercise the claimed `Class#method`
- Schema resource path differs between jar and Spring `platform=xugu`

---

## Layers in this project

```text
contracts/  (public truth + matrix SSOT)
    ↕
dialect/    (XuguDelegate + tables_xugu.sql + unit/IT)
    ↕
demo-spring-boot/  (consumer path + user IT)
    ↕
docs/user-guide/   (install / configure / verify)
```

There is **no frontend layer**. Ignore SPA/API↔UI examples from generic templates.

---

## Before implementing

### Step 1: Map the flow

```text
Capability → matrix_id → entrypoint (Class#method) → gate (unit|integration|user|negative)
         → contract wording → user-guide verify step
```

### Step 2: Check each boundary

| Boundary | Ask |
|---|---|
| Contract ↔ dialect | Do GAV / FQCN / schema path match shipped code? |
| Dialect ↔ IT | Does the entrypoint exist and name the `matrix_id`? |
| IT ↔ matrix status | `covered` vs `covered-live` justified? |
| Demo ↔ docs | Do verify commands match `03-verify.md`? |
| Negative ↔ marketing | Are `Q_NEG_*` still non-claims? |

### Step 3: Define the acceptance evidence

- Offline: `mvn test` PASS
- Live: gate on + real DB + PASS before `covered-live`
- Docs: one command or checklist step per claimed path

---

## Common mistakes

1. **Implicit live proof** — assuming skipped IT counts as coverage elevation.
2. **Docs-only “coverage”** — writing user-guide text without a matrix entrypoint.
3. **Dual sources of truth** — copying matrix tables into README instead of linking SSOT.
4. **Scope creep** — treating non-JDBC Quartz APIs as in-scope (see design §4).

---

## Checklist

- [ ] Matrix row updated (or explicitly N/A / negative-only)
- [ ] Entrypoint re-runnable
- [ ] Contract still accurate
- [ ] User guide still accurate
- [ ] No frontend assumptions
