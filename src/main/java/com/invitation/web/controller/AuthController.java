package com.invitation.web.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.invitation.base.exception.LogicException;
import com.invitation.common.api.ApiResponse;
import com.invitation.common.security.AuthCookies;
import com.invitation.facade.AuthFacade;
import com.invitation.facade.LoginResult;
import com.invitation.web.request.LoginRequest;
import com.invitation.web.request.RegisterRequest;
import com.invitation.web.response.IdResponse;
import com.invitation.web.response.MeResponse;

import io.swagger.v3.oas.annotations.Parameter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

/**
 *  Token chỉ nằm trong cookie HttpOnly, không trả trong response body.
 *
 *  GET  /api/auth/csrf     : lấy CSRF token (không cần đăng nhập)
 *  POST /api/auth/login    : đặt cookie accessToken, refreshToken và trả thông tin người dùng
 *  POST /api/auth/refresh  : đọc cookie refreshToken, đặt cookie accessToken mới
 *  POST /api/auth/logout   : thu hồi refresh token và xóa cookie
 *  POST /api/auth/register : tạo USER (ADMIN)
 *  GET  /api/auth/me       : thông tin người đang đăng nhập
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthFacade authFacade;
    private final AuthCookies authCookies;

    public AuthController(AuthFacade authFacade, AuthCookies authCookies) {
        this.authFacade = authFacade;
        this.authCookies = authCookies;
    }

    @PostMapping("/login")
    public MeResponse login(@Valid @RequestBody LoginRequest request, HttpServletResponse response)
            throws LogicException {
        LoginResult result = authFacade.login(request);
        authCookies.writeAccessToken(response, result.accessToken());
        authCookies.writeRefreshToken(response, result.refreshToken());
        return result.user();
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public IdResponse register(@Valid @RequestBody RegisterRequest request) throws LogicException {
        return new IdResponse(authFacade.register(request));
    }

    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal Jwt jwt) throws LogicException {
        return authFacade.me(Long.valueOf(jwt.getSubject()));
    }

    @PostMapping("/refresh")
    public ApiResponse<Void> refresh(
            @CookieValue(name = AuthCookies.REFRESH_TOKEN, required = false) String refreshToken,
            HttpServletResponse response) throws LogicException {
        authCookies.writeAccessToken(response, authFacade.refresh(refreshToken));
        return ApiResponse.ok(null);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(
            @CookieValue(name = AuthCookies.REFRESH_TOKEN, required = false) String refreshToken,
            HttpServletResponse response) {
        authCookies.clear(response);
        try {
            authFacade.logout(refreshToken);
        } catch (LogicException e) {
            // Refresh token thiếu, hết hạn hoặc đã thu hồi: coi như đăng xuất xong.
        }
        return ApiResponse.ok(null);
    }

    /** Đọc token để Spring Security ghi cookie XSRF-TOKEN. */
    @GetMapping("/csrf")
    public CsrfResponse csrf(@Parameter(hidden = true) CsrfToken csrfToken) {
        return new CsrfResponse(csrfToken.getToken(), csrfToken.getHeaderName());
    }

    public record CsrfResponse(String token, String headerName) {}
}
