package com.invitation.facade;

import com.invitation.web.response.MeResponse;

/** Kết quả đăng nhập dùng nội bộ. Token chỉ được ghi vào cookie HttpOnly, không đưa vào response body. */
public record LoginResult(String accessToken, String refreshToken, MeResponse user) {

    /** Không in token ra log. */
    @Override
    public String toString() {
        return "LoginResult[user=" + user.getId() + "]";
    }
}
