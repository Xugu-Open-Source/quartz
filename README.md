# xugu-quartz-dialect

Standalone **XuguDB dialect adapter** for [Apache Quartz](https://quartz-scheduler.org/) 2.3.2. This repository is **not** a Quartz source fork — it ships a small library (`com.xugu:xugu-quartz-dialect`) that consumers add alongside the official `org.quartz-scheduler:quartz:2.3.2` artifact and Xugu JDBC.

## Maven coordinates

| Item | Value |
|---|---|
| Parent | `com.xugu:xugu-quartz-dialect-parent:2.3.3` |
| Dialect library | `com.xugu:xugu-quartz-dialect:2.3.3` |
| Baseline Quartz | `org.quartz-scheduler:quartz:2.3.2` |

## Modules

| Module | Artifact | Status |
|---|---|---|
| `dialect/` | `com.xugu:xugu-quartz-dialect` | Core dialect + gated IT |
| `demo-spring-boot/` | demo consumer | Spring Boot 2.7 user-path demo |
| `contracts/` | _(docs)_ | Public contracts and regression baseline |
| `docs/user-guide/` | _(docs)_ | Install, configure, verify, troubleshoot |

## Design & documentation

- **Design spec:** [docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md](docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md)
- **User guide:** [docs/user-guide/README.md](docs/user-guide/README.md) — install, configure, [verify runbook](docs/user-guide/03-verify.md), feature matrix, troubleshooting
- **Regression SSOT:** [contracts/quartz-xugu-regression-baseline.md](contracts/quartz-xugu-regression-baseline.md)

## Verify

Full runbook (env vars, `CREATE DATABASE quartz_it`, curl/Apifox): [docs/user-guide/03-verify.md](docs/user-guide/03-verify.md).

Offline unit tests (default):

```bash
mvn -q test
```

Live integration tests against XuguDB (requires JDBC env; skipped when gate is off):

```bash
mvn -q test -Dxugu.run.integration=true
# or: XUGU_RUN_IT=true mvn -q test
```

Demo user-path IT:

```bash
mvn -q -pl demo-spring-boot -am test -Dxugu.run.integration=true
```

Validate parent POM only:

```bash
mvn -q -N validate
```

If `mvn` is not on `PATH`, use sibling wrapper, e.g. `E:\Work\java\hibernate-dialect\mvnw.cmd -f E:\Work\java\Quartz\pom.xml …` (PowerShell: quote `"-Dxugu.run.integration=true"`).
