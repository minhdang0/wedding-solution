package com.invitation.common.security;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import com.invitation.common.business.JwtBusiness;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Ghi, đọc và xóa cookie HttpOnly chứa access token và refresh token. */
@Component
public class AuthCookies {

    public static final String ACCESS_TOKEN = "accessToken";
    public static final String REFRESH_TOKEN = "refreshToken";

    static final String SAME_SITE = "Strict";

    private static final String ACCESS_PATH = "/api";
    /** Refresh token chỉ gửi tới các API xác thực (refresh, logout). */
    private static final String REFRESH_PATH = "/api/auth";

    private final JwtBusiness jwtBusiness;
    private final boolean secure;

    public AuthCookies(JwtBusiness jwtBusiness, @Value("${app.auth-cookie.secure}") boolean secure) {
        this.jwtBusiness = jwtBusiness;
        this.secure = secure;
    }

    public void writeAccessToken(HttpServletResponse response, String token) {
        add(response, ACCESS_TOKEN, token, ACCESS_PATH, Duration.ofSeconds(jwtBusiness.getExpiresInSeconds()));
    }

    public void writeRefreshToken(HttpServletResponse response, String token) {
        add(response, REFRESH_TOKEN, token, REFRESH_PATH,
                Duration.ofSeconds(jwtBusiness.getRefreshExpiresInSeconds()));
    }

    public void clear(HttpServletResponse response) {
        add(response, ACCESS_TOKEN, "", ACCESS_PATH, Duration.ZERO);
        add(response, REFRESH_TOKEN, "", REFRESH_PATH, Duration.ZERO);
    }

    /** @return null nếu không có cookie */
    public String readAccessToken(HttpServletRequest request) {
        var cookie = WebUtils.getCookie(request, ACCESS_TOKEN);
        return cookie == null || cookie.getValue().isBlank() ? null : cookie.getValue();
    }

    boolean isSecure() {
        return secure;
    }

    private void add(HttpServletResponse response, String name, String value, String path, Duration maxAge) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite(SAME_SITE)
                .path(path)
                .maxAge(maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
