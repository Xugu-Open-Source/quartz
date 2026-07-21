# xugu-quartz-dialect

Standalone **XuguDB dialect adapter** for [Apache Quartz](https://quartz-scheduler.org/) 2.3.2. This repository is **not** a Quartz source fork — it ships a small library (`com.xugu:xugu-quartz-dialect`) that consumers add alongside the official `org.quartz-scheduler:quartz:2.3.2` artifact and Xugu JDBC.

## Maven coordinates

| Item | Value |
|---|---|
| Parent | `com.xugu:xugu-quartz-dialect-parent:2.3.2` |
| Dialect library | `com.xugu:xugu-quartz-dialect:2.3.2` |
| Baseline Quartz | `org.quartz-scheduler:quartz:2.3.2` |

## Modules

| Module | Artifact | Status |
|---|---|---|
| `dialect/` | `com.xugu:xugu-quartz-dialect` | Core dialect (stub in Task 1; implementation follows) |
| `demo-spring-boot/` | _(planned)_ | Spring Boot consumer demo |
| `contracts/` | _(docs)_ | Public contracts and regression baseline |
| `docs/user-guide/` | _(docs)_ | Install, configure, verify, troubleshoot |

## Design & documentation

- **Design spec:** [docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md](docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md)
- **User guide:** `docs/user-guide/` _(planned)_

## Verify

Offline unit tests (default):

```bash
mvn -q test
```

Live integration tests against XuguDB (requires JDBC env; skipped when gate is off):

```bash
XUGU_RUN_IT=true mvn -q test
```

Validate parent POM only:

```bash
mvn -q -N validate
```
