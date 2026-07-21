# demo-spring-boot

Spring Boot 2.7 consumer demo for `xugu-quartz-dialect` (Quartz 2.3.2 JDBC JobStore on XuguDB).

## Prerequisites

1. JDK 8+, Maven
2. Install `xugu-jdbc` and build the dialect module (`mvn -pl dialect -am install`)
3. Create database `quartz_it` (or override `XUGU_JDBC_URL`)
4. Apply Quartz tables once:

```text
org/quartz/impl/jdbcjobstore/tables_xugu.sql
```

(from the dialect jar classpath), or temporarily set `spring.quartz.jdbc.initialize-schema=ALWAYS`.

## Run

```bash
mvn -pl demo-spring-boot -am spring-boot:run
```

## REST endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | `/task/simpleJob` | create job + simple trigger |
| POST | `/task/pause` | pause job |
| POST | `/task/resume` | resume job |
| POST | `/task/reschedule` | update trigger interval |
| DELETE | `/task/deleteJob` | delete job |

Example:

```bash
curl -X POST "http://localhost:8080/task/simpleJob?jobName=demo&triggerName=demoTrig&intervalSeconds=10"
```

## Tests

Offline (default, no live DB):

```bash
mvn -pl demo-spring-boot -am test
```

Live IT (gate on):

```bash
mvn -pl demo-spring-boot -am test -Dxugu.run.integration=true
```

## Config highlights

- `spring.quartz.job-store-type=jdbc`
- `spring.quartz.jdbc.platform=xugu`
- `org.quartz.jobStore.driverDelegateClass=com.xugu.quartz.XuguDelegate`
