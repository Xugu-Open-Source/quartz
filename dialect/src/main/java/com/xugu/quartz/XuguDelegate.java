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
