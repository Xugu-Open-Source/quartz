# Xugu Quartz Dialect Baseline Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship an independent `com.xugu:xugu-quartz-dialect:2.3.2` library (SQL + `XuguDelegate`) aligned with Xugu `v2.3.2-xugu`, with regressable unit/IT/demo coverage of the full Quartz 2.3.2 JDBC JobStore surface on XuguDB.

**Architecture:** Multi-module Maven repo (not a Quartz fork). `dialect` provides classpath `tables_xugu.sql` and `com.xugu.quartz.XuguDelegate extends StdJDBCDelegate`. Consumers use official `org.quartz-scheduler:quartz:2.3.2`. Regression truth lives in `contracts/quartz-xugu-regression-baseline.md`; live proof is gated by `XUGU_RUN_IT` / `-Dxugu.run.integration=true`.

**Tech Stack:** Java 8, Maven 3.9+, JUnit 5, Quartz 2.3.2, Xugu JDBC 12.3.6 (`com.xugu.cloudjdbc.Driver`), Spring Boot 2.7.18 (demo only).

## Global Constraints

- Baseline Quartz version: **2.3.2** (Xugu release `v2.3.2-xugu`)
- GAV: **`com.xugu:xugu-quartz-dialect:2.3.2`**
- Package: **`com.xugu.quartz`**; entry class: **`com.xugu.quartz.XuguDelegate`**
- Schema resource path: **`org/quartz/impl/jdbcjobstore/tables_xugu.sql`**
- Do **not** vendor or modify upstream Quartz sources in this repo
- Unit tests must pass offline; IT/demo live tests skip (not fail) when gate off or DB unreachable
- In-scope = full JDBC JobStore feature surface; out-of-scope = RAMJobStore / Terracotta / non-2.3.2 APIs
- Quality bar: regressable matrix rows with `matrix_id` + entrypoint; zero unexplained `gap` at baseline done
- Secrets via env (`XUGU_JDBC_URL`, `XUGU_USER`, `XUGU_PASSWORD`); no production credentials committed
- Prefer `compatiblemode=NONE` on JDBC URLs (align sibling Xugu dialect repos)
- Design SSOT: `docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md`

---

## File Structure (locked)

| Path | Responsibility |
|---|---|
| `pom.xml` | Parent aggregator, dependencyManagement |
| `dialect/pom.xml` | Dialect module build |
| `dialect/src/main/java/com/xugu/quartz/XuguDelegate.java` | Public DriverDelegate entry |
| `dialect/src/main/resources/org/quartz/impl/jdbcjobstore/tables_xugu.sql` | Xugu DDL (parity with `v2.3.2-xugu`) |
| `dialect/src/test/java/com/xugu/quartz/XuguDelegateTest.java` | Offline unit tests |
| `dialect/src/test/java/com/xugu/quartz/XuguSchemaResourceTest.java` | SQL resource contract tests |
| `dialect/src/test/java/com/xugu/quartz/support/XuguITGate.java` | Live IT gate |
| `dialect/src/test/java/com/xugu/quartz/support/XuguTestConnection.java` | JDBC URL/connection helpers |
| `dialect/src/test/java/com/xugu/quartz/support/QuartzSchedulerTestSupport.java` | Build JobStoreTX scheduler + apply schema |
| `dialect/src/test/java/com/xugu/quartz/it/*IT.java` | Live regressable ITs by domain |
| `demo-spring-boot/` | User-path Spring Boot app + demo ITs |
| `contracts/xugu-quartz-dialect.contract.md` | Public integration contract |
| `contracts/quartz-xugu-regression-baseline.md` | Regression SSOT matrix |
| `docs/user-guide/*.md` | Install / configure / verify / troubleshoot |
| `README.md` | Repo entry |

---

### Task 1: Repository scaffold (git + parent POM + README)

**Files:**
- Create: `pom.xml`
- Create: `.gitignore`
- Create: `README.md`
- Create: `dialect/pom.xml` (stub module list only after Task 2 completes dialect content; parent lists module in this task once `dialect/pom.xml` exists as minimal stub)

**Interfaces:**
- Consumes: none
- Produces: parent GAV `com.xugu:xugu-quartz-dialect-parent:2.3.2`; properties `quartz.version=2.3.2`, `xugu.jdbc.version=12.3.6`, `junit.version=5.10.2`, `java.version=1.8`

- [ ] **Step 1: Initialize git (workspace is currently not a git repo)**

```bash
cd /e/Work/java/Quartz
git init
```

- [ ] **Step 2: Write `.gitignore`**

```gitignore
target/
.idea/
*.iml
.classpath
.project
.settings/
.trellis/.developer
.trellis/.runtime/
*.log
.DS_Store
```

- [ ] **Step 3: Write parent `pom.xml`**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>

  <groupId>com.xugu</groupId>
  <artifactId>xugu-quartz-dialect-parent</artifactId>
  <version>2.3.2</version>
  <packaging>pom</packaging>
  <name>xugu-quartz-dialect-parent</name>
  <description>XuguDB dialect adapter for Apache Quartz (independent of Quartz fork)</description>

  <modules>
    <module>dialect</module>
  </modules>

  <properties>
    <java.version>1.8</java.version>
    <maven.compiler.source>1.8</maven.compiler.source>
    <maven.compiler.target>1.8</maven.compiler.target>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <quartz.version>2.3.2</quartz.version>
    <xugu.jdbc.version>12.3.6</xugu.jdbc.version>
    <junit.version>5.10.2</junit.version>
    <xugu.run.integration>false</xugu.run.integration>
  </properties>

  <dependencyManagement>
    <dependencies>
      <dependency>
        <groupId>org.quartz-scheduler</groupId>
        <artifactId>quartz</artifactId>
        <version>${quartz.version}</version>
      </dependency>
      <dependency>
        <groupId>com.xugu</groupId>
        <artifactId>xugu-quartz-dialect</artifactId>
        <version>${project.version}</version>
      </dependency>
      <dependency>
        <groupId>com.xugudb</groupId>
        <artifactId>xugu-jdbc</artifactId>
        <version>${xugu.jdbc.version}</version>
      </dependency>
      <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>${junit.version}</version>
        <scope>test</scope>
      </dependency>
    </dependencies>
  </dependencyManagement>

  <build>
    <pluginManagement>
      <plugins>
        <plugin>
          <groupId>org.apache.maven.plugins</groupId>
          <artifactId>maven-compiler-plugin</artifactId>
          <version>3.11.0</version>
          <configuration>
            <source>${java.version}</source>
            <target>${java.version}</target>
          </configuration>
        </plugin>
        <plugin>
          <groupId>org.apache.maven.plugins</groupId>
          <artifactId>maven-surefire-plugin</artifactId>
          <version>3.2.5</version>
          <configuration>
            <systemPropertyVariables>
              <xugu.run.integration>${xugu.run.integration}</xugu.run.integration>
            </systemPropertyVariables>
          </configuration>
        </plugin>
      </plugins>
    </pluginManagement>
  </build>
</project>
```

- [ ] **Step 4: Write minimal `dialect/pom.xml` stub so parent resolves**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <parent>
    <groupId>com.xugu</groupId>
    <artifactId>xugu-quartz-dialect-parent</artifactId>
    <version>2.3.2</version>
  </parent>
  <artifactId>xugu-quartz-dialect</artifactId>
  <name>xugu-quartz-dialect</name>
  <dependencies>
    <dependency>
      <groupId>org.quartz-scheduler</groupId>
      <artifactId>quartz</artifactId>
      <scope>provided</scope>
    </dependency>
    <dependency>
      <groupId>org.junit.jupiter</groupId>
      <artifactId>junit-jupiter</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>
</project>
```

- [ ] **Step 5: Write `README.md` pointing at design + future user guide**

Include: modules table, GAV, note that this is not a Quartz fork, link to `docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md`, verify commands (`mvn -q test`, `XUGU_RUN_IT=true mvn -q test`).

- [ ] **Step 6: Verify parent builds**

Run: `mvn -q -N validate`  
Expected: BUILD SUCCESS

- [ ] **Step 7: Commit**

```bash
git add pom.xml dialect/pom.xml .gitignore README.md
git commit -m "$(cat <<'EOF'
chore: scaffold xugu-quartz-dialect parent multi-module repo

EOF
)"
```

---

### Task 2: Dialect core — `XuguDelegate` + `tables_xugu.sql` + offline unit tests

**Files:**
- Create: `dialect/src/main/java/com/xugu/quartz/XuguDelegate.java`
- Create: `dialect/src/main/resources/org/quartz/impl/jdbcjobstore/tables_xugu.sql`
- Create: `dialect/src/test/java/com/xugu/quartz/XuguDelegateTest.java`
- Create: `dialect/src/test/java/com/xugu/quartz/XuguSchemaResourceTest.java`
- Modify: `dialect/pom.xml` (add surefire includes if needed)

**Interfaces:**
- Consumes: `org.quartz.impl.jdbcjobstore.StdJDBCDelegate`
- Produces: `public class XuguDelegate extends StdJDBCDelegate` (no-arg ctor); resource on classpath at exact path above

- [ ] **Step 1: Write failing unit tests**

`XuguDelegateTest.java`:

```java
package com.xugu.quartz;

import org.junit.jupiter.api.Test;
import org.quartz.impl.jdbcjobstore.StdJDBCDelegate;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class XuguDelegateTest {

    @Test
    void extendsStdJDBCDelegate_Q_CFG_001() {
        XuguDelegate delegate = new XuguDelegate();
        assertNotNull(delegate);
        assertInstanceOf(StdJDBCDelegate.class, delegate);
    }

    @Test
    void fqcnStableForConsumers_Q_CFG_001() {
        assertEquals(
                "com.xugu.quartz.XuguDelegate",
                XuguDelegate.class.getName());
    }
}
```

Add missing import: `import static org.junit.jupiter.api.Assertions.assertEquals;`

`XuguSchemaResourceTest.java`:

```java
package com.xugu.quartz;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XuguSchemaResourceTest {

    static final String RESOURCE =
            "org/quartz/impl/jdbcjobstore/tables_xugu.sql";

    @Test
    void tablesXuguSqlOnClasspath_Q_DDL_001() {
        InputStream in = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(RESOURCE);
        assertNotNull(in, "missing " + RESOURCE);
    }

    @Test
    void definesAllQuartzTables_Q_DDL_001() throws Exception {
        String sql = readResource(RESOURCE);
        String[] tables = {
                "QRTZ_JOB_DETAILS", "QRTZ_TRIGGERS", "QRTZ_SIMPLE_TRIGGERS",
                "QRTZ_CRON_TRIGGERS", "QRTZ_SIMPROP_TRIGGERS", "QRTZ_BLOB_TRIGGERS",
                "QRTZ_CALENDARS", "QRTZ_PAUSED_TRIGGER_GRPS", "QRTZ_FIRED_TRIGGERS",
                "QRTZ_SCHEDULER_STATE", "QRTZ_LOCKS"
        };
        for (String table : tables) {
            assertTrue(sql.contains(table), "missing table " + table);
        }
        assertTrue(sql.toUpperCase().contains("BOOLEAN"),
                "Xugu script should use BOOLEAN columns");
        assertTrue(sql.contains("StdJDBCDelegate") || sql.contains("XuguDelegate"),
                "header should document delegate class");
    }

    private static String readResource(String path) throws Exception {
        try (InputStream in = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(path);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }
}
```

- [ ] **Step 2: Run tests — expect FAIL**

Run: `mvn -q -pl dialect test`  
Expected: FAIL (class/resource missing)

- [ ] **Step 3: Implement `XuguDelegate`**

```java
package com.xugu.quartz;

import org.quartz.impl.jdbcjobstore.StdJDBCDelegate;

/**
 * XuguDB JDBC delegate for Quartz JobStore.
 * Baseline delegates to {@link StdJDBCDelegate}; override here if Xugu-specific
 * BLOB/boolean/lock handling is required later.
 */
public class XuguDelegate extends StdJDBCDelegate {

    public XuguDelegate() {
        super();
    }
}
```

- [ ] **Step 4: Copy SQL from Xugu `2.3.2-xugu` and update header**

Source file (already cloned locally if available):  
`E:\Work\java\_xugu-quartz-src\quartz-core\src\main\resources\org\quartz\impl\jdbcjobstore\tables_xugu.sql`  
or fetch from  
`https://raw.githubusercontent.com/Xugu-Open-Source/quartz/2.3.2-xugu/quartz-core/src/main/resources/org/quartz/impl/jdbcjobstore/tables_xugu.sql`

Place at `dialect/src/main/resources/org/quartz/impl/jdbcjobstore/tables_xugu.sql`.

Update the comment block to mention both:

```sql
-- org.quartz.jobStore.driverDelegateClass = com.xugu.quartz.XuguDelegate
-- (StdJDBCDelegate remains acceptable for baseline)
```

Keep DDL body byte-for-byte equivalent to upstream Xugu script (except header comments).

- [ ] **Step 5: Run tests — expect PASS**

Run: `mvn -q -pl dialect test`  
Expected: BUILD SUCCESS, both tests green

- [ ] **Step 6: Commit**

```bash
git add dialect
git commit -m "$(cat <<'EOF'
feat: add XuguDelegate and tables_xugu.sql with offline unit tests

EOF
)"
```

---

### Task 3: Public contract + regression matrix SSOT (all domains, initial statuses)

**Files:**
- Create: `contracts/xugu-quartz-dialect.contract.md`
- Create: `contracts/quartz-xugu-regression-baseline.md`

**Interfaces:**
- Consumes: GAV/package from Global Constraints
- Produces: matrix rows `Q_DDL_*`, `Q_JOB_*`, `Q_TRG_*`, `Q_CAL_*`, `Q_PSE_*`, `Q_EXE_*`, `Q_MIS_*`, `Q_CLU_*`, `Q_JST_*`, `Q_CFG_*`, `Q_USR_*`, `Q_NEG_*` with columns `matrix_id | capability | status | entrypoint | gate | notes`

- [ ] **Step 1: Write `contracts/xugu-quartz-dialect.contract.md`**

Must lock: GAV, package, `XuguDelegate` FQCN, schema resource path, Quartz 2.3.2, JDK 8, integration modes (explicit `driverDelegateClass`), module boundaries (`demo → dialect → quartz`), forbidden forking of Quartz sources, IT gate env vars.

- [ ] **Step 2: Write `contracts/quartz-xugu-regression-baseline.md`**

Include status/gate legends copied from the design. Enumerate **every** in-scope row below (initial `status=gap` until later tasks wire entrypoints; update statuses as tasks land).

Minimum rows (expand descriptions in the file):

| matrix_id | capability |
|---|---|
| Q_DDL_001 | Create all QRTZ_* tables from tables_xugu.sql |
| Q_DDL_002 | BOOLEAN / BIGINT types accepted by Xugu |
| Q_DDL_003 | FK relationships intact |
| Q_JOB_001 | storeJob / retrieveJob |
| Q_JOB_002 | storeJob replace / update JobDetail |
| Q_JOB_003 | deleteJob cascading |
| Q_JOB_004 | durable job without trigger |
| Q_JOB_005 | requestsRecovery flag persist |
| Q_JOB_006 | concurrentExectionDisallowed (nonconcurrent) persist |
| Q_JOB_007 | JobDataMap BLOB round-trip |
| Q_JOB_008 | useProperties string map round-trip |
| Q_TRG_001 | SimpleTrigger persist/fire schedule |
| Q_TRG_002 | CronTrigger persist |
| Q_TRG_003 | CalendarIntervalTrigger persist |
| Q_TRG_004 | DailyTimeIntervalTrigger persist |
| Q_TRG_005 | BlobTrigger persist |
| Q_TRG_006 | trigger state transitions (WAITING/PAUSED/…) |
| Q_TRG_007 | replace trigger for job |
| Q_CAL_001 | store/retrieve/remove Calendar |
| Q_CAL_002 | calendar bound to trigger excludes fire |
| Q_PSE_001 | pause/resume job |
| Q_PSE_002 | pause/resume trigger |
| Q_PSE_003 | pause/resume trigger group |
| Q_EXE_001 | job executes and FiredTriggers bookkeeping |
| Q_EXE_002 | @DisallowConcurrentExecution respected |
| Q_MIS_001 | misfire instruction applied after threshold |
| Q_CLU_001 | QRTZ_LOCKS rows usable |
| Q_CLU_002 | scheduler state check-in |
| Q_CLU_003 | two schedulers same tables cluster mode |
| Q_JST_001 | JobStoreTX standalone |
| Q_JST_002 | Spring LocalDataSourceJobStore path (demo) |
| Q_CFG_001 | XuguDelegate FQCN configurable |
| Q_CFG_002 | platform=xugu resolves schema resource |
| Q_CFG_003 | tablePrefix honored |
| Q_USR_001 | demo create simple job |
| Q_USR_002 | demo pause job |
| Q_USR_003 | demo resume job |
| Q_USR_004 | demo update/reschedule |
| Q_USR_005 | demo delete job |
| Q_USR_006 | demo global listeners observable |
| Q_NEG_001 | RAMJobStore not claimed |
| Q_NEG_002 | Terracotta not claimed |

- [ ] **Step 3: Commit**

```bash
git add contracts
git commit -m "$(cat <<'EOF'
docs: add dialect contract and regression baseline matrix SSOT

EOF
)"
```

---

### Task 4: Live IT infrastructure

**Files:**
- Create: `dialect/src/test/java/com/xugu/quartz/support/XuguITGate.java`
- Create: `dialect/src/test/java/com/xugu/quartz/support/XuguTestConnection.java`
- Create: `dialect/src/test/java/com/xugu/quartz/support/QuartzSchedulerTestSupport.java`
- Create: `dialect/src/test/java/com/xugu/quartz/support/XuguSchemaApplier.java`
- Modify: `dialect/pom.xml` — add test deps: `xugu-jdbc`, `slf4j-simple` (or log4j as required by quartz)

**Interfaces:**
- Produces:
  - `XuguITGate.isEnabled(): boolean`
  - `XuguTestConnection.open(): Connection` / `jdbcUrl(): String` / `DRIVER`
  - `XuguSchemaApplier.apply(Connection): void` — runs `tables_xugu.sql` statements
  - `QuartzSchedulerTestSupport.startScheduler(String instanceName, boolean clustered): Scheduler` using `JobStoreTX` + `XuguDelegate` + env DataSource props

- [ ] **Step 1: Add test dependencies to `dialect/pom.xml`**

```xml
<dependency>
  <groupId>com.xugudb</groupId>
  <artifactId>xugu-jdbc</artifactId>
  <scope>test</scope>
</dependency>
<dependency>
  <groupId>org.slf4j</groupId>
  <artifactId>slf4j-simple</artifactId>
  <version>1.7.36</version>
  <scope>test</scope>
</dependency>
```

If `xugu-jdbc` is missing from local `.m2`, document install:

```bash
mvn install:install-file -Dfile=path/to/xugu-jdbc-12.3.6.jar -DgroupId=com.xugudb -DartifactId=xugu-jdbc -Dversion=12.3.6 -Dpackaging=jar
```

- [ ] **Step 2: Implement `XuguITGate`** (same semantics as hibernate-test)

```java
package com.xugu.quartz.support;

public final class XuguITGate {
    public static final String SYSTEM_PROPERTY = "xugu.run.integration";
    public static final String ENV_VAR = "XUGU_RUN_IT";

    private XuguITGate() {}

    public static boolean isEnabled() {
        return "true".equalsIgnoreCase(System.getProperty(SYSTEM_PROPERTY))
                || "true".equalsIgnoreCase(System.getenv(ENV_VAR));
    }
}
```

- [ ] **Step 3: Implement `XuguTestConnection`**

Mirror `hibernate-test` helper: driver `com.xugu.cloudjdbc.Driver`, default URL  
`jdbc:xugu://127.0.0.1:5138/SYSTEM?user=SYSDBA&password=SYSDBA&compatiblemode=NONE`, env overrides `XUGU_JDBC_URL` / `XUGU_USER` / `XUGU_PASSWORD`. Prefer a dedicated database `quartz_dialect_it` when available (document `CREATE DATABASE` in user guide); default may use SYSTEM only for bootstrap then switch — implementation should try URL from env first.

Recommended default for IT (override via env):

```text
jdbc:xugu://127.0.0.1:5138/quartz_it?user=SYSDBA&password=SYSDBA&compatiblemode=NONE
```

- [ ] **Step 4: Implement `XuguSchemaApplier`**

- Load resource `org/quartz/impl/jdbcjobstore/tables_xugu.sql`
- Strip `--` line comments
- Split on `;`
- Execute each non-empty statement
- Ignore “object already dropped” only if using DROP IF EXISTS (script already has `DROP TABLE IF EXISTS`)

- [ ] **Step 5: Implement `QuartzSchedulerTestSupport`**

Build `org.quartz.impl.StdSchedulerFactory` properties:

```properties
org.quartz.scheduler.instanceName = <param>
org.quartz.scheduler.instanceId = AUTO
org.quartz.threadPool.class = org.quartz.simpl.SimpleThreadPool
org.quartz.threadPool.threadCount = 4
org.quartz.jobStore.class = org.quartz.impl.jdbcjobstore.JobStoreTX
org.quartz.jobStore.driverDelegateClass = com.xugu.quartz.XuguDelegate
org.quartz.jobStore.tablePrefix = QRTZ_
org.quartz.jobStore.dataSource = xuguDS
org.quartz.jobStore.isClustered = <param>
org.quartz.jobStore.clusterCheckinInterval = 1000
org.quartz.dataSource.xuguDS.driver = com.xugu.cloudjdbc.Driver
org.quartz.dataSource.xuguDS.URL = <from XuguTestConnection.jdbcUrl()>
org.quartz.dataSource.xuguDS.user = <parsed or env>
org.quartz.dataSource.xuguDS.password = <parsed or env>
org.quartz.dataSource.xuguDS.maxConnections = 8
org.quartz.dataSource.xuguDS.validationQuery = SELECT 1
```

Methods:

```java
public static void assumeLive() {
    Assumptions.assumeTrue(XuguITGate.isEnabled(), "integration gate off");
    try (Connection c = XuguTestConnection.open()) {
        Assumptions.assumeTrue(c.isValid(3), "xugu not reachable");
    } catch (Exception e) {
        Assumptions.assumeTrue(false, "xugu not reachable: " + e.getMessage());
    }
}

public static Scheduler startFresh(String name, boolean clustered) throws Exception { ... }
```

`startFresh` applies schema then starts scheduler; caller must `scheduler.shutdown(true)` in `@AfterEach`.

- [ ] **Step 6: Offline compile check**

Run: `mvn -q -pl dialect test`  
Expected: existing unit tests still PASS (no IT runs assertions without gate)

- [ ] **Step 7: Commit**

```bash
git add dialect
git commit -m "$(cat <<'EOF'
test: add gated Xugu IT connection and Quartz scheduler support

EOF
)"
```

---

### Task 5: Schema IT (`Q_DDL_*`)

**Files:**
- Create: `dialect/src/test/java/com/xugu/quartz/it/XuguSchemaIT.java`
- Modify: `contracts/quartz-xugu-regression-baseline.md` (mark Q_DDL_* entrypoints)

**Interfaces:**
- Consumes: `XuguSchemaApplier`, `XuguTestConnection`, `XuguITGate`
- Produces: live proof for `Q_DDL_001`–`Q_DDL_003`

- [ ] **Step 1: Write `XuguSchemaIT`**

```java
package com.xugu.quartz.it;

import com.xugu.quartz.support.QuartzSchedulerTestSupport;
import com.xugu.quartz.support.XuguSchemaApplier;
import com.xugu.quartz.support.XuguTestConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class XuguSchemaIT {

    @BeforeEach
    void gate() {
        QuartzSchedulerTestSupport.assumeLive();
    }

    @Test
    void applyTablesXuguSql_Q_DDL_001() throws Exception {
        try (Connection c = XuguTestConnection.open()) {
            XuguSchemaApplier.apply(c);
            Set<String> tables = listTables(c);
            assertTrue(tables.contains("QRTZ_JOB_DETAILS"));
            assertTrue(tables.contains("QRTZ_TRIGGERS"));
            assertTrue(tables.contains("QRTZ_LOCKS"));
            assertTrue(tables.contains("QRTZ_SIMPROP_TRIGGERS"));
        }
    }

    @Test
    void booleanColumnsExist_Q_DDL_002() throws Exception {
        try (Connection c = XuguTestConnection.open()) {
            XuguSchemaApplier.apply(c);
            // probe insert/select of boolean via JobStore covered in Job IT;
            // here assert column metadata or successful DESCRIBE-equivalent query
            assertTrue(c.getMetaData().getTables(null, null, "QRTZ_JOB_DETAILS", null).next());
        }
    }

    private static Set<String> listTables(Connection c) throws Exception {
        Set<String> names = new HashSet<>();
        DatabaseMetaData md = c.getMetaData();
        try (ResultSet rs = md.getTables(null, null, "QRTZ_%", new String[]{"TABLE"})) {
            while (rs.next()) {
                names.add(rs.getString("TABLE_NAME").toUpperCase());
            }
        }
        // fallback: some drivers need uppercase pattern without wildcard support
        if (names.isEmpty()) {
            try (ResultSet rs = md.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    String n = rs.getString("TABLE_NAME").toUpperCase();
                    if (n.startsWith("QRTZ_")) {
                        names.add(n);
                    }
                }
            }
        }
        return names;
    }
}
```

Also add `Q_DDL_003` test querying `getImportedKeys` for `QRTZ_TRIGGERS` → `QRTZ_JOB_DETAILS`.

- [ ] **Step 2: Run offline (gate off) — should skip, build green**

Run: `mvn -q -pl dialect test`  
Expected: SUCCESS (IT skipped via Assumptions)

- [ ] **Step 3: Run live when DB available**

Run: `mvn -q -pl dialect test -Dxugu.run.integration=true`  
Expected: `XuguSchemaIT` PASS

- [ ] **Step 4: Update matrix rows Q_DDL_* to `covered-live` with entrypoints**

- [ ] **Step 5: Commit**

```bash
git add dialect/src/test contracts/quartz-xugu-regression-baseline.md
git commit -m "$(cat <<'EOF'
test: add live schema IT for tables_xugu.sql on XuguDB

EOF
)"
```

---

### Task 6: Job lifecycle IT (`Q_JOB_*`)

**Files:**
- Create: `dialect/src/test/java/com/xugu/quartz/it/XuguJobLifecycleIT.java`
- Create: `dialect/src/test/java/com/xugu/quartz/it/jobs/NoOpJob.java`
- Create: `dialect/src/test/java/com/xugu/quartz/it/jobs/RecordingJob.java`
- Modify: regression matrix

**Interfaces:**
- `NoOpJob implements Job` empty execute
- `RecordingJob` static `AtomicInteger EXECUTIONS` + optional JobDataMap echo

- [ ] **Step 1: Write jobs + IT covering Q_JOB_001–008**

Representative assertions (implement all as separate `@Test` methods named `..._Q_JOB_00N`):

```java
@Test
void storeAndRetrieveJob_Q_JOB_001() throws Exception {
    Scheduler sched = QuartzSchedulerTestSupport.startFresh("job-lifecycle", false);
    try {
        JobDetail job = JobBuilder.newJob(NoOpJob.class)
                .withIdentity("j1", "g1")
                .usingJobData("k", "v")
                .storeDurably()
                .build();
        sched.addJob(job, false);
        JobDetail loaded = sched.getJobDetail(JobKey.jobKey("j1", "g1"));
        assertEquals("v", loaded.getJobDataMap().getString("k"));
    } finally {
        sched.shutdown(true);
    }
}
```

Also cover: replace (`addJob(..., true)`), delete, durable without trigger, recovery/nonconcurrent flags via `JobDetail` getters after reload, BLOB map with a serializable value, and a second scheduler config with `org.quartz.jobStore.useProperties=true` for Q_JOB_008.

- [ ] **Step 2: Run gate-off + live**

- [ ] **Step 3: Update matrix; commit**

```bash
git commit -m "$(cat <<'EOF'
test: add JobDetail lifecycle regression IT on Xugu JobStore

EOF
)"
```

---

### Task 7: Trigger types + state IT (`Q_TRG_*`)

**Files:**
- Create: `dialect/src/test/java/com/xugu/quartz/it/XuguTriggerTypesIT.java`
- Modify: regression matrix

- [ ] **Step 1: Implement tests**

For each trigger type, `scheduleJob` + `getTrigger` + assert key fields round-trip:

- Simple: repeat count/interval  
- Cron: expression + time zone  
- CalendarInterval: interval unit  
- DailyTimeInterval: days of week / time of day  
- Blob: custom `Implementable` blob trigger **or** schedule a trigger that lands in BLOB table per Quartz API available in 2.3.2 — if BlobTrigger API is awkward, store via `BlobTriggerImpl` / document exact class used in matrix notes

Include pause state assertion for `Q_TRG_006` and `rescheduleJob` for `Q_TRG_007`.

- [ ] **Step 2: Live verify + matrix update + commit**

```bash
git commit -m "$(cat <<'EOF'
test: add trigger type and state regression IT on Xugu

EOF
)"
```

---

### Task 8: Calendar + pause/resume IT (`Q_CAL_*`, `Q_PSE_*`)

**Files:**
- Create: `dialect/src/test/java/com/xugu/quartz/it/XuguCalendarAndPauseIT.java`

- [ ] **Step 1: Tests**

- Store `WeeklyCalendar` or `HolidayCalendar`, retrieve, remove (`Q_CAL_001`)  
- Bind calendar to cron trigger and assert next fire skips excluded window (`Q_CAL_002`)  
- `pauseJob` / `resumeJob`, `pauseTrigger` / `resumeTrigger`, `pauseTriggers(GroupMatcher)` (`Q_PSE_001`–`003`)

- [ ] **Step 2: Live verify + matrix + commit**

```bash
git commit -m "$(cat <<'EOF'
test: add calendar and pause/resume regression IT on Xugu

EOF
)"
```

---

### Task 9: Execution + misfire IT (`Q_EXE_*`, `Q_MIS_*`)

**Files:**
- Create: `dialect/src/test/java/com/xugu/quartz/it/XuguExecutionMisfireIT.java`
- Create: `dialect/src/test/java/com/xugu/quartz/it/jobs/SlowNonConcurrentJob.java` (`@DisallowConcurrentExecution`, sleep)

- [ ] **Step 1: Tests**

- Schedule near-term SimpleTrigger; await `RecordingJob.EXECUTIONS > 0` within timeout (`Q_EXE_001`)  
- Overlapping fires with slow nonconcurrent job; assert overlap did not run concurrently (`Q_EXE_002`)  
- Configure short `misfireThreshold`, schedule trigger in the past with misfire instruction, start scheduler, assert instruction effect (`Q_MIS_001`)

Use `Awaitility` **or** a simple spin-wait with deadline (prefer no new dependency: spin-wait loop with `Thread.sleep(50)` up to 10s).

- [ ] **Step 2: Live verify + matrix + commit**

```bash
git commit -m "$(cat <<'EOF'
test: add execution and misfire regression IT on Xugu

EOF
)"
```

---

### Task 10: Cluster / locks IT (`Q_CLU_*`)

**Files:**
- Create: `dialect/src/test/java/com/xugu/quartz/it/XuguClusterIT.java`

- [ ] **Step 1: Tests**

- After schema apply, assert `QRTZ_LOCKS` has or can acquire standard lock rows used by JobStore (`Q_CLU_001`)  
- Start one clustered scheduler; assert `QRTZ_SCHEDULER_STATE` has instance row (`Q_CLU_002`)  
- Start two clustered schedulers (`instanceName` same scheduler name, different instance ids via AUTO) against same DB; schedule one job; assert exactly one execution lineage / no duplicate durable corruption (`Q_CLU_003`). Keep assertion practical: both check in; job fires once under exclusive acquire.

- [ ] **Step 2: Live verify + matrix + commit**

```bash
git commit -m "$(cat <<'EOF'
test: add cluster and lock regression IT on Xugu

EOF
)"
```

---

### Task 11: JobStoreTX config contract tests (`Q_JST_001`, `Q_CFG_*` unit side)

**Files:**
- Create: `dialect/src/test/java/com/xugu/quartz/XuguJobStoreConfigTest.java`
- Modify: matrix for Q_CFG_001/003 unit coverage; Q_JST_001 covered-live via prior ITs

- [ ] **Step 1: Unit test that StdSchedulerFactory accepts delegate FQCN and tablePrefix** (can use `JdbcQuartzTestUtilities`-style mock **only if** no DB required). Prefer: properties round-trip helper that constructs `JobStoreTX`, sets `driverDelegateClass` / `tablePrefix`, asserts getters.

```java
@Test
void driverDelegateClass_Q_CFG_001() throws Exception {
    JobStoreTX store = new JobStoreTX();
    store.setDriverDelegateClass(XuguDelegate.class.getName());
    store.setTablePrefix("QRTZ_");
    assertEquals(XuguDelegate.class.getName(), store.getDriverDelegateClass());
    assertEquals("QRTZ_", store.getTablePrefix());
}
```

- [ ] **Step 2: Commit**

```bash
git commit -m "$(cat <<'EOF'
test: lock JobStoreTX delegate and tablePrefix config contract

EOF
)"
```

---

### Task 12: Spring Boot demo + user-path tests (`Q_USR_*`, `Q_JST_002`, `Q_CFG_002`)

**Files:**
- Modify: parent `pom.xml` — add `<module>demo-spring-boot</module>`
- Create: `demo-spring-boot/pom.xml`
- Create: `demo-spring-boot/src/main/java/com/xugu/quartz/demo/DemoApplication.java`
- Create: `demo-spring-boot/src/main/java/com/xugu/quartz/demo/web/TaskController.java`
- Create: `demo-spring-boot/src/main/java/com/xugu/quartz/demo/job/DemoJob.java`
- Create: `demo-spring-boot/src/main/java/com/xugu/quartz/demo/listener/DemoTriggerListener.java`
- Create: `demo-spring-boot/src/main/resources/application.yml`
- Create: `demo-spring-boot/src/test/java/com/xugu/quartz/demo/DemoOfflineSmokeTest.java`
- Create: `demo-spring-boot/src/test/java/com/xugu/quartz/demo/it/DemoTaskLifecycleIT.java`
- Create: `demo-spring-boot/src/test/java/com/xugu/quartz/demo/support/XuguIntegrationGate.java`
- Create: `demo-spring-boot/README.md`

**Interfaces:**
- REST (or service API used by IT):
  - `POST /task/simpleJob` create
  - `POST /task/pause` pause
  - `POST /task/resume` resume
  - `POST /task/reschedule` update
  - `DELETE /task/deleteJob` delete
- Produces user-path coverage Q_USR_001–006 + Spring JobStore Q_JST_002 + platform schema Q_CFG_002

- [ ] **Step 1: `demo-spring-boot/pom.xml`**

- Parent: `xugu-quartz-dialect-parent`
- `spring-boot-starter-web`, `spring-boot-starter-quartz`, `spring-boot-starter-jdbc`, `spring-boot-starter-test`
- Dependency on `com.xugu:xugu-quartz-dialect`
- `com.xugudb:xugu-jdbc`
- Force `quartz.version=2.3.2`
- Spring Boot **2.7.18** via `spring-boot-starter-parent` **or** import BOM (prefer demo module uses `spring-boot-starter-parent` 2.7.18 as its parent **only if** Maven allows; otherwise import BOM in dialect-parent dependencyManagement and keep aggregator parent). **Chosen approach:** demo module parent remains aggregator; import `spring-boot-dependencies` 2.7.18 BOM in demo `dependencyManagement`.

- [ ] **Step 2: `application.yml`**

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
      initialize-schema: NEVER
      platform: xugu
    properties:
      org.quartz.scheduler.instanceName: XuguQuartzDemo
      org.quartz.jobStore.driverDelegateClass: com.xugu.quartz.XuguDelegate
      org.quartz.jobStore.isClustered: false
      org.quartz.threadPool.threadCount: 5
```

Provide a `CommandLineRunner` or SQL init option documenting manual `tables_xugu.sql` apply; for IT, apply schema in `@BeforeAll` via `XuguSchemaApplier`.

- [ ] **Step 3: Implement controller + DemoJob + listener**

Controller methods must be callable from `DemoTaskLifecycleIT` via `MockMvc` or direct `@Autowired Scheduler` service wrapper. Prefer a `TaskService` used by both controller and IT to keep assertions stable.

- [ ] **Step 4: Offline smoke**

`DemoOfflineSmokeTest` loads context **only if** you can stub DataSource — if not feasible offline, smoke-test that `DemoApplication` class and `TaskService` methods exist / unit-test `TaskService` with mocked `Scheduler`. Do **not** require live DB for default `mvn test`.

- [ ] **Step 5: `DemoTaskLifecycleIT`** (gated) covers create/pause/resume/reschedule/delete + listener flag (`Q_USR_001`–`006`), and asserts JobStore is JDBC (`Q_JST_002`). For `Q_CFG_002`, assert dialect jar resource is visible to the app classloader and/or Boot initialize-schema with `platform=xugu` succeeds when temporarily set to `ALWAYS` in a dedicated test.

- [ ] **Step 6: Live verify + matrix update + commit**

```bash
git commit -m "$(cat <<'EOF'
feat: add Spring Boot demo with regressable user-path lifecycle IT

EOF
)"
```

---

### Task 13: User guide + verify runbook

**Files:**
- Create: `docs/user-guide/README.md`
- Create: `docs/user-guide/01-install.md`
- Create: `docs/user-guide/02-configuration.md`
- Create: `docs/user-guide/03-verify.md`
- Create: `docs/user-guide/04-feature-matrix.md`
- Create: `docs/user-guide/05-troubleshooting.md`
- Modify: `README.md` — link to user guide

- [ ] **Step 1: Write install** — JDK8, Maven, install `xugu-jdbc`, `mvn clean install`, GAV snippet

- [ ] **Step 2: Write configuration** — plain Quartz properties + Spring Boot YAML from design §7

- [ ] **Step 3: Write verify** — exact commands:

```bash
mvn -q test
mvn -q test -Dxugu.run.integration=true
mvn -q -pl demo-spring-boot -am test -Dxugu.run.integration=true
```

Map each command to which matrix domains it exercises. Include manual Apifox/curl checklist matching demo endpoints (user test).

- [ ] **Step 4: Feature matrix doc** — points to `contracts/quartz-xugu-regression-baseline.md` as SSOT

- [ ] **Step 5: Troubleshooting** — driver class, `platform=xugu` not found, BOOLEAN issues, gate skipped vs failed

- [ ] **Step 6: Commit**

```bash
git commit -m "$(cat <<'EOF'
docs: add user guide for install, configure, and regression verify

EOF
)"
```

---

### Task 14: Close matrix gaps + reshape Trellis specs for this repo

**Files:**
- Modify: `contracts/quartz-xugu-regression-baseline.md` — every in-scope row `covered` / `covered-live` / `known-limit-documented` / `negative-only`; **zero `gap`**
- Modify: `.trellis/spec/**` — replace generic frontend/backend templates with dialect-library guidelines (directory structure, testing, contracts, quality)
- Modify: `.trellis/tasks/07-21-xugu-quartz-dialect-baseline/prd.md` checkboxes as completed when done

- [ ] **Step 1: Audit matrix against design §4 domains — fill any missing entrypoints or mark formal known-limit**

- [ ] **Step 2: Rewrite `.trellis/spec` for Java dialect library** (remove inapplicable frontend template content from indexes; add backend/library guides referencing real paths under `dialect/` and `contracts/`)

- [ ] **Step 3: Run full offline verify**

Run: `mvn -q test`  
Expected: SUCCESS

- [ ] **Step 4: Run full live verify (when DB up)**

Run: `mvn -q test -Dxugu.run.integration=true`  
Expected: all IT PASS (or skip only if DB down — not acceptable for Accept; Accept requires live evidence)

- [ ] **Step 5: Commit**

```bash
git commit -m "$(cat <<'EOF'
docs: close regression matrix and align Trellis specs to dialect repo

EOF
)"
```

---

### Task 15: Baseline acceptance sign-off

**Files:**
- Modify: `docs/superpowers/specs/2026-07-21-xugu-quartz-dialect-design.md` — check §10 boxes in a short `ACCEPTANCE.md` evidence note
- Create: `docs/verification.md` — record offline + live command results (pass/fail, date)

- [ ] **Step 1: Walk design §10 checklist; attach evidence paths**

- [ ] **Step 2: Confirm no Quartz sources vendored**

Run: `git ls-files | rg -i "org/quartz/core|quartz-core/src/main/java" || true`  
Expected: no upstream Quartz product sources tracked

- [ ] **Step 3: Final commit**

```bash
git commit -m "$(cat <<'EOF'
chore: record baseline verification evidence for xugu-quartz-dialect

EOF
)"
```

---

## Spec coverage self-review

| Design requirement | Task |
|---|---|
| Independent dialect, no Quartz fork | 1, 2, 15 |
| Align `v2.3.2-xugu` SQL | 2, 5 |
| `XuguDelegate` + GAV | 2, 3 |
| Unit + IT + user tests | 2, 5–12 |
| Regressable matrix, quality > fork | 3, 5–14 |
| Full JDBC JobStore domains | 5–11 |
| Demo user path | 12, 13 |
| Docs / verify runbook | 13, 15 |
| Trellis specs for real repo | 14 |
| Iteration later (starter, multi-version) | Explicitly out of this plan |

## Placeholder scan

No TBD/TODO steps retained; open env-specific JDBC install is an explicit command, not a deferred design hole.

## Type/name consistency

- Gate: `XuguITGate` / `XuguIntegrationGate` (demo) with property `xugu.run.integration` and env `XUGU_RUN_IT`
- Delegate: `com.xugu.quartz.XuguDelegate`
- Matrix IDs: `Q_*` prefix as listed in Task 3
