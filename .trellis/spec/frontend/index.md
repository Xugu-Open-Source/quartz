# Frontend Guidelines — N/A

> This repository is a **Java dialect library** for Quartz × XuguDB. It has **no frontend / UI product surface**.

---

## Status

| Guide | Status |
|-------|--------|
| Directory Structure | **N/A** — use [backend/directory-structure.md](../backend/directory-structure.md) |
| Component Guidelines | **N/A** |
| Hook Guidelines | **N/A** |
| State Management | **N/A** |
| Quality Guidelines | **N/A** — use [backend/quality-guidelines.md](../backend/quality-guidelines.md) |
| Type Safety | **N/A** |

Do not fill these files with React/Vue/SPA templates. Trellis still lists a `frontend` layer for tooling compatibility; treat it as inactive.

---

## Where to look instead

| Need | Path |
|---|---|
| Modules & packages | `.trellis/spec/backend/directory-structure.md` |
| Testing / matrix | `.trellis/spec/backend/quality-guidelines.md` |
| Schema / JobStore | `.trellis/spec/backend/database-guidelines.md` |
| Consumer demo (HTTP sample only) | `demo-spring-boot/` — not a frontend app |

---

## Pre-Development Checklist

- [ ] Confirm the change belongs under `dialect/`, `demo-spring-boot/`, `contracts/`, or `docs/` — not a UI package.
- [ ] Follow [backend/index.md](../backend/index.md).

---

**Language**: English.
