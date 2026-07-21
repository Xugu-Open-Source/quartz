package com.xugu.quartz;

import org.junit.jupiter.api.Test;
import org.quartz.impl.jdbcjobstore.JobStoreTX;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Offline JobStoreTX config contract: delegate FQCN and tablePrefix setters/getters.
 */
class XuguJobStoreConfigTest {

    @Test
    void driverDelegateClass_Q_CFG_001() throws Exception {
        JobStoreTX store = new JobStoreTX();
        store.setDriverDelegateClass(XuguDelegate.class.getName());
        store.setTablePrefix("QRTZ_");
        assertEquals(XuguDelegate.class.getName(), store.getDriverDelegateClass());
        assertEquals("QRTZ_", store.getTablePrefix());
    }

    @Test
    void tablePrefixHonored_Q_CFG_003() {
        JobStoreTX store = new JobStoreTX();
        store.setTablePrefix("CUSTOM_");
        assertEquals("CUSTOM_", store.getTablePrefix());
    }
}
