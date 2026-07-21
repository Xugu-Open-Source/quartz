package com.xugu.quartz.it;

import com.xugu.quartz.it.jobs.NoOpJob;
import com.xugu.quartz.support.QuartzSchedulerTestSupport;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.quartz.impl.calendar.HolidayCalendar;
import org.quartz.impl.matchers.GroupMatcher;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XuguCalendarAndPauseIT {

    @BeforeEach
    void gate() {
        QuartzSchedulerTestSupport.assumeLive();
    }

    @Test
    void calendarStoreRetrieveRemove_Q_CAL_001() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("cal-pause-001", false);
        try {
            String calName = "holidays-001";
            HolidayCalendar holiday = new HolidayCalendar();
            Date excluded = noonOnDay(offsetDays(1));
            holiday.addExcludedDate(excluded);

            sched.addCalendar(calName, holiday, false, false);

            org.quartz.Calendar loaded = sched.getCalendar(calName);
            assertNotNull(loaded);
            assertTrue(loaded instanceof HolidayCalendar);
            assertFalse(loaded.isTimeIncluded(excluded.getTime()));

            assertTrue(sched.deleteCalendar(calName));
            assertNull(sched.getCalendar(calName));
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void calendarBoundToCronSkipsExcluded_Q_CAL_002() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("cal-pause-002", false);
        try {
            String calName = "holidays-002";
            Date excludedDay = noonOnDay(offsetDays(2));
            HolidayCalendar holiday = new HolidayCalendar();
            holiday.addExcludedDate(excludedDay);
            sched.addCalendar(calName, holiday, false, false);

            JobKey jobKey = JobKey.jobKey("j-cal-002", "g1");
            TriggerKey triggerKey = TriggerKey.triggerKey("t-cal-002", "g1");
            JobDetail job = JobBuilder.newJob(NoOpJob.class).withIdentity(jobKey).storeDurably().build();
            sched.addJob(job, false);

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .forJob(jobKey)
                    .modifiedByCalendar(calName)
                    .withSchedule(CronScheduleBuilder.cronSchedule("0 0 12 * * ?")
                            .inTimeZone(TimeZone.getDefault()))
                    .startAt(noonOnDay(offsetDays(1)))
                    .build();
            sched.scheduleJob(trigger);

            Trigger loaded = sched.getTrigger(triggerKey);
            assertNotNull(loaded);
            assertEquals(calName, loaded.getCalendarName());

            // Exclusion window itself must be rejected by the calendar.
            assertFalse(holiday.isTimeIncluded(excludedDay.getTime()),
                    "excluded noon must not be included by HolidayCalendar");

            // Quartz 2.3.2 CronTrigger.getFireTimeAfter ignores Calendar; walk candidates
            // and keep only times the HolidayCalendar includes.
            Date probe = new Date(excludedDay.getTime() - 60L * 1000L);
            Date next = nextIncludedFireTime(loaded, holiday, probe, 14);
            assertNotNull(next, "expected an included fire after probe " + probe);
            assertTrue(next.after(excludedDay),
                    "next included fire " + next + " should skip excluded noon " + excludedDay);
            assertTrue(holiday.isTimeIncluded(next.getTime()));
        } finally {
            sched.shutdown(true);
        }
    }

    /**
     * Calendar-aware next fire: {@link Trigger#getFireTimeAfter} alone is calendar-blind
     * in Quartz 2.3.2; filter candidates with {@link org.quartz.Calendar#isTimeIncluded}.
     */
    private static Date nextIncludedFireTime(
            Trigger trigger, org.quartz.Calendar calendar, Date after, int maxSteps) {
        Date candidate = trigger.getFireTimeAfter(after);
        for (int i = 0; i < maxSteps && candidate != null; i++) {
            if (calendar.isTimeIncluded(candidate.getTime())) {
                return candidate;
            }
            candidate = trigger.getFireTimeAfter(candidate);
        }
        return null;
    }

    @Test
    void pauseResumeJob_Q_PSE_001() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("cal-pause-pse-001", false);
        try {
            JobKey jobKey = JobKey.jobKey("j-pse-001", "g1");
            TriggerKey triggerKey = TriggerKey.triggerKey("t-pse-001", "g1");
            scheduleSimple(sched, jobKey, triggerKey);

            assertEquals(Trigger.TriggerState.NORMAL, sched.getTriggerState(triggerKey));

            sched.pauseJob(jobKey);
            assertEquals(Trigger.TriggerState.PAUSED, sched.getTriggerState(triggerKey));

            sched.resumeJob(jobKey);
            assertEquals(Trigger.TriggerState.NORMAL, sched.getTriggerState(triggerKey));
        } finally {
            sched.shutdown(true);
        }
    }

    @Test
    void pauseResumeTrigger_Q_PSE_002() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("cal-pause-pse-002", false);
        try {
            JobKey jobKey = JobKey.jobKey("j-pse-002", "g1");
            TriggerKey triggerKey = TriggerKey.triggerKey("t-pse-002", "g1");
            scheduleSimple(sched, jobKey, triggerKey);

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
    void pauseResumeTriggerGroup_Q_PSE_003() throws Exception {
        Scheduler sched = QuartzSchedulerTestSupport.startFresh("cal-pause-pse-003", false);
        try {
            JobKey jobA = JobKey.jobKey("j-pse-003a", "g-pause");
            JobKey jobB = JobKey.jobKey("j-pse-003b", "g-pause");
            TriggerKey triggerA = TriggerKey.triggerKey("t-pse-003a", "g-pause");
            TriggerKey triggerB = TriggerKey.triggerKey("t-pse-003b", "g-pause");
            TriggerKey other = TriggerKey.triggerKey("t-pse-003-other", "g-other");
            scheduleSimple(sched, jobA, triggerA);
            scheduleSimple(sched, jobB, triggerB);
            scheduleSimple(sched, JobKey.jobKey("j-pse-003-other", "g-other"), other);

            sched.pauseTriggers(GroupMatcher.triggerGroupEquals("g-pause"));
            assertEquals(Trigger.TriggerState.PAUSED, sched.getTriggerState(triggerA));
            assertEquals(Trigger.TriggerState.PAUSED, sched.getTriggerState(triggerB));
            assertEquals(Trigger.TriggerState.NORMAL, sched.getTriggerState(other));

            sched.resumeTriggers(GroupMatcher.triggerGroupEquals("g-pause"));
            assertEquals(Trigger.TriggerState.NORMAL, sched.getTriggerState(triggerA));
            assertEquals(Trigger.TriggerState.NORMAL, sched.getTriggerState(triggerB));
            assertEquals(Trigger.TriggerState.NORMAL, sched.getTriggerState(other));
        } finally {
            sched.shutdown(true);
        }
    }

    private static void scheduleSimple(Scheduler sched, JobKey jobKey, TriggerKey triggerKey)
            throws Exception {
        JobDetail job = JobBuilder.newJob(NoOpJob.class).withIdentity(jobKey).build();
        Trigger trigger = TriggerBuilder.newTrigger()
                .withIdentity(triggerKey)
                .forJob(jobKey)
                .startAt(new Date(System.currentTimeMillis() + 60L * 60L * 1000L))
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInHours(1)
                        .repeatForever())
                .build();
        sched.scheduleJob(job, trigger);
    }

    private static Calendar offsetDays(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, days);
        return c;
    }

    private static Date noonOnDay(Calendar day) {
        Calendar c = (Calendar) day.clone();
        c.set(Calendar.HOUR_OF_DAY, 12);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }
}
