package com.xugu.quartz.demo.config;

import com.xugu.quartz.demo.listener.DemoTriggerListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.quartz.SchedulerFactoryBeanCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

@Configuration
public class QuartzDemoConfig {

    private static final Logger log = LoggerFactory.getLogger(QuartzDemoConfig.class);

    private static final String SCHEMA_RESOURCE =
            "org/quartz/impl/jdbcjobstore/tables_xugu.sql";

    @Bean
    public SchedulerFactoryBeanCustomizer demoTriggerListenerCustomizer(
            DemoTriggerListener demoTriggerListener) {
        return factory -> factory.setGlobalTriggerListeners(demoTriggerListener);
    }

    /**
     * Reminds operators to apply {@code tables_xugu.sql} when
     * {@code spring.quartz.jdbc.initialize-schema=NEVER} (production default).
     */
    @Bean
    public CommandLineRunner schemaHintRunner() {
        return args -> {
            boolean present = new ClassPathResource(SCHEMA_RESOURCE).exists();
            log.info("Quartz Xugu schema resource {} present={} — "
                            + "apply manually (or set spring.quartz.jdbc.initialize-schema=ALWAYS once) "
                            + "before starting JDBC JobStore against a fresh database",
                    SCHEMA_RESOURCE, present);
        };
    }
}
