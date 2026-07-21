package com.xugu.quartz.it.jobs;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.PersistJobDataAfterExecution;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Counts executions and optionally echoes JobDataMap values for IT assertions.
 */
@DisallowConcurrentExecution
@PersistJobDataAfterExecution
public class RecordingJob implements Job {

    public static final AtomicInteger EXECUTIONS = new AtomicInteger();

    public static final String ECHO_KEY = "echo";
    public static final String ECHOED_KEY = "echoed";

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        EXECUTIONS.incrementAndGet();
        Object echo = context.getMergedJobDataMap().get(ECHO_KEY);
        if (echo != null) {
            context.getJobDetail().getJobDataMap().put(ECHOED_KEY, echo);
        }
    }
}
