package com.invitation.common.business;
import com.invitation.base.exception.LogicException;

import com.invitation.common.security.LoginUser;

public interface JwtBusiness {

    /** Tạo access token (JWT) cho người dùng đã xác thực. */
    String generateAccessToken(LoginUser user);

    /** Thời hạn token, tính bằng giây. */
    long getExpiresInSeconds();

    /** Thời hạn refresh token, tính bằng giây. */
    long getRefreshExpiresInSeconds();

    String generateRefreshToken(Long id, long version);
    RefreshIdentity parseRefreshToken(String token) throws LogicException;

    record RefreshIdentity(Long userId, long version) {}
}
