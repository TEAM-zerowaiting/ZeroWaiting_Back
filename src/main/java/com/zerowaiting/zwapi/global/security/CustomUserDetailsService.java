package com.zerowaiting.zwapi.global.security;

import com.zerowaiting.zwapi.global.security.dto.CustomUserInfoDto;
import com.zerowaiting.zwapi.member.admin.Admin;
import com.zerowaiting.zwapi.member.admin.AdminRepository;
import com.zerowaiting.zwapi.member.manager.domain.Manager;
import com.zerowaiting.zwapi.member.manager.infrastructures.AuthManagerRepository;
import com.zerowaiting.zwapi.member.user.shared.infrasturctures.UserRepository;
import com.zerowaiting.zwapi.member.user.shared.domain.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private static final String NOT_EXIST_USER = "해당하는 유저가 없습니다.";
    private final AuthManagerRepository authManagerRepository;
    private final UserRepository authUserRepository;
    private final AdminRepository adminRepository;
    private final ModelMapper modelMapper;

    @Override
    public UserDetails loadUserByUsername(String id) throws UsernameNotFoundException {
        // JwtAuthFilter에서 JWT의 유효성을 검증한 이후, JWT에서 추출한 유저 식별자 email과 일치하는 User가 DB에 존재히는지의 여부를 판단
        // 존재하면, Spring Security에서 내부적으로 사용되는 Auth 객체(UserPasswordAuthenticationToken)를 만들 때 필요한 CustomUserDetails 객체로 반환
        Long lId = Long.parseLong(id);
        Optional<Manager> manager = authManagerRepository.findById(lId);
        Optional<User> user = authUserRepository.findById(lId);
        Optional<Admin> admin = adminRepository.findById(lId);

        if (user.isEmpty() && manager.isEmpty() && admin.isEmpty())
            throw new UsernameNotFoundException(NOT_EXIST_USER);

        CustomUserInfoDto dto;
        if (admin.isPresent()) {
            dto = modelMapper.map(admin, CustomUserInfoDto.class);
        } else if (manager.isPresent()) {
            dto = modelMapper.map(manager, CustomUserInfoDto.class);
        } else {
            dto = modelMapper.map(user, CustomUserInfoDto.class);
        }

        return new CustomUserDetails(dto);
    }
}
