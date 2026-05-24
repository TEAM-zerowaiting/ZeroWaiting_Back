package com.zerowaiting.zwapi.global.scheduler.timeslot;

import com.zerowaiting.zwapi.store.shared.table.infrastructure.TableTimeSlotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimeslotValidateTasklet implements Tasklet {
    private final TableTimeSlotRepository timeSlotRepository;

    @Override
    public @Nullable RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        int expected = chunkContext.getStepContext()
                .getStepExecution()
                .getJobExecution()
                .getExecutionContext()
                .getInt("expectedCount");  // JobExecutionContext에서 바로 꺼냄

        LocalDate target = LocalDate.now();
        long actual = timeSlotRepository.countByIdDateTimeBetween(
                target.atStartOfDay(),
                target.plusDays(1).atStartOfDay()
        );

        if (actual < expected) {
            throw new IllegalStateException(
                    String.format("[Validate] 삽입 불일치 - 예상: %d, 실제: %d", expected, actual)
            );
        }

        return RepeatStatus.FINISHED;
    }
}
