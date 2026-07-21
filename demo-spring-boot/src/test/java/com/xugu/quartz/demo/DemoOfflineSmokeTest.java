package com.xugu.quartz.demo;

import com.xugu.quartz.demo.service.TaskService;
import org.junit.jupiter.api.Test;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.Trigger;
import org.quartz.TriggerKey;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Offline smoke — no live DB required for default {@code mvn test}.
 */
class DemoOfflineSmokeTest {

    private static final String SCHEMA_RESOURCE =
            "org/quartz/impl/jdbcjobstore/tables_xugu.sql";

    @Test
    void demoApplicationClassPresent() {
        assertNotNull(DemoApplication.class.getName());
    }

    @Test
    void platformXuguSchemaResourceVisible_Q_CFG_002() throws Exception {
        InputStream in = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(SCHEMA_RESOURCE);
        if (in == null) {
            in = DemoOfflineSmokeTest.class.getClassLoader().getResourceAsStream(SCHEMA_RESOURCE);
        }
        assertNotNull(in, "dialect jar must expose " + SCHEMA_RESOURCE + " for platform=xugu");
        in.close();
    }

    @Test
    void taskServiceCreatePauseResumeRescheduleDelete_withMockedScheduler() throws Exception {
        Scheduler scheduler = mock(Scheduler.class);
        when(scheduler.getTrigger(any(TriggerKey.class))).thenAnswer(invocation -> {
            TriggerKey key = invocation.getArgument(0);
            Trigger trigger = mock(Trigger.class);
            when(trigger.getKey()).thenReturn(key);
            when(trigger.getJobKey()).thenReturn(JobKey.jobKey("demoJob", "DEFAULT"));
            return trigger;
        });

        TaskService service = new TaskService(scheduler);
        service.createSimpleJob("demoJob", "DEFAULT", "demoTrigger", "DEFAULT", 5);
        verify(scheduler).scheduleJob(any(JobDetail.class), any(Trigger.class));

        service.pauseJob("demoJob", "DEFAULT");
        verify(scheduler).pauseJob(JobKey.jobKey("demoJob", "DEFAULT"));

        service.resumeJob("demoJob", "DEFAULT");
        verify(scheduler).resumeJob(JobKey.jobKey("demoJob", "DEFAULT"));

        service.reschedule("demoTrigger", "DEFAULT", 15);
        verify(scheduler).rescheduleJob(any(TriggerKey.class), any(Trigger.class));

        service.deleteJob("demoJob", "DEFAULT");
        verify(scheduler).deleteJob(JobKey.jobKey("demoJob", "DEFAULT"));

        assertEquals("com.xugu.quartz.demo.service.TaskService", TaskService.class.getName());
        assertTrue(true);
    }
}
