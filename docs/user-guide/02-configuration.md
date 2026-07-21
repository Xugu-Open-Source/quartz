# 02 — Configuration

Baseline consumer configuration from design §7 and the [public contract](../../contracts/xugu-quartz-dialect.contract.md).

## Standalone Quartz properties

```properties
org.quartz.jobStore.class = org.quartz.impl.jdbcjobstore.JobStoreTX
org.quartz.jobStore.driverDelegateClass = com.xugu.quartz.XuguDelegate
# equivalently acceptable for baseline: org.quartz.impl.jdbcjobstore.StdJDBCDelegate
org.quartz.jobStore.tablePrefix = QRTZ_
org.quartz.jobStore.useProperties = false
```

Set **`driverDelegateClass` explicitly**. There is no Spring Boot starter / auto-config in the baseline.

## Spring Boot YAML (documented path)

```yaml
spring:
  datasource:
    url: ${XUGU_JDBC_URL:jdbc:xugu://127.0.0.1:5138/quartz_it?compatiblemode=NONE}
    username: ${XUGU_USER:SYSDBA}
    password: ${XUGU_PASSWORD:SYSDBA}
    driver-class-name: com.xugu.cloudjdbc.Driver
  quartz:
    job-store-type: jdbc
    jdbc:
      initialize-schema: NEVER   # or ALWAYS once; prefer NEVER after first init
      platform: xugu
    properties:
      org.quartz.jobStore.driverDelegateClass: com.xugu.quartz.XuguDelegate
```

## Schema resource

The dialect jar ships:

```text
org/quartz/impl/jdbcjobstore/tables_xugu.sql
```

With `platform: xugu`, Spring Boot resolves that classpath resource when the dialect jar is on the runtime classpath. Prefer applying SQL once (or `initialize-schema: ALWAYS` for a fresh DB), then keep `NEVER`.

## Database for live IT / demo

Default JDBC URL targets database **`quartz_it`**. Create it before live runs:

```sql
CREATE DATABASE quartz_it;
```

Or override `XUGU_JDBC_URL` / `XUGU_USER` / `XUGU_PASSWORD`. Do not commit production secrets.

Next: [03 — Verify](03-verify.md).
