package com.zerowaiting.zwapi.global.scheduler.timeslot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class TimeSlotScheduler {

    private final JobOperator jobOperator; // Job 실행/중지/재시작 명령 인터페이스
    private final Job timeSlotJob;  // Job 빈 직접 주입

    @Scheduled(cron = "0 18 1 * * *")
    public void runTimeSlotJob() throws Exception {
        JobParameters params = new JobParametersBuilder()
                .addLocalDate("targetDate", LocalDate.now().plusDays(30))
                .addLocalDateTime("runAt", LocalDateTime.now())  // 매번 고유값 -> 이걸 넣으면 같은 job은 두번 이상 실행하지 않기 때문에 자동으로 멱등성 보장.
                .toJobParameters();

        JobExecution executionId = jobOperator.start(timeSlotJob, params);  // Job 객체 직접 전달
        log.info("[TimeSlot] Job 시작 - executionId: {}", executionId);
    }
}