package com.zerowaiting.zwapi.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {
    private static final int CORE_POOL_SIZE = 10;
    private static final int QUEUE_CAPACITY = 50;
    private static final int MAX_POOL_SIZE = 30;

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() { // 백그라운드 쓰레드 설정
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(CORE_POOL_SIZE);  // 기본으로 유지할 쓰레드 수
        executor.setQueueCapacity(QUEUE_CAPACITY); // 대기열 큐의 크기
        executor.setMaxPoolSize(MAX_POOL_SIZE);   // 최대 쓰레드 수
        executor.setThreadNamePrefix("AsyncThread-");
        executor.initialize();
        return executor;
    }
}
