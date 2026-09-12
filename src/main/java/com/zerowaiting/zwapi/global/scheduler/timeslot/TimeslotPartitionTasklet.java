package com.zerowaiting.zwapi.global.scheduler.timeslot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimeslotPartitionTasklet implements Tasklet {
    private final JdbcTemplate jdbcTemplate;

    @Override
    public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {

        // Job 파라미터에서 targetDate 꺼내기, 없으면 오늘 + 30일 기본값
        LocalDate target = chunkContext.getStepContext()
                .getStepExecution()
                .getJobParameters()
                .getLocalDate("targetDate");

        if (target == null) {
            target = LocalDate.now().plusDays(30);
        }

        LocalDate nextDay = target.plusDays(1);
        String partitionName = "p_" + target.format(DateTimeFormatter.BASIC_ISO_DATE);

        String sql = String.format(
                "ALTER TABLE table_time_slot ADD PARTITION " +
                        "(PARTITION %s VALUES LESS THAN (TO_DAYS('%s')))",
                partitionName, nextDay
        );

        try {
            jdbcTemplate.execute(sql);
            log.info("[Partition] 파티션 생성 완료 - {}", partitionName);
        } catch (DataAccessException e) {
            if (e.getMessage() != null && e.getMessage().contains("Duplicate partition name")) {
                log.warn("[Partition] 이미 존재하는 파티션 - {}", partitionName);
            } else {
                throw e;
            }
        }

        return RepeatStatus.FINISHED;
    }
}