package com.xugu.quartz.demo.listener;

import org.quartz.JobExecutionContext;
import org.quartz.Trigger;
import org.quartz.TriggerListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Global trigger listener for demo observability ({@code Q_USR_006}).
 */
@Component
public class DemoTriggerListener implements TriggerListener {

    private final AtomicBoolean fired = new AtomicBoolean(false);
    private final AtomicInteger fireCount = new AtomicInteger();

    @Override
    public String getName() {
        return "DemoTriggerListener";
    }

    @Override
    public void triggerFired(Trigger trigger, JobExecutionContext context) {
        fired.set(true);
        fireCount.incrementAndGet();
    }

    @Override
    public boolean vetoJobExecution(Trigger trigger, JobExecutionContext context) {
        return false;
    }

    @Override
    public void triggerMisfired(Trigger trigger) {
        // no-op
    }

    @Override
    public void triggerComplete(Trigger trigger, JobExecutionContext context,
                                Trigger.CompletedExecutionInstruction triggerInstructionCode) {
        // no-op
    }

    public boolean wasFired() {
        return fired.get();
    }

    public int getFireCount() {
        return fireCount.get();
    }

    public void reset() {
        fired.set(false);
        fireCount.set(0);
    }
}
