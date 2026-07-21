package com.xugu.quartz.it;

import com.xugu.quartz.it.jobs.NoOpJob;
import com.xugu.quartz.it.triggers.CustomBlobTrigger;
import com.xugu.quartz.support.QuartzSchedulerTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quartz.CalendarIntervalScheduleBuilder;
import org.quartz.CalendarIntervalTrigger;
import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.DailyTimeIntervalScheduleBuilder;
import org.quartz.DailyTimeIntervalTrigger;
import org.quartz.DateBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.SimpleTrigger;
import org.quartz.TimeOfDay;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;

import java.util.Date;
import java.util.Set;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XuguTriggerTypesIT {

    @BeforeEach
    void gate() {
        QuartzSchedulerTestSupport.assumeLive();
    }

    @Test
    void simpleTriggerRoundTrip_Q_TRG_001() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("trg-types-001", false);
        try {
            JobKey jobKey = JobKey.jobKey("j1", "g1");
            TriggerKey triggerKey = TriggerKey.triggerKey("t1", "g1");
            JobDetail job = JobBuilder.newJob(NoOpJob.class).withIdentity(jobKey).build();
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .forJob(jobKey)
                    .startAt(futureHour())
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                            .withIntervalInMinutes(15)
                            .withRepeatCount(3))
                    .build();
            sched.scheduleJob(job, trigger);

            Trigger loaded = sched.getTrigger(triggerKey);
            assertNotNull(loaded);
            assertTrue(loaded instanceof SimpleTrigger);
            SimpleTrigger simple = (SimpleTrigger) loaded;
            assertEquals(3, simple.getRepeatCount());
            assertEquals(15L * 60L * 1000L, simple.getRepeatInterval());
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void cronTriggerRoundTrip_Q_TRG_002() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("trg-types-002", false);
        try {
            JobKey jobKey = JobKey.jobKey("j2", "g1");
            TriggerKey triggerKey = TriggerKey.triggerKey("t2", "g1");
            String cron = "0 0 12 * * ?";
            TimeZone tz = TimeZone.getTimeZone("Asia/Shanghai");
            JobDetail job = JobBuilder.newJob(NoOpJob.class).withIdentity(jobKey).build();
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .forJob(jobKey)
                    .withSchedule(CronScheduleBuilder.cronSchedule(cron).inTimeZone(tz))
                    .build();
            sched.scheduleJob(job, trigger);

            Trigger loaded = sched.getTrigger(triggerKey);
            assertNotNull(loaded);
            assertTrue(loaded instanceof CronTrigger);
            CronTrigger cronTrigger = (CronTrigger) loaded;
            assertEquals(cron, cronTrigger.getCronExpression());
            assertEquals(tz, cronTrigger.getTimeZone());
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void calendarIntervalTriggerRoundTrip_Q_TRG_003() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("trg-types-003", false);
        try {
            JobKey jobKey = JobKey.jobKey("j3", "g1");
            TriggerKey triggerKey = TriggerKey.triggerKey("t3", "g1");
            JobDetail job = JobBuilder.newJob(NoOpJob.class).withIdentity(jobKey).build();
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .forJob(jobKey)
                    .startAt(futureHour())
                    .withSchedule(CalendarIntervalScheduleBuilder.calendarIntervalSchedule()
                            .withIntervalInDays(2))
                    .build();
            sched.scheduleJob(job, trigger);

            Trigger loaded = sched.getTrigger(triggerKey);
            assertNotNull(loaded);
            assertTrue(loaded instanceof CalendarIntervalTrigger);
            CalendarIntervalTrigger cal = (CalendarIntervalTrigger) loaded;
            assertEquals(2, cal.getRepeatInterval());
            assertEquals(DateBuilder.IntervalUnit.DAY, cal.getRepeatIntervalUnit());
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void dailyTimeIntervalTriggerRoundTrip_Q_TRG_004() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("trg-types-004", false);
        try {
            JobKey jobKey = JobKey.jobKey("j4", "g1");
            TriggerKey triggerKey = TriggerKey.triggerKey("t4", "g1");
            TimeOfDay startTod = TimeOfDay.hourAndMinuteOfDay(9, 0);
            TimeOfDay endTod = TimeOfDay.hourAndMinuteOfDay(17, 0);
            JobDetail job = JobBuilder.newJob(NoOpJob.class).withIdentity(jobKey).build();
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .forJob(jobKey)
                    .startAt(futureHour())
                    .withSchedule(DailyTimeIntervalScheduleBuilder.dailyTimeIntervalSchedule()
                            .onMondayThroughFriday()
                            .startingDailyAt(startTod)
                            .endingDailyAt(endTod)
                            .withIntervalInHours(1))
                    .build();
            sched.scheduleJob(job, trigger);

            Trigger loaded = sched.getTrigger(triggerKey);
            assertNotNull(loaded);
            assertTrue(loaded instanceof DailyTimeIntervalTrigger);
            DailyTimeIntervalTrigger daily = (DailyTimeIntervalTrigger) loaded;
            Set<Integer> days = daily.getDaysOfWeek();
            assertNotNull(days);
            assertEquals(DailyTimeIntervalScheduleBuilder.MONDAY_THROUGH_FRIDAY, days);
            assertEquals(startTod, daily.getStartTimeOfDay());
            assertEquals(endTod, daily.getEndTimeOfDay());
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void blobTriggerRoundTrip_Q_TRG_005() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("trg-types-005", false);
        try {
            JobKey jobKey = JobKey.jobKey("j5", "g1");
            TriggerKey triggerKey = TriggerKey.triggerKey("t5", "g1");
            JobDetail job = JobBuilder.newJob(NoOpJob.class).withIdentity(jobKey).build();

            // Quartz 2.3.2 has no BlobTriggerImpl; custom AbstractTrigger → QRTZ_BLOB_TRIGGERS
            CustomBlobTrigger blob = new CustomBlobTrigger(triggerKey.getName(), triggerKey.getGroup());
            blob.setJobKey(jobKey);
            blob.setStartTime(futureHour());
            blob.setMarker("blob-marker-005");

            sched.scheduleJob(job, blob);

            Trigger loaded = sched.getTrigger(triggerKey);
            assertNotNull(loaded);
            assertTrue(loaded instanceof CustomBlobTrigger);
            assertEquals("blob-marker-005", ((CustomBlobTrigger) loaded).getMarker());
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void triggerPauseState_Q_TRG_006() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("trg-types-006", false);
        try {
            JobKey jobKey = JobKey.jobKey("j6", "g1");
            TriggerKey triggerKey = TriggerKey.triggerKey("t6", "g1");
            JobDetail job = JobBuilder.newJob(NoOpJob.class).withIdentity(jobKey).build();
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .forJob(jobKey)
                    .startAt(futureHour())
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                            .withIntervalInHours(1)
                            .repeatForever())
                    .build();
            sched.scheduleJob(job, trigger);

            // API maps DB WAITING → TriggerState.NORMAL
            assertEquals(Trigger.TriggerState.NORMAL, sched.getTriggerState(triggerKey));

            sched.pauseTrigger(triggerKey);
            assertEquals(Trigger.TriggerState.PAUSED, sched.getTriggerState(triggerKey));

            sched.resumeTrigger(triggerKey);
            assertEquals(Trigger.TriggerState.NORMAL, sched.getTriggerState(triggerKey));
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void rescheduleJob_Q_TRG_007() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("trg-types-007", false);
        try {
            JobKey jobKey = JobKey.jobKey("j7", "g1");
            TriggerKey triggerKey = TriggerKey.triggerKey("t7", "g1");
            JobDetail job = JobBuilder.newJob(NoOpJob.class).withIdentity(jobKey).build();
            Trigger original = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .forJob(jobKey)
                    .startAt(futureHour())
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                            .withIntervalInMinutes(10)
                            .withRepeatCount(1))
                    .build();
            sched.scheduleJob(job, original);

            Trigger replacement = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .forJob(jobKey)
                    .startAt(futureHour())
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                            .withIntervalInMinutes(30)
                            .withRepeatCount(5))
                    .build();
            Date next = sched.rescheduleJob(triggerKey, replacement);
            assertNotNull(next);

            Trigger loaded = sched.getTrigger(triggerKey);
            assertNotNull(loaded);
            assertTrue(loaded instanceof SimpleTrigger);
            SimpleTrigger simple = (SimpleTrigger) loaded;
            assertEquals(5, simple.getRepeatCount());
            assertEquals(30L * 60L * 1000L, simple.getRepeatInterval());
        } finally {
            sched.shutdown(true);
        }
    }

    private static Date futureHour() {
        return new Date(System.currentTimeMillis() + 60L * 60L * 1000L);
    }
}
