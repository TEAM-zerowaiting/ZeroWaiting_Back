//package com.zerowaiting.zwapi.global.config;
//
//import com.zerowaiting.zwapi.store.shared.table.applications.TimeSlotItemReader;
//import com.zerowaiting.zwapi.store.shared.table.domain.TableTimeSlot;
//import com.zerowaiting.zwapi.store.shared.table.infrastructure.TableTimeSlotRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.batch.core.configuration.JobRegistry;
//import org.springframework.batch.core.configuration.support.MapJobRegistry;
//import org.springframework.batch.core.job.Job;
//import org.springframework.batch.core.job.builder.JobBuilder;
//import org.springframework.batch.core.launch.JobOperator;
//import org.springframework.batch.core.launch.support.TaskExecutorJobOperator;
//import org.springframework.batch.core.repository.JobRepository;
//import org.springframework.batch.core.step.Step;
//import org.springframework.batch.core.step.builder.StepBuilder;
//import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
//import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
//import org.springframework.batch.infrastructure.repeat.RepeatStatus;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.task.SyncTaskExecutor;
//import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
//import org.springframework.transaction.PlatformTransactionManager;
//
//import javax.sql.DataSource;
//import java.time.LocalDateTime;
//
//@Slf4j
//@Configuration
//@RequiredArgsConstructor
//public class TimeSlotBatchConfig {
//
//    private final JobRepository jobRepository;
//    private final PlatformTransactionManager transactionManager;
//    private final TableTimeSlotRepository tableTimeSlotRepository;
//    private final TimeSlotItemReader timeSlotItemReader;
//    private final DataSource dataSource;
//
//    private static final int CHUNK_SIZE = 500;
//
//    @Bean
//    public Job timeSlotJob() {
//        return new JobBuilder("timeSlotJob", jobRepository)
//                .start(deleteStep())
//                .next(insertStep())
//                .build();
//    }
//
//    @Bean
//    public Step deleteStep() {
//        return new StepBuilder("deleteStep", jobRepository)
//                .tasklet((contribution, chunkContext) -> {
//                    LocalDateTime threshold = LocalDateTime.now();
//                    int deleted = tableTimeSlotRepository.deleteExpiredTimeSlot(threshold);
//                    log.info("[TimeSlot] 만료 슬롯 {}건 삭제 완료", deleted);
//                    return RepeatStatus.FINISHED;
//                }, transactionManager)
//                .build();
//    }
//
//    /* ── Step 2: 슬롯 삽입 ── */
//    @Bean
//    public Step insertStep() {
//        return new StepBuilder("insertStep", jobRepository)
//                .<TableTimeSlot, TableTimeSlot>chunk(CHUNK_SIZE)
//                .transactionManager(transactionManager)
//                .reader(timeSlotItemReader)
//                .writer(timeSlotWriter())
//                .faultTolerant()
//                .retryLimit(3)
//                .retry(Exception.class)
//                .build();
//    }
//
//    @Bean
//    public JdbcBatchItemWriter<TableTimeSlot> timeSlotWriter() {
//        return new JdbcBatchItemWriterBuilder<TableTimeSlot>()
//                .dataSource(dataSource)
//                .sql("""
//                    INSERT INTO table_time_slot
//                        (store_table_id, date_time, is_active, created_at, updated_at)
//                    VALUES
//                        (:storeTableId, :dateTime, :isActive, :createdAt, :updatedAt)
//                """)
//                .itemSqlParameterSourceProvider(slot -> {
//                    MapSqlParameterSource params = new MapSqlParameterSource();
//                    params.addValue("storeTableId", slot.getStoreTable().getId());
//                    params.addValue("dateTime",     slot.getDateTime());
//                    params.addValue("isActive",     slot.getIsActive());
//                    params.addValue("createdAt",    LocalDateTime.now());
//                    params.addValue("updatedAt",    LocalDateTime.now());
//                    return params;
//                })
//                .build();
//    }
//
//    @Bean
//    public JobOperator jobOperator(JobRepository jobRepository) {
//        TaskExecutorJobOperator operator = new TaskExecutorJobOperator();
//        operator.setJobRepository(jobRepository);
//        operator.setTaskExecutor(new SyncTaskExecutor());
//        return operator;
//    }
//
//    @Bean
//    public JobRegistry jobRegistry() {
//        return new MapJobRegistry();
//    }
//}
