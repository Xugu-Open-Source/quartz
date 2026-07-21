# 01 — Install

## Prerequisites

| Item | Requirement |
|---|---|
| JDK | **8** (`1.8`) |
| Maven | 3.6+ (or sibling Maven Wrapper — see below) |
| Xugu JDBC | `com.xugudb:xugu-jdbc:12.3.6` in local `.m2` |
| XuguDB | Required only for live integration / demo IT |

## Install `xugu-jdbc` (if missing)

If `com.xugudb:xugu-jdbc:12.3.6` is not already in your local Maven repository:

```bash
mvn install:install-file \
  -Dfile=path/to/xugu-jdbc-12.3.6.jar \
  -DgroupId=com.xugudb \
  -DartifactId=xugu-jdbc \
  -Dversion=12.3.6 \
  -Dpackaging=jar
```

## Build this repository

From the repo root:

```bash
mvn clean install
```

Dialect only (faster for library consumers):

```bash
mvn -pl dialect -am clean install
```

### Maven Wrapper note (Windows / no global `mvn`)

This repo does not ship `mvnw`. If you use the sibling wrapper from other Xugu dialect workspaces:

```text
E:\Work\java\hibernate-dialect\mvnw.cmd -f E:\Work\java\Quartz\pom.xml clean install
```

PowerShell: quote system properties, e.g. `"-Dxugu.run.integration=true"`.

## Consumer GAV

```xml
<dependency>
  <groupId>org.quartz-scheduler</groupId>
  <artifactId>quartz</artifactId>
  <version>2.3.2</version>
</dependency>
<dependency>
  <groupId>com.xugu</groupId>
  <artifactId>xugu-quartz-dialect</artifactId>
  <version>2.3.2</version>
</dependency>
<!-- plus xugu-jdbc at runtime -->
```

| Item | Value |
|---|---|
| Dialect | `com.xugu:xugu-quartz-dialect:2.3.2` |
| Quartz | `org.quartz-scheduler:quartz:2.3.2` |
| JDBC | `com.xugudb:xugu-jdbc:12.3.6` |

Next: [02 — Configuration](02-configuration.md).
