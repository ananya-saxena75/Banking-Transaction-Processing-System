package com.ananya.bank_system.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ThreadFactory;

@Configuration
public class ThreadPoolConfig {
    @Value("${banking.executor.pool-size}")
    private int poolSize;

    @Value("${banking.executor.queue-capacity}")
    private int queueCapacity;

    @Bean(destroyMethod = "shutdown")
    public ExecutorService transactionExecutor() {
        AtomicInteger counter = new AtomicInteger(1);

        ThreadFactory threadFactory = task ->
                new Thread(task, "banking-worker-" + counter.getAndIncrement());

        return new ThreadPoolExecutor(
                poolSize,
                poolSize,
                0L,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(queueCapacity),
                threadFactory,
                new ThreadPoolExecutor.AbortPolicy()
        );
    }
}