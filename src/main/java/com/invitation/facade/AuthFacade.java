package com.invitation.facade;

import com.invitation.base.exception.LogicException;
import com.invitation.web.request.LoginRequest;
import com.invitation.web.request.RegisterRequest;
import com.invitation.web.response.MeResponse;

public interface AuthFacade {

    /** @throws LogicException ERROR_INVALID_CREDENTIALS, ERROR_USER_LOCKED */
    LoginResult login(LoginRequest request) throws LogicException;

    /** @throws LogicException ERROR_EMAIL_ALREADY_USED */
    Long register(RegisterRequest request) throws LogicException;

    /** @throws LogicException ERROR_DB_NOT_FOUND, ERROR_USER_LOCKED */
    MeResponse me(Long userId) throws LogicException;

    /**
     * Cấp access token mới theo quyền hiện tại, giữ nguyên refresh token.
     * @throws LogicException ERROR_INVALID_REFRESH_TOKEN, ERROR_USER_LOCKED
     */
    String refresh(String token) throws LogicException;

    /** @throws LogicException ERROR_INVALID_REFRESH_TOKEN */
    void logout(String token) throws LogicException;
}
