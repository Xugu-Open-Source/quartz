package com.xugu.quartz.it.jobs;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

/**
 * Empty job used by JobStore lifecycle integration tests.
 */
public class NoOpJob implements Job {

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        // no-op
    }
}
