package com.zerowaiting.zwapi.store.user.call;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkUser;

@Slf4j
@Service
@RequiredArgsConstructor
public class ManagerCallService {

    public void callManager(Long storeId, ManagerCallRequest request) {
        checkUser();

        try{
            // TODO: 실제 알림 전송 로직 구현 위치 (DB 저장 X)
            // 향후 여기에 Redis Pub/Sub, SSE, FCM(Firebase) 등을 사용하여 (SSE (Server-Sent Events) 🌟 추천)
            // 해당 storeId를 구독 중인 사장님 앱/웹으로 실시간 알림을 쏘는 코드가 들어갑니다.

            log.info("🔔 [직원 호출] 가게 ID: {}, 테이블 번호: {}, 예약 ID: {}",
                    storeId, request.getTableNumber(), request.getReservationId());

        } catch (Exception e) {
            log.error("직원 호출 중 오류 발생", e);
            throw new IllegalStateException("직원 호출에 실패하였습니다.");
        }
    }
}
