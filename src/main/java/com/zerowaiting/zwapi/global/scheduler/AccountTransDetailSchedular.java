package com.zerowaiting.zwapi.global.scheduler;

import com.zerowaiting.zwapi.global.scheduler.dto.BankApiTransDetailResponse;
import com.zerowaiting.zwapi.member.user.zeropay.ZeropayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountTransDetailSchedular {
    private final ObjectMapper objectMapper;
    private final ZeropayService zeropayService;

    @Value("${bankpay.api.key}")
    private String API_KEY;
    @Value("${bankpay.secret.key}")
    private String SECRET_KEY;
    @Value("${bankpay.api.url.trans-detail}")
    private String API_URL;
    @Value("${zerowaiting.bankcode}")
    private String BANK_CODE;
    @Value("${zerowaiting.accountNumber}")
    private String ACCOUNT_NUMBER;
    @Value("${zerowaiting.accountPassword}")
    private String ACCOUNT_PASSWORD;
    @Value("${zerowaiting.residentNumber}")
    private String RESIDENT_NUMBER;


    @Scheduled(fixedDelay = 1500000)
    public void scheduler() {
        log.info("[AccountTrans] 스케줄러 실행 - {}", LocalDateTime.now());
        BankApiTransDetailResponse response = callBankApiTransCheck();

        if (response != null && response.getSuccess()) {
            zeropayService.saveTransData(response.getTransactions());
        }
    }

    private BankApiTransDetailResponse callBankApiTransCheck() {
        LocalDate end = LocalDate.now();
        String requestBody = getString(end);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + API_KEY + ":" + SECRET_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request, HttpResponse.BodyHandlers.ofString()
            );

            return objectMapper.readValue(response.body(), BankApiTransDetailResponse.class);

        } catch (IOException | InterruptedException e) {
            // throw new RuntimeException(e);
        }

        return null;
    }

    private String getString(LocalDate end) {
        LocalDate start = end;

        LocalTime time = LocalTime.now();
        if (time.getHour() == 0 && time.getMinute() <= 5) {
            start = end.minusDays(1);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");

        return """
    {
        "bankCode": "%s",
        "accountNumber": "%s",
        "accountPassword": "%s",
        "residentNumber": "%s",
        "startDate": "%s",
        "endDate": "%s"
    }
    """.formatted(BANK_CODE, ACCOUNT_NUMBER, ACCOUNT_PASSWORD, RESIDENT_NUMBER,
                start.format(formatter), end.format(formatter));
    }
}
