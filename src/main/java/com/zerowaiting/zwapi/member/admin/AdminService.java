package com.zerowaiting.zwapi.member.admin;

import com.zerowaiting.zwapi.global.enums.ManagerStatus;
import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.exception.BadRequestException;
import com.zerowaiting.zwapi.global.exception.DuplicateException;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.global.location.LocationService;
import com.zerowaiting.zwapi.global.security.JwtUtil;
import com.zerowaiting.zwapi.global.security.dto.CustomUserInfoDto;
import com.zerowaiting.zwapi.global.security.dto.TokenData;
import com.zerowaiting.zwapi.global.util.identity.CheckRole;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.member.admin.dto.*;
import com.zerowaiting.zwapi.member.admin.password.AdminPWRepository;
import com.zerowaiting.zwapi.member.manager.domain.BusinessDeclaration;
import com.zerowaiting.zwapi.member.manager.domain.Manager;
import com.zerowaiting.zwapi.member.manager.domain.ManagerAccount;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthAccountRepository;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthBusiDeclarRepository;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthManagerRepository;
import com.zerowaiting.zwapi.member.shared.dto.sign.SignInRequest;
import com.zerowaiting.zwapi.member.shared.dto.sign.SignInResponse;
import com.zerowaiting.zwapi.store.manager.storeMgmt.applications.StoreMgmtService;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
public class AdminService {
    private final LocationService locationService;
    private final StoreMgmtService storeMgmtService;
    private final AdminRepository adminRepository;
    private final AdminPWRepository adminPWRepository;
    private final AuthManagerRepository authManagerRepository;
    private final AuthBusiDeclarRepository authBusiDeclarRepository;
    private final AuthAccountRepository authAccountRepository;
    private final StoreRepository storeRepository;
    private final ModelMapper modelMapper;
    private final JwtUtil jwtUtil;

    @Transactional
    public SignInResponse getAdminToken(SignInRequest request) {
        Admin admin = adminRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new NotFoundException("해당 이메일의 사용자가 없습니다."));

        CustomUserInfoDto info;

        String passwordHash = adminPWRepository.findByAdminId(admin.getId())
                .orElseThrow().getPasswordHashed();

        if (!passwordHash.equals(request.getPassword()))
            throw new NotFoundException("비밀번호가 일치하지 않습니다.");
        info = modelMapper.map(admin, CustomUserInfoDto.class);
        TokenData accessTokenData = jwtUtil.createAccessToken(info);
        TokenData refreshTokenData = jwtUtil.createAccessToken(info);
        return SignInResponse.builder()
                .role(RoleType.ROLE_ADMIN)
                .accessToken(accessTokenData.token())
                .accessExpiration(accessTokenData.expiredAt())
                .refreshToken(refreshTokenData.token())
                .refreshExpiration(refreshTokenData.expiredAt())
                .build();
    }

    public ManagerListResponse getPendingList() {
        CheckRole.checkAdmin();

        List<Manager> managerList = authManagerRepository.findAll();

        List<Long> managerIdList = managerList.stream()
                .map(com.zerowaiting.zwapi.member.manager.domain.Manager::getId)
                .toList();

        List<BusinessDeclaration> businessDeclarationList = authBusiDeclarRepository.findByManagerIdIn(managerIdList);
        List<ManagerAccount> accountList = authAccountRepository.findByManagerIdIn(managerIdList);

        Map<Long, BusinessDeclaration> businessMap = businessDeclarationList.stream()
                .collect(Collectors.toMap(b -> b.getManager().getId(), b -> b));
        Map<Long, ManagerAccount> accountMap = accountList.stream()
                .collect(Collectors.toMap(a -> a.getManager().getId(), a -> a));

        List<ManagerDto> managerDtoList = managerList.stream().map(manager -> {
            Long managerId = manager.getId();

            BusinessDeclaration b = businessMap.get(managerId);
            ManagerAccount a = accountMap.get(managerId);

            BusinessDeclarationWithImg businessDto = null;
            if (b != null && a != null) {
                businessDto = BusinessDeclarationWithImg.builder()
                        .corporationName(b.getCorporationName())
                        .corporationNumber(b.getCorporationNumber())
                        .representativeName(b.getRepresentativeName())
                        .dateOfBirth(b.getDateOfBirth())
                        .businessName(b.getBusinessName())
                        .registeredAddress(b.getRegisteredAddress())
                        .businessArea(b.getBusinessArea())
                        .typeOfBusiness(b.getTypeOfBusiness())
                        .formOfBusiness(b.getFormOfBusiness())
                        .latestDeclarationDate(b.getLatestDeclarationDate())
                        .businessNumber(b.getBusinessNumber())
                        .bankCode(a.getBankCode())
                        .accountNumber(a.getAccountNumber())
                        .accountHolderName(a.getAccountHolderName())
                        .imgPath(b.getImgPath())
                        .build();
            }

            return ManagerDto.builder()
                    .id(manager.getId())
                    .email(manager.getEmail())
                    .phoneNumber(manager.getPhoneNumber())
                    .status(manager.getStatus())
                    .businessDeclarationWithImg(businessDto)
                    .build();
        }).toList();


        return ManagerListResponse.builder()
                .managerDtoList(managerDtoList)
                .build();
    }

    @Transactional
    public void changeApprovementFirstTime(ManagerApproveRequest request) {
        Identity identity = getIdentityInfo();

        if (!identity.getRole().equals(RoleType.ROLE_ADMIN))
            throw new UnauthorizedException("권한이 없습니다.");

        com.zerowaiting.zwapi.member.manager.domain.Manager manager = authManagerRepository.findById(request.getId())
                .orElseThrow(() -> new BadRequestException("잘못된 입력입니다."));

        BusinessDeclaration businessDeclaration = authBusiDeclarRepository.findByManagerId(request.getId())
                .orElseThrow(() -> new BadRequestException("잘못된 입력입니다."));

        manager.setStatus(ManagerStatus.APPROVED);

        if (storeRepository.existsStoreByName(businessDeclaration.getBusinessName())) {
            throw new DuplicateException("이미 존재하는 상호명입니다.");
        }

        Store newStore = Store.builder()
                .manager(manager)
                .name(businessDeclaration.getBusinessName())
                .address(businessDeclaration.getRegisteredAddress())
                .build();

        GeoJsonPoint point = locationService.getPoint(businessDeclaration.getRegisteredAddress());

        if (point != null) {
            Store savedStore = storeRepository.save(newStore);
            storeMgmtService.createStoreLocation(savedStore.getId(), point.getX(), point.getY());
        } else {
            System.out.println("위경도 값을 찾을 수 없습니다.");
        }
    }

    @Transactional
    public void changeApprovement(ManagerApproveRequest request) {
        Identity identity = getIdentityInfo();

        if (!identity.getRole().equals(RoleType.ROLE_ADMIN))
            throw new UnauthorizedException("권한이 없습니다.");

        Manager manager = authManagerRepository.findById(request.getId())
                .orElseThrow(() -> new BadRequestException("잘못된 입력입니다."));

        manager.setStatus(ManagerStatus.APPROVED);
        manager.setStatusReason(request.getReason());

        authManagerRepository.save(manager);
    }

    @Transactional
    public void changeRejecting(ManagerRejectRequest request) {
        Identity identity = getIdentityInfo();

        if (!identity.getRole().equals(RoleType.ROLE_ADMIN))
            throw new UnauthorizedException("권한이 없습니다.");

        Manager manager = authManagerRepository.findById(request.getId())
                .orElseThrow(() -> new BadRequestException("잘못된 입력입니다."));

        manager.setStatus(ManagerStatus.REJECTED);
        manager.setStatusReason(request.getReason());
    }

    @Transactional
    public void makeTimeslot(LocalDate date) {

    }
}