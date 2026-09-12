package com.zerowaiting.zwapi.global.security;


import com.zerowaiting.zwapi.global.enums.RoleType;
import com.zerowaiting.zwapi.global.security.dto.CustomUserInfoDto;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter { // -> 한 번만 체크

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtUtil jwtUtil;

    @Override
    /**
     * JWT 토큰 검증 필터 수행
     */
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        if (HttpMethod.OPTIONS.name().equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            filterChain.doFilter(request, response);
            return;
        }

        String authorizationHeader = request.getHeader("Authorization");
        System.out.println("🚨 찔러본 불청객 주소: " + request.getRequestURI() + " / IP: " + request.getRemoteAddr());

        // JWT가 헤더에 있는 경우
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);

            try {
                if (jwtUtil.validateToken(token)) {
                    Long id = jwtUtil.getUserId(token);
                    String role = jwtUtil.getRole(token);  // 토큰에서 직접 꺼냄

                    CustomUserInfoDto dto = CustomUserInfoDto.builder()
                            .id(id)
                            .role(RoleType.fromCode(role))  // 토큰의 role 사용
                            .build();

                    UserDetails userDetails = new CustomUserDetails(dto);
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    // 토큰은 있는데 validateToken이 false 즉시 401
                    setErrorResponse(response);
                    return; // 필터 체인 중단
                }
            } catch (Exception e) {
                logger.info("토큰이 유효하지 않습니다.");
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
                return; // 필터 체인 중단
            }
        }
        filterChain.doFilter(request, response);
    }

    private void setErrorResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\": \"Unauthorized\", \"message\": \"" + "Invalid token" + "\"}");
    }
}

