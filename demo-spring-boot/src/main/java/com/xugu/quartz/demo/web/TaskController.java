package com.xugu.quartz.demo.web;

import com.xugu.quartz.demo.service.TaskService;
import org.quartz.SchedulerException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/task")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/simpleJob")
    public ResponseEntity<Map<String, String>> createSimpleJob(
            @RequestParam String jobName,
            @RequestParam(defaultValue = "DEFAULT") String jobGroup,
            @RequestParam String triggerName,
            @RequestParam(defaultValue = "DEFAULT") String triggerGroup,
            @RequestParam(defaultValue = "10") int intervalSeconds) throws SchedulerException {
        taskService.createSimpleJob(jobName, jobGroup, triggerName, triggerGroup, intervalSeconds);
        return ResponseEntity.ok(Collections.singletonMap("status", "created"));
    }

    @PostMapping("/pause")
    public ResponseEntity<Map<String, String>> pause(
            @RequestParam String jobName,
            @RequestParam(defaultValue = "DEFAULT") String jobGroup) throws SchedulerException {
        taskService.pauseJob(jobName, jobGroup);
        return ResponseEntity.ok(Collections.singletonMap("status", "paused"));
    }

    @PostMapping("/resume")
    public ResponseEntity<Map<String, String>> resume(
            @RequestParam String jobName,
            @RequestParam(defaultValue = "DEFAULT") String jobGroup) throws SchedulerException {
        taskService.resumeJob(jobName, jobGroup);
        return ResponseEntity.ok(Collections.singletonMap("status", "resumed"));
    }

    @PostMapping("/reschedule")
    public ResponseEntity<Map<String, String>> reschedule(
            @RequestParam String triggerName,
            @RequestParam(defaultValue = "DEFAULT") String triggerGroup,
            @RequestParam int intervalSeconds) throws SchedulerException {
        taskService.reschedule(triggerName, triggerGroup, intervalSeconds);
        return ResponseEntity.ok(Collections.singletonMap("status", "rescheduled"));
    }

    @DeleteMapping("/deleteJob")
    public ResponseEntity<Map<String, String>> deleteJob(
            @RequestParam String jobName,
            @RequestParam(defaultValue = "DEFAULT") String jobGroup) throws SchedulerException {
        taskService.deleteJob(jobName, jobGroup);
        return ResponseEntity.ok(Collections.singletonMap("status", "deleted"));
    }
}
