package com.xugu.quartz.it.jobs;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Slow job that records concurrency for {@code @DisallowConcurrentExecution} IT assertions.
 */
@DisallowConcurrentExecution
public class SlowNonConcurrentJob implements Job {

    public static final AtomicInteger EXECUTIONS = new AtomicInteger();
    public static final AtomicInteger ACTIVE = new AtomicInteger();
    public static final AtomicInteger MAX_ACTIVE = new AtomicInteger();

    /** Sleep duration while holding the execution slot (ms). */
    public static volatile long sleepMs = 800L;

    public static void reset() {
        EXECUTIONS.set(0);
        ACTIVE.set(0);
        MAX_ACTIVE.set(0);
        sleepMs = 800L;
    }

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        int active = ACTIVE.incrementAndGet();
        updateMax(active);
        try {
            Thread.sleep(sleepMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new JobExecutionException(e);
        } finally {
            ACTIVE.decrementAndGet();
            EXECUTIONS.incrementAndGet();
        }
    }

    private static void updateMax(int active) {
        for (;;) {
            int max = MAX_ACTIVE.get();
            if (active <= max || MAX_ACTIVE.compareAndSet(max, active)) {
                return;
            }
        }
    }
}
