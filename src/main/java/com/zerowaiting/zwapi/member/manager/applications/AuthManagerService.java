package com.zerowaiting.zwapi.member.manager.applications;

import com.zerowaiting.zwapi.global.enums.ManagerStatus;
import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.BadRequestException;
import com.zerowaiting.zwapi.global.exception.DuplicateException;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.security.JwtUtil;
import com.zerowaiting.zwapi.global.security.dto.CustomUserInfoDto;
import com.zerowaiting.zwapi.global.security.dto.TokenData;
import com.zerowaiting.zwapi.global.util.img.ImgData;
import com.zerowaiting.zwapi.global.util.img.ImgStore;
import com.zerowaiting.zwapi.member.manager.domain.Account;
import com.zerowaiting.zwapi.member.manager.domain.BusinessDeclaration;
import com.zerowaiting.zwapi.member.manager.domain.Manager;
import com.zerowaiting.zwapi.member.manager.domain.ManagerPassword;
import com.zerowaiting.zwapi.member.manager.dto.BusinessDeclarationDto;
import com.zerowaiting.zwapi.member.manager.dto.SignInResponse;
import com.zerowaiting.zwapi.member.shared.dto.sign.SignInRequest;
import com.zerowaiting.zwapi.member.manager.dto.SignUpRequest;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthAccountRepository;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthBusiDeclarRepository;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthManagerPWRepository;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthManagerRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.antlr.v4.runtime.Token;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthManagerService {
    private final AuthManagerRepository authManagerRepository;
    private final AuthBusiDeclarRepository authBusiDeclarRepository;
    private final AuthManagerPWRepository authManagerPWRepository;
    private final AuthAccountRepository authAccountRepository;
    private final StoreRepository storeRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;
    private final ImgStore imgStore;
    private final JwtUtil jwtUtil;

    @Transactional
    public void managerSignUp(MultipartFile img, SignUpRequest request) {
        String encodedPassword;
        BusinessDeclarationDto dtoBD = request.getBusinessDeclaration();

        if (authManagerRepository.existsManagerByEmail(request.getEmail()))
            throw new DuplicateException("이미 가입된 메일입니다.");

        // 중복된 휴대폰 번호 로직 추가
        if (authManagerRepository.existsManagerByPhoneNumber(request.getPhoneNumber()))
            throw new DuplicateException("이미 가입된 전화번호 입니다.");

        if (authBusiDeclarRepository.existsByRegisteredAddressAndBusinessNumber(
                dtoBD.getRegisteredAddress(), dtoBD.getBusinessNumber())) {
            throw new DuplicateException("이미 가입된 매장입니다.");
        }

        if (img.isEmpty())
            throw new BadRequestException("영업신고증 사진이 없습니다.");

        do {
            encodedPassword = passwordEncoder.encode(request.getPassword());
        } while (!checkDupPassword(encodedPassword));

        ImgData imgInfo = imgStore.getStorageImgName(img, ImgStore.DECLARATION);

        Manager newManager = Manager.builder()
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .build();

        Manager savedManager = authManagerRepository.save(newManager);


        ManagerPassword managerPassword = ManagerPassword.builder()
                .manager(savedManager)
                .passwordHashed(encodedPassword)
                .build();

        BusinessDeclaration declaration = BusinessDeclaration.builder()
                .manager(savedManager)
                .corporationName(dtoBD.getCorporationName())
                .corporationNumber(dtoBD.getCorporationNumber())
                .representativeName(dtoBD.getRepresentativeName())
                .dateOfBirth(dtoBD.getDateOfBirth())
                .businessName(dtoBD.getBusinessName())
                .zoneCode(dtoBD.getZoneCode())
                .registeredAddress(dtoBD.getRegisteredAddress())
                .registeredAddressDetail(dtoBD.getRegisteredAddressDetail())
                .businessArea(dtoBD.getBusinessArea())
                .typeOfBusiness(dtoBD.getTypeOfBusiness())
                .formOfBusiness(dtoBD.getFormOfBusiness())
                .latestDeclarationDate(dtoBD.getLatestDeclarationDate())
                .imgName(imgInfo.getImgName())
                .imgPath(imgInfo.getImgPath())
                .businessNumber(dtoBD.getBusinessNumber())
                .build();

        Account account = Account.builder()
                .manager(savedManager)
                .bankCode(dtoBD.getBankCode())
                .accountNumber(dtoBD.getAccountNumber())
                .accountHolderName(dtoBD.getAccountHolderName())
                .build();

        authManagerPWRepository.save(managerPassword);
        authBusiDeclarRepository.save(declaration);
        authAccountRepository.save(account);
    }

    private boolean checkDupPassword(String encodedPassword) {
            List<String> managerPasswordList = authManagerPWRepository.findPasswordHashedAll();
        return managerPasswordList.stream().noneMatch(pw -> pw.equals(encodedPassword));
    }

    @Transactional
    public SignInResponse getManagerToken(SignInRequest request) {
        Manager manager = authManagerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new NotFoundException("이메일이 일치하지 않습니다."));
        String requestPassword = request.getPassword();

        switch (manager.getStatus()) {
            case ManagerStatus.PENDING ->
                throw new UnauthorizedException("승인 대기 중인 계정입니다.");
            case ManagerStatus.REJECTED ->
                throw new UnauthorizedException("승인이 거절된 계정입니다.");
        }

        CustomUserInfoDto info;

        String passwordHash = authManagerPWRepository.findByManagerId(
                manager.getId()).orElseThrow().getPasswordHashed();
        if (!passwordEncoder.matches(requestPassword, passwordHash))
            throw new NotFoundException("비밀번호가 일치하지 않습니다.");
        authManagerRepository.save(manager);
        info = modelMapper.map(manager, CustomUserInfoDto.class);

        Store store = storeRepository.findByManagerId(manager.getId())
                .orElseThrow(() -> new NotFoundException("등록된 가게가 없습니다."));

        TokenData accessTokenData = jwtUtil.createAccessToken(info);
        TokenData refreshTokenData = jwtUtil.createRefreshToken(info);
        manager.setRefreshToken(refreshTokenData.token());

        return SignInResponse.builder()
                .role(RoleType.ROLE_MANAGER)
                .accessToken(accessTokenData.token())
                .accessExpiredAt(accessTokenData.expiredAt())
                .refreshToken(refreshTokenData.token())
                .refreshExpiredAt(refreshTokenData.expiredAt())
                .storeId(store.getId())
                .build();
    }
}
