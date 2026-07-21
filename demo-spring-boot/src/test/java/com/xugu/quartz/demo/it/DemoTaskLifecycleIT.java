package com.xugu.quartz.demo.it;

import com.xugu.quartz.demo.DemoApplication;
import com.xugu.quartz.demo.job.DemoJob;
import com.xugu.quartz.demo.listener.DemoTriggerListener;
import com.xugu.quartz.demo.service.TaskService;
import com.xugu.quartz.demo.support.XuguIntegrationCondition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.quartz.Scheduler;
import org.quartz.SchedulerMetaData;
import org.quartz.SimpleTrigger;
import org.quartz.Trigger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.quartz.LocalDataSourceJobStore;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Gated Spring Boot user-path lifecycle IT ({@code Q_USR_*}, {@code Q_JST_002}, {@code Q_CFG_002}).
 * Enable with {@code -Dxugu.run.integration=true}.
 */
@ExtendWith(XuguIntegrationCondition.class)
@SpringBootTest(classes = DemoApplication.class)
@TestPropertySource(properties = {
        "spring.quartz.jdbc.initialize-schema=NEVER",
        "spring.quartz.jdbc.platform=xugu"
})
class DemoTaskLifecycleIT {

    private static final String JOB = "usrJob";
    private static final String GROUP = "USR";
    private static final String TRIGGER = "usrTrigger";

    @Autowired
    private TaskService taskService;

    @Autowired
    private Scheduler scheduler;

    @Autowired
    private DemoTriggerListener demoTriggerListener;

    @BeforeEach
    void reset() throws Exception {
        demoTriggerListener.reset();
        DemoJob.EXECUTIONS.set(0);
        if (taskService.jobExists(JOB, GROUP)) {
            taskService.deleteJob(JOB, GROUP);
        }
    }

    @Test
    void springJdbcJobStore_Q_JST_002() throws Exception {
        SchedulerMetaData meta = scheduler.getMetaData();
        assertNotNull(meta.getJobStoreClass());
        assertTrue(LocalDataSourceJobStore.class.isAssignableFrom(meta.getJobStoreClass())
                        || meta.getJobStoreClass().getName().contains("JobStore"),
                "expected JDBC JobStore, got " + meta.getJobStoreClass().getName());
        assertFalse(meta.getJobStoreClass().getName().contains("RAMJobStore"));
    }

    @Test
    void platformXuguSchemaResource_Q_CFG_002() {
        assertTrue(new ClassPathResource("org/quartz/impl/jdbcjobstore/tables_xugu.sql").exists(),
                "platform=xugu must resolve tables_xugu.sql from dialect jar");
    }

    @Test
    void createSimpleJob_Q_USR_001() throws Exception {
        taskService.createSimpleJob(JOB, GROUP, TRIGGER, GROUP, 30);
        assertTrue(taskService.jobExists(JOB, GROUP));
        assertNotNull(scheduler.getTrigger(
                org.quartz.TriggerKey.triggerKey(TRIGGER, GROUP)));
    }

    @Test
    void pauseJob_Q_USR_002() throws Exception {
        taskService.createSimpleJob(JOB, GROUP, TRIGGER, GROUP, 30);
        taskService.pauseJob(JOB, GROUP);
        assertEquals(Trigger.TriggerState.PAUSED,
                taskService.getTriggerState(TRIGGER, GROUP));
    }

    @Test
    void resumeJob_Q_USR_003() throws Exception {
        taskService.createSimpleJob(JOB, GROUP, TRIGGER, GROUP, 30);
        taskService.pauseJob(JOB, GROUP);
        taskService.resumeJob(JOB, GROUP);
        assertEquals(Trigger.TriggerState.NORMAL,
                taskService.getTriggerState(TRIGGER, GROUP));
    }

    @Test
    void reschedule_Q_USR_004() throws Exception {
        taskService.createSimpleJob(JOB, GROUP, TRIGGER, GROUP, 30);
        taskService.reschedule(TRIGGER, GROUP, 45);
        SimpleTrigger st = taskService.getSimpleTrigger(TRIGGER, GROUP);
        assertNotNull(st);
        assertEquals(45_000L, st.getRepeatInterval());
    }

    @Test
    void deleteJob_Q_USR_005() throws Exception {
        taskService.createSimpleJob(JOB, GROUP, TRIGGER, GROUP, 30);
        taskService.deleteJob(JOB, GROUP);
        assertFalse(taskService.jobExists(JOB, GROUP));
        assertEquals(Trigger.TriggerState.NONE,
                taskService.getTriggerState(TRIGGER, GROUP));
    }

    @Test
    void globalTriggerListenerObservable_Q_USR_006() throws Exception {
        demoTriggerListener.reset();
        DemoJob.EXECUTIONS.set(0);
        taskService.createSimpleJob(JOB, GROUP, TRIGGER, GROUP, 1);

        long deadline = System.currentTimeMillis() + 15_000L;
        while (System.currentTimeMillis() < deadline
                && !demoTriggerListener.wasFired()) {
            Thread.sleep(200L);
        }
        assertTrue(demoTriggerListener.wasFired(),
                "DemoTriggerListener should observe at least one fire");
        assertTrue(demoTriggerListener.getFireCount() >= 1);
    }
}
