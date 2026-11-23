package com.zerowaiting.zwapi.reservation.user.paymentList;

import com.zerowaiting.zwapi.global.enums.PaymentStatus;
import com.zerowaiting.zwapi.global.enums.ReservationStatus;
import com.zerowaiting.zwapi.payment.user.Payment;
import com.zerowaiting.zwapi.reservation.shared.domain.Reservation;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreThumbnail;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreThumbnailRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.zerowaiting.zwapi.reservation.user.paymentList.dto.PaymentListResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;
import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentListService {
    private final PaymentListRepository paymentListRepository;
    private final StoreThumbnailRepository thumbnailRepository;

    public PaymentListResponse getPaymentList(){
        checkUser();
        Long userId = getIdentityInfo().getId();

        try{
            // 2. 유저의 결제 내역 최신순 조회
            List<Payment> payments = paymentListRepository.findByReservation_User_IdAndReservation_UserDeleteFalseOrderByCreatedAtDesc(userId);

            // 3. Entity -> DTO 변환
            List<PaymentListResponse.PaymentItemDto> paymentItems = payments.stream().map(payment -> {
                Reservation reservation = payment.getReservation();
                Store store = reservation.getStore();

                Optional<String> thumbnailPath = thumbnailRepository.findFirstByStoreOrderByIdAsc(store)
                        .map(StoreThumbnail::getImgPath);

                String thumbnail = thumbnailPath.orElse("");

                String resDateTime = formatDateTime(reservation.getDateTime());
                String payDateTime = formatDateTime(payment.getCreatedAt());

                // Reservation DTO 조립
                PaymentListResponse.ReservationInfoDto resDto = PaymentListResponse.ReservationInfoDto.builder()
                        .reservationId(reservation.getId())
                        .storeId(store.getId())
                        .storeName(store.getName())
                        .storeCategory(store.getMainCategory())
                        .storePhoneNumber(store.getPhoneNumber())
                        .dateTime(resDateTime)
                        .status(reservation.getStatus()) // 조합된 최종 상태값
                        .imgPath(thumbnail)
                        .build();

                // Payment DTO 조립
                PaymentListResponse.PaymentInfoDto payDto = PaymentListResponse.PaymentInfoDto.builder()
                        .paymentId(payment.getId())
                        .totalPaymentPrice(payment.getAmountPaid())
                        .dateTime(payDateTime)
                        .status(payment.getStatus()) // 조합된 최종 상태값
                        .build();

                return new PaymentListResponse.PaymentItemDto(resDto, payDto);
            }).collect(Collectors.toList());

            return new PaymentListResponse(paymentItems);

        } catch (Exception e) {
            log.error("결제 내역 불러오기 실패", e);
            throw new IllegalStateException("불러오기에 실패하였습니다.", e);
        }
    }

    private String resolveDisplayStatus(ReservationStatus resStatus, PaymentStatus payStatus) {
        if (resStatus == null || payStatus == null) return "상태 불명";

        if (resStatus == ReservationStatus.CANCEL_REQUESTED && payStatus == PaymentStatus.REFUND_COMPLETED) {
            return "환불완료";
        }
        if (resStatus == ReservationStatus.APPROVED && payStatus == PaymentStatus.SETTLEMENT_WAITING) {
            return "결제완료";
        }
        if (resStatus == ReservationStatus.REJECTED && payStatus == PaymentStatus.REFUND_COMPLETED) {
            return "환불완료";
        }
        if (resStatus == ReservationStatus.REJECTED && payStatus == PaymentStatus.SETTLEMENT_WAITING) {
            return "예약 거절됨";
        }
        if (resStatus == ReservationStatus.PAYMENT_CONFIRMED && payStatus == PaymentStatus.SETTLEMENT_WAITING) {
            return "결제확정";
        }
        if (resStatus == ReservationStatus.UNAVAILABLE && payStatus == PaymentStatus.SETTLEMENT_WAITING) {
            return "이용불가";
        }
        if (resStatus == ReservationStatus.UNAVAILABLE && payStatus == PaymentStatus.REFUND_COMPLETED) {
            return "환불완료";
        }
        if (resStatus == ReservationStatus.USING_COMPLETED &&
                (payStatus == PaymentStatus.SETTLEMENT_WAITING || payStatus == PaymentStatus.SETTLEMENT_COMPLETED)) {
            return "이용완료";
        }

        return "상태 불명"; // 매칭되는 조건이 없을 경우 (에러 방지용)
    }

    // 날짜 포맷팅 로직 (명세서의 2026.10.10.13:15 형식 반영)
    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DateTimeFormatter.ofPattern("yyyy.MM.dd.HH:mm"));
    }
}
