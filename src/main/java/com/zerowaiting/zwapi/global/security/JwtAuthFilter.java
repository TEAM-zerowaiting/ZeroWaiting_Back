package com.zerowaiting.zwapi.global.security;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.util.AntPathMatcher;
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
        String authorizationHeader = request.getHeader("Authorization");
// 예외를 응답으로 내보내기 직전에 아래 로그를 추가해 보세요.
        System.out.println("🚨 찔러본 불청객 주소: " + request.getRequestURI() + " / IP: " + request.getRemoteAddr());

        // JWT가 헤더에 있는 경우
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);

            try {
                if (jwtUtil.validateToken(token)) {
                    Long id = jwtUtil.getUserId(token);
                    UserDetails userDetails = customUserDetailsService.loadUserByUsername(id.toString());
                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(auth);
                } else {
                    // 토큰은 있는데 validateToken이 false → 즉시 401
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
                    return; // ← 필터 체인 중단
                }
            } catch (Exception e) {
                logger.info("토큰이 유효하지 않습니다.");
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
                return; // ← 필터 체인 중단
            }
        }
        filterChain.doFilter(request, response);
    }
}

