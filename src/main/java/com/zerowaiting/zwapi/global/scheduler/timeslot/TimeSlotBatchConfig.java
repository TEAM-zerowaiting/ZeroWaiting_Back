package com.zerowaiting.zwapi.global.scheduler.timeslot;

import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import com.zerowaiting.zwapi.store.shared.openingTime.StoreOpeningHoursRepository;
import com.zerowaiting.zwapi.store.shared.table.infrastructure.StoreTableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;


@Slf4j
@Configuration
@RequiredArgsConstructor
public class TimeSlotBatchConfig {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager txManager;

    private final TimeslotPartitionTasklet partitionTasklet;
    private final TimeslotValidateTasklet validateTasklet;
    private final TimeslotCleanupTasklet  cleanupTasklet;

    private final TimeSlotItemWriter timeslotItemWriter;

    private final StoreRepository storeRepository;
    private final StoreOpeningHoursRepository openingHoursRepository;
    private final StoreTableRepository tableRepository;


    @Bean
    public Job timeslotJob() {
        return new JobBuilder("timeslotJob", jobRepository)
                .start(partitionStep())
                .next(insertStep())
                .next(validateStep())
                .next(cleanupStep())
                .build(); // 앞의 job이 실패하면 뒤의 job이 실행되지 않는다.
    }

    // @Bean public Step extractStep()   { return buildStep("extractStep",   extractTasklet); }
    @Bean public Step partitionStep() { return buildStep("partitionStep", partitionTasklet); }
    @Bean public Step validateStep()  { return buildStep("validateStep",  validateTasklet); }
    @Bean public Step cleanupStep()   { return buildStep("cleanupStep",   cleanupTasklet); }

    @Bean
    public Step insertStep() {
        return new StepBuilder("insertStep", jobRepository)
                .<TableTimeSlot, TableTimeSlot>/*<Reader가 읽는 타입, Writer가 쓰는 타입>*/chunk(500)
                .transactionManager(txManager)
                .reader(timeSlotItemReader())
                .writer(timeslotItemWriter)
                .build();
    }

    @Bean
    @org.springframework.batch.core.configuration.annotation.StepScope
    public TimeSlotItemReader timeSlotItemReader() {
        // Step 실행마다 새 인스턴스 생성 → storeIndex, slotBuffer 항상 초기화됨
        return new TimeSlotItemReader(storeRepository, openingHoursRepository, tableRepository);
    }


    private Step buildStep(String name, Tasklet tasklet) {
        return new StepBuilder(name, jobRepository)
                .tasklet(tasklet, txManager) // step을 tasklet() 방식으로 구성할 대 반드시 이 txManager를 넘겨야 함. step 하나가 하나의 트랜잭션
                .build();
    }
}
