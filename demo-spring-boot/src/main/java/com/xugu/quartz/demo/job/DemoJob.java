package com.xugu.quartz.demo.job;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demo job used by the Spring Boot user-path sample.
 */
public class DemoJob implements Job {

    private static final Logger log = LoggerFactory.getLogger(DemoJob.class);

    public static final AtomicInteger EXECUTIONS = new AtomicInteger();

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        int n = EXECUTIONS.incrementAndGet();
        log.info("DemoJob fired name={} count={}",
                context.getJobDetail().getKey(), n);
    }
}
