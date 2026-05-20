package com.zerowaiting.zwapi.global.scheduler;

import com.google.common.collect.Lists;
import com.google.firebase.messaging.*;
import com.zerowaiting.zwapi.global.enums.ReservationStatus;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.notification.user.NotificationAgreementRepository;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import com.zerowaiting.zwapi.reservation.user.reserve.ReserveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ConfirmScheduler {
    private final ReserveRepository reserveRepository;
    private final NotificationAgreementRepository agreementRepository;

    // 방문(결제) 확정 알림 전송
    @Scheduled(cron = "0 15,45 * * * *")
    public void paymentConfirm() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reservationTime = now.plusMinutes(15);

        List<Reservation> reservationList = reserveRepository.findByTime(now, reservationTime);

        sendMessage(reservationList, "15분 뒤면 예약한 가게 입장 시간이예요! 방문 확정 여부를 알려주세요! 방문확정을 눌러야 조리가 시작돼요!");
    }


    // 이용 완료 알림 전송
    @Scheduled(cron = "0 20,50 * * * *")
    public void usingComplete() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reservationTime = now.plusMinutes(15);

        List<Reservation> reservationList = reserveRepository.findByTime(now, reservationTime);
        List<Reservation> filteredReservationList = reservationList.stream().filter(
                reservation -> reservation.getStatus() == ReservationStatus.PAYMENT_CONFIRMED
        ).toList();

        sendMessage(filteredReservationList, "식사는 즐거우셨나요? 이용 완료 버튼을 눌러주세요! 3일 뒤면 자동으로 변경돼요!");
    }

    private void sendMessage(List<Reservation> reservationList, String messageBody) {
        if (reservationList.isEmpty()) return;

        List<User> userList = reservationList.stream()
                .map(Reservation::getUser)
                .toList();

        List<Message> messages = agreementRepository.findAllUser(userList).stream()
                .filter(notification -> notification.getFcmToken() != null)
                .map(notification -> Message.builder()
                        .setToken(notification.getFcmToken())
                        .setNotification(Notification.builder()
                                .setTitle(notification.getUser().getNickname() + "님!")
                                .setBody(messageBody)
                                .build())
                        .build())
                .collect(Collectors.toList());

        if (messages.isEmpty()) return;

        // 500개씩 청크로 나눠서 비동기 전송
        List<List<Message>> chunks = Lists.partition(messages, 500);

        List<CompletableFuture<Void>> futures = chunks.stream()
                .map(chunk -> CompletableFuture.runAsync(() -> {
                    try {
                        BatchResponse response = FirebaseMessaging.getInstance().sendEach(chunk);
                        // log.info("성공: {}, 실패: {}", response.getSuccessCount(), response.getFailureCount());
                    } catch (FirebaseMessagingException e) {
                        // log.error("FCM 전송 실패: {}", e.getMessage());
                    }
                }))
                .toList();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }


    // 이용 완료 자동 변경
    @Scheduled(cron = "0 20,50 * * * *")
    public void updateUsingComplete() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime reservationTime = now.plusMinutes(15);

        List<Reservation> reservationList = reserveRepository.findByTime(now, reservationTime);

        List<Reservation> filteredReservationList = reservationList.stream()
                .filter(reservation -> reservation.getStatus() == ReservationStatus.PAYMENT_CONFIRMED)
                .peek(reservation -> reservation.setStatus(ReservationStatus.USING_COMPLETED))
                .toList();

        reserveRepository.saveAll(filteredReservationList);
    }

}
