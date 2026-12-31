package com.kuit.baemin.auth;

import com.kuit.baemin.exception.GeneralException;
import com.kuit.baemin.exception.errorcode.ErrorStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {
    private final JwtProvider jwtProvider;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        // CORS 사전 요청 통과
        if (CorsUtils.isPreFlightRequest(request)) {
            return true;
        }

        //HTTP 메서드별 인증 구분
        String method = request.getMethod();
        String uri = request.getRequestURI();

        if ("GET".equals(method) &&
                (uri.startsWith("/reviews/")
                        || uri.startsWith("/restaurants/"))) {
            return true;
        }

        // 1. Authorization 헤더에서 토큰 꺼내기
        String authorization = request.getHeader("Authorization");

        // 2. 토큰 검증 후 회원 ID 꺼내기
        if(authorization == null || !authorization.startsWith("Bearer ")){
            throw new GeneralException(ErrorStatus.UNAUTHORIZED);
        }

        String token = authorization.substring("Bearer ".length());

        Long memberId = jwtProvider.getMemberId(token);

        // 3. request에 회원 ID 저장하기
        request.setAttribute("memberId",memberId);

        return true;
    }
}
