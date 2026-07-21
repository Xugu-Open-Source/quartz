package com.xugu.quartz.it.triggers;

import org.quartz.Calendar;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.ScheduleBuilder;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.impl.triggers.AbstractTrigger;

import java.util.Date;

/**
 * Minimal custom {@link AbstractTrigger} that is not handled by Simple/Cron/
 * CalendarInterval/DailyTimeInterval persistence delegates, so JDBC JobStore
 * persists it via {@code QRTZ_BLOB_TRIGGERS}.
 *
 * <p>Quartz 2.3.2 has no {@code BlobTriggerImpl}; this class exercises the
 * real BLOB trigger path instead.
 */
public class CustomBlobTrigger extends AbstractTrigger<Trigger> {

    private static final long serialVersionUID = 1L;

    private Date startTime;
    private Date endTime;
    private Date nextFireTime;
    private Date previousFireTime;
    private String marker;

    public CustomBlobTrigger() {
        super();
    }

    public CustomBlobTrigger(String name, String group) {
        super(name, group);
    }

    public String getMarker() {
        return marker;
    }

    public void setMarker(String marker) {
        this.marker = marker;
    }

    @Override
    public void triggered(Calendar calendar) {
        previousFireTime = nextFireTime;
        nextFireTime = null;
    }

    @Override
    public Date computeFirstFireTime(Calendar calendar) {
        nextFireTime = startTime;
        return nextFireTime;
    }

    @Override
    public boolean mayFireAgain() {
        return nextFireTime != null;
    }

    @Override
    public Date getStartTime() {
        return startTime;
    }

    @Override
    public void setStartTime(Date startTime) {
        if (startTime == null) {
            throw new IllegalArgumentException("Start time cannot be null");
        }
        this.startTime = startTime;
    }

    @Override
    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    @Override
    public Date getEndTime() {
        return endTime;
    }

    @Override
    public Date getNextFireTime() {
        return nextFireTime;
    }

    @Override
    public Date getPreviousFireTime() {
        return previousFireTime;
    }

    @Override
    public void setNextFireTime(Date nextFireTime) {
        this.nextFireTime = nextFireTime;
    }

    @Override
    public void setPreviousFireTime(Date previousFireTime) {
        this.previousFireTime = previousFireTime;
    }

    @Override
    public Date getFireTimeAfter(Date afterTime) {
        if (mayFireAgain() && (afterTime == null || startTime.after(afterTime))) {
            return startTime;
        }
        return null;
    }

    @Override
    public Date getFinalFireTime() {
        return startTime;
    }

    @Override
    protected boolean validateMisfireInstruction(int misfireInstruction) {
        return misfireInstruction == Trigger.MISFIRE_INSTRUCTION_SMART_POLICY
                || misfireInstruction == Trigger.MISFIRE_INSTRUCTION_IGNORE_MISFIRE_POLICY;
    }

    @Override
    public void updateAfterMisfire(Calendar cal) {
        // one-shot blob trigger: no misfire reschedule
    }

    @Override
    public void updateWithNewCalendar(Calendar cal, long misfireThreshold) {
        // no-op for one-shot
    }

    @Override
    public void validate() throws SchedulerException {
        super.validate();
        if (startTime == null) {
            throw new SchedulerException("Start time cannot be null");
        }
    }

    @Override
    public CompletedExecutionInstruction executionComplete(
            JobExecutionContext context, JobExecutionException result) {
        return CompletedExecutionInstruction.NOOP;
    }

    @Override
    public ScheduleBuilder<Trigger> getScheduleBuilder() {
        throw new UnsupportedOperationException(
                "CustomBlobTrigger has no ScheduleBuilder; construct directly");
    }
}
