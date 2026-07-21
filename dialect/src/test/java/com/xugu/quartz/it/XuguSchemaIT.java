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
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class XuguSchemaIT {

    @BeforeEach
    void gate() {
        QuartzSchedulerTestSupport.assumeLive();
    }

    private static final String[] EXPECTED_QRTZ_TABLES = {
            "QRTZ_JOB_DETAILS", "QRTZ_TRIGGERS", "QRTZ_SIMPLE_TRIGGERS",
            "QRTZ_CRON_TRIGGERS", "QRTZ_SIMPROP_TRIGGERS", "QRTZ_BLOB_TRIGGERS",
            "QRTZ_CALENDARS", "QRTZ_PAUSED_TRIGGER_GRPS", "QRTZ_FIRED_TRIGGERS",
            "QRTZ_SCHEDULER_STATE", "QRTZ_LOCKS"
    };

    @Test
    void applyTablesXuguSql_Q_DDL_001() throws Exception {
        try (Connection c = XuguTestConnection.open()) {
            XuguSchemaApplier.apply(c);
            Set<String> tables = listTables(c);
            for (String expected : EXPECTED_QRTZ_TABLES) {
                assertTrue(tables.contains(expected), "missing table " + expected);
            }
        }
    }

    @Test
    void booleanColumnsExist_Q_DDL_002() throws Exception {
        try (Connection c = XuguTestConnection.open()) {
            XuguSchemaApplier.apply(c);
            DatabaseMetaData md = c.getMetaData();

            boolean foundBoolean = hasColumnType(md, "QRTZ_JOB_DETAILS", "BOOL", "BIT");
            boolean foundBigint = hasColumnType(md, "QRTZ_TRIGGERS", "BIGINT");

            assertTrue(foundBoolean,
                    "expected BOOLEAN (or BIT) columns on QRTZ_JOB_DETAILS");
            assertTrue(foundBigint,
                    "expected BIGINT columns on QRTZ_TRIGGERS");
        }
    }

    @Test
    void foreignKeysIntact_Q_DDL_003() throws Exception {
        try (Connection c = XuguTestConnection.open()) {
            XuguSchemaApplier.apply(c);
            boolean found = hasImportedKey(c, "QRTZ_TRIGGERS", "QRTZ_JOB_DETAILS");
            if (!found) {
                found = hasImportedKey(c, "qrtz_triggers", "QRTZ_JOB_DETAILS");
            }
            assertTrue(found,
                    "QRTZ_TRIGGERS should FK to QRTZ_JOB_DETAILS");
        }
    }

    private static boolean hasColumnType(DatabaseMetaData md, String table, String... typeTokens)
            throws Exception {
        try (ResultSet rs = md.getColumns(null, null, table, null)) {
            while (rs.next()) {
                String type = rs.getString("TYPE_NAME");
                if (type == null) {
                    continue;
                }
                String upper = type.toUpperCase(Locale.ROOT);
                for (String token : typeTokens) {
                    if (upper.contains(token.toUpperCase(Locale.ROOT))) {
                        return true;
                    }
                }
            }
        }
        // fallback: some drivers need a broader scan
        try (ResultSet rs = md.getColumns(null, null, "%", null)) {
            while (rs.next()) {
                String name = rs.getString("TABLE_NAME");
                if (name == null || !name.equalsIgnoreCase(table)) {
                    continue;
                }
                String type = rs.getString("TYPE_NAME");
                if (type == null) {
                    continue;
                }
                String upper = type.toUpperCase(Locale.ROOT);
                for (String token : typeTokens) {
                    if (upper.contains(token.toUpperCase(Locale.ROOT))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean hasImportedKey(Connection c, String fkTable, String pkTable)
            throws Exception {
        DatabaseMetaData md = c.getMetaData();
        try (ResultSet rs = md.getImportedKeys(null, null, fkTable)) {
            while (rs.next()) {
                String pk = rs.getString("PKTABLE_NAME");
                if (pk != null && pk.equalsIgnoreCase(pkTable)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Set<String> listTables(Connection c) throws Exception {
        Set<String> names = new HashSet<String>();
        DatabaseMetaData md = c.getMetaData();
        try (ResultSet rs = md.getTables(null, null, "QRTZ_%", new String[]{"TABLE"})) {
            while (rs.next()) {
                names.add(rs.getString("TABLE_NAME").toUpperCase(Locale.ROOT));
            }
        }
        // fallback: some drivers need uppercase pattern without wildcard support
        if (names.isEmpty()) {
            try (ResultSet rs = md.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    String n = rs.getString("TABLE_NAME").toUpperCase(Locale.ROOT);
                    if (n.startsWith("QRTZ_")) {
                        names.add(n);
                    }
                }
            }
        }
        return names;
    }
}
