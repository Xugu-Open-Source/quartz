# Library / Dialect Development Guidelines

> Coding guidelines for this **Java dialect library** (not a web backend). Spec language: **English**.

This repository ships a XuguDB adapter for Apache Quartz 2.3.2 JDBC JobStore. There is no application service layer, ORM, or HTTP API product surface beyond the optional demo.

---

## Pre-Development Checklist

Before changing dialect, demo, contracts, or docs:

1. Read [Directory Structure](./directory-structure.md) — module boundaries (`dialect/`, `demo-spring-boot/`, `contracts/`, `docs/`).
2. Read [Database Guidelines](./database-guidelines.md) — schema resource, JobStore, live gate rules.
3. Read [Quality Guidelines](./quality-guidelines.md) — testing gates, matrix SSOT, forbidden claims.
4. If touching failures / JobStore exceptions: [Error Handling](./error-handling.md).
5. If adding logs: [Logging Guidelines](./logging-guidelines.md).
6. Skim shared [Thinking Guides](../guides/index.md).

---

## Guidelines Index

| Guide | Description | Status |
|-------|-------------|--------|
| [Directory Structure](./directory-structure.md) | Modules, packages, real paths | Active |
| [Database Guidelines](./database-guidelines.md) | `tables_xugu.sql`, JobStore, IT gate | Active |
| [Error Handling](./error-handling.md) | Quartz / JDBC failure patterns | Active |
| [Quality Guidelines](./quality-guidelines.md) | Unit / IT / demo / matrix rules | Active |
| [Logging Guidelines](./logging-guidelines.md) | SLF4J via Quartz; secrets | Active |

---

## Quality Check (before claiming done)

- [ ] Offline `mvn test` (or `hibernate-dialect\mvnw.cmd -f …\Quartz\pom.xml test`) PASS
- [ ] No invented `covered-live` in `contracts/quartz-xugu-regression-baseline.md` without live PASS
- [ ] New capabilities have `matrix_id` + `Class#method` entrypoint
- [ ] `Q_NEG_*` stay `negative-only` (never advertised as supported)
- [ ] No upstream Quartz sources vendored as product code

---

**Language**: English (project Trellis index convention).
