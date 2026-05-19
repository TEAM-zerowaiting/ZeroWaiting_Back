package com.zerowaiting.zwapi.global.scheduler.timeslot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimeslotCleanupTasklet implements Tasklet {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {

        LocalDate yesterday = LocalDate.now().minusDays(1);

        List<String> partitions = jdbcTemplate.queryForList(
                "SELECT PARTITION_NAME " +
                        "FROM INFORMATION_SCHEMA.PARTITIONS " +
                        "WHERE TABLE_NAME = 'table_time_slot' " +
                        "AND TABLE_SCHEMA = DATABASE() " +
                        "AND PARTITION_NAME IS NOT NULL",
                String.class
        );

        List<String> targets = partitions.stream()
                .filter(name -> {
                    try {
                        LocalDate partitionDate = LocalDate.parse(
                                name.replace("p_", ""),
                                DateTimeFormatter.BASIC_ISO_DATE
                        );
                        return !partitionDate.isAfter(yesterday);
                    } catch (Exception e) {
                        return false;
                    }
                }).toList();

        String partitionNames = String.join(", ", targets);
        String sql = String.format(
                "ALTER TABLE table_time_slot DROP PARTITION %s", partitionNames
        );

        jdbcTemplate.execute(sql);
        log.info("[Cleanup] 파티션 DROP 완료 - {}", partitionNames);

        return RepeatStatus.FINISHED;
    }
}
