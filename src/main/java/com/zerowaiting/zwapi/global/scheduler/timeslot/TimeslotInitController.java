package com.zerowaiting.zwapi.global.scheduler.timeslot;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/admin/timeslot")
@RequiredArgsConstructor
public class TimeslotInitController {

    private final JobOperator jobOperator;
    private final JobRepository jobRepository;
    private final Job timeslotJob;

    @PostMapping("/init")
    public ResponseEntity<String> initTimeslots(
            @RequestParam(defaultValue = "30") int days
    ) throws Exception {
        LocalDateTime startTime = LocalDateTime.now();
        log.info("[TimeSlot Init] 시작 - {}일치 생성 요청, 시작시간: {}", days, startTime);

        List<String> results = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;

        for (int i = 0; i < days; i++) {
            LocalDate targetDate = LocalDate.now().plusDays(i);
            try {
                JobParameters params = new JobParametersBuilder()
                        .addLocalDate("targetDate", targetDate)
                        .addLocalDateTime("runAt", LocalDateTime.now())
                        .toJobParameters();

                jobOperator.start(timeslotJob, params);

                // JobRepository로 매번 DB에서 최신 상태 조회 (실시간 폴링)
                JobExecution execution;
                do {
                    Thread.sleep(500);
                    execution = jobRepository.getLastJobExecution(timeslotJob.getName(), params);
                } while (execution == null || execution.isRunning());

                if (execution.getStatus() == BatchStatus.COMPLETED) {
                    log.info("[TimeSlot Init] {} 생성 완료", targetDate);
                    results.add(targetDate + ": SUCCESS");
                    successCount++;
                } else {
                    log.error("[TimeSlot Init] {} 생성 실패 - status: {}", targetDate, execution.getStatus());
                    results.add(targetDate + ": FAIL (" + execution.getStatus() + ")");
                    failCount++;
                }

            } catch (Exception e) {
                log.error("[TimeSlot Init] {} 생성 실패 - {}", targetDate, e.getMessage());
                results.add(targetDate + ": FAIL (" + e.getMessage() + ")");
                failCount++;
            }
        }

        LocalDateTime endTime = LocalDateTime.now();
        long elapsedSeconds = java.time.Duration.between(startTime, endTime).getSeconds();

        String summary = String.format(
                "완료 - 성공: %d일, 실패: %d일, 소요시간: %d초\n%s",
                successCount, failCount, elapsedSeconds,
                String.join("\n", results)
        );

        log.info("[TimeSlot Init] {}", summary);
        return ResponseEntity.ok(summary);
    }
}