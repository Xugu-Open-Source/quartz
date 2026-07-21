# 05 — Troubleshooting

## Driver class not found / cannot load `xugu-jdbc`

| Symptom | Cause | Fix |
|---|---|---|
| `ClassNotFoundException: com.xugu.cloudjdbc.Driver` | JDBC jar missing from classpath / `.m2` | Install `com.xugudb:xugu-jdbc:12.3.6` ([01 — Install](01-install.md)) and depend on it at runtime |
| Connection refused / auth errors | Wrong host, port, user, or DB name | Check `XUGU_JDBC_URL` / `XUGU_USER` / `XUGU_PASSWORD`; create `quartz_it` |

Default demo driver class: `com.xugu.cloudjdbc.Driver`.

## `platform=xugu` schema not found

Spring Boot looks for:

```text
org/quartz/impl/jdbcjobstore/tables_xugu.sql
```

| Symptom | Fix |
|---|---|
| Schema init fails / resource missing | Ensure `com.xugu:xugu-quartz-dialect` is on the **runtime** classpath of the app |
| Wrong path | Do not relocate the SQL; keep Quartz-standard resource path |
| Prefer manual DDL | Apply `tables_xugu.sql` once, keep `initialize-schema: NEVER` |

## BOOLEAN / type issues on Xugu

Baseline DDL uses Xugu-accepted types (BOOLEAN/BIT flags, BIGINT). If column metadata or inserts fail:

1. Confirm tables were created from **this** dialect’s `tables_xugu.sql`, not a foreign vendor script.
2. Prefer JDBC URL with `compatiblemode=NONE` (default IT URL).
3. Re-run gated DDL IT (`Q_DDL_002`) after fixing schema.

## Integration gate skipped vs failed

| Outcome | Meaning |
|---|---|
| **Skipped** | Gate off (`xugu.run.integration` / `XUGU_RUN_IT` not `true`), **or** DB unreachable — expected; not a regression failure |
| **Failed** | Gate on, DB reachable, assertion or runtime error — real defect or env misconfig |

Never treat skip as `covered-live`. Enable the gate and prove PASS on real XuguDB before promoting matrix rows.

```bash
# Gate on (bash)
mvn -q test -Dxugu.run.integration=true

# PowerShell — quote the property
mvn -q test "-Dxugu.run.integration=true"
```

## Out of scope (do not claim)

| Area | Matrix |
|---|---|
| RAMJobStore | `Q_NEG_001` (`negative-only`) |
| Terracotta JobStore | `Q_NEG_002` (`negative-only`) |

Back to [user guide index](README.md).
