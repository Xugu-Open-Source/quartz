package com.xugu.quartz;

import org.junit.jupiter.api.Test;
import org.quartz.impl.jdbcjobstore.StdJDBCDelegate;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
