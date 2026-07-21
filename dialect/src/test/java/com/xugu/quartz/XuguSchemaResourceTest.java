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
