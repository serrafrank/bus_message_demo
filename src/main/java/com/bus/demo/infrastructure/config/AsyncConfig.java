package com.bus.demo.infrastructure.config;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Configuration for asynchronous event processing.
 * Enables Spring's @Async annotation support and provides a custom thread pool for event handling.
 */
@Configuration
@EnableAsync
@Slf4j
public class AsyncConfig {

    /**
     * Virtual thread executor for asynchronous event processing.
     * Uses Java 21's virtual threads for lightweight, scalable concurrency.
     */
    @Bean(name = "virtualThreadExecutor")
    public Executor virtualThreadExecutor() {
        log.info("Initializing virtual thread executor for event processing");
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}