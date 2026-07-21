package com.xugu.quartz.demo.service;

import com.xugu.quartz.demo.job.DemoJob;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.SimpleTrigger;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.stereotype.Service;

/**
 * Scheduler wrapper shared by REST controller and integration tests.
 */
@Service
public class TaskService {

    private final Scheduler scheduler;

    public TaskService(Scheduler scheduler) {
        this.scheduler = scheduler;
    }

    public void createSimpleJob(String jobName, String jobGroup,
                                String triggerName, String triggerGroup,
                                int intervalSeconds) throws SchedulerException {
        JobDetail job = JobBuilder.newJob(DemoJob.class)
                .withIdentity(jobName, jobGroup)
                .storeDurably(false)
                .build();
        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(triggerName, triggerGroup)
                .forJob(job)
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(intervalSeconds)
                        .repeatForever())
                .startNow()
                .build();
        scheduler.scheduleJob(job, trigger);
    }

    public void pauseJob(String jobName, String jobGroup) throws SchedulerException {
        scheduler.pauseJob(JobKey.jobKey(jobName, jobGroup));
    }

    public void resumeJob(String jobName, String jobGroup) throws SchedulerException {
        scheduler.resumeJob(JobKey.jobKey(jobName, jobGroup));
    }

    public void reschedule(String triggerName, String triggerGroup,
                           int intervalSeconds) throws SchedulerException {
        TriggerKey key = TriggerKey.triggerKey(triggerName, triggerGroup);
        Trigger existing = scheduler.getTrigger(key);
        if (existing == null) {
            throw new SchedulerException("Trigger not found: " + key);
        }
        Trigger replacement = TriggerBuilder.newTrigger()
                .withIdentity(key)
                .forJob(existing.getJobKey())
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(intervalSeconds)
                        .repeatForever())
                .startNow()
                .build();
        scheduler.rescheduleJob(key, replacement);
    }

    public void deleteJob(String jobName, String jobGroup) throws SchedulerException {
        scheduler.deleteJob(JobKey.jobKey(jobName, jobGroup));
    }

    public Trigger.TriggerState getTriggerState(String triggerName, String triggerGroup)
            throws SchedulerException {
        return scheduler.getTriggerState(TriggerKey.triggerKey(triggerName, triggerGroup));
    }

    public SimpleTrigger getSimpleTrigger(String triggerName, String triggerGroup)
            throws SchedulerException {
        Trigger trigger = scheduler.getTrigger(TriggerKey.triggerKey(triggerName, triggerGroup));
        if (trigger instanceof SimpleTrigger) {
            return (SimpleTrigger) trigger;
        }
        return null;
    }

    public boolean jobExists(String jobName, String jobGroup) throws SchedulerException {
        return scheduler.checkExists(JobKey.jobKey(jobName, jobGroup));
    }

    public Scheduler getScheduler() {
        return scheduler;
    }
}
