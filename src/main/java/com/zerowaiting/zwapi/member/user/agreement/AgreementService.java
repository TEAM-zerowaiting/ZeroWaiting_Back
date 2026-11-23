package com.zerowaiting.zwapi.member.user.agreement;

import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.util.TimeTranslator;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
public class AgreementService {
    private final UserLocationAgreementRepository userLocationAgreementRepository;
    private final UserRepository userRepository;
    private final TimeTranslator timeTranslator;

    @Transactional
    public void updateUserLocationAgreementStatus(LocationAgreementRequest request) {
        Identity identity = getIdentityInfo();
        User user = userRepository.findById(identity.getId()).orElseThrow(() -> new NotFoundException("유저가 존재하지 않습니다."));

        Optional<UserLocationAgreement> agreement = userLocationAgreementRepository.findByUser(user);

        if (agreement.isEmpty()) {
            UserLocationAgreement locationAgreement = UserLocationAgreement.builder()
                    .user(user)
                    .agreedLocation(request.isStatus())
                    .timestamp(timeTranslator.translateStringToTime(request.getTimestamp()))
                    .build();
            userLocationAgreementRepository.save(locationAgreement);
        } else {
            agreement.get().setAgreedLocation(request.isStatus());
            agreement.get().setTimestamp(timeTranslator.translateStringToTime(request.getTimestamp()));
        }
    }
}
