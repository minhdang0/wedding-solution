package com.invitation.facade;

import java.util.Locale;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;

import com.invitation.base.annotation.Facade;
import com.invitation.base.annotation.ReadOnlyTransaction;
import com.invitation.base.exception.LogicException;
import com.invitation.common.business.JwtBusiness;
import com.invitation.common.business.UserBusiness;
import com.invitation.common.constant.MessageIdEnum;
import com.invitation.common.constant.UserStatus;
import com.invitation.common.security.LoginUser;
import com.invitation.repository.UsersEntity;
import com.invitation.web.request.LoginRequest;
import com.invitation.web.request.RegisterRequest;
import com.invitation.web.response.MeResponse;

@Facade
public class AuthFacadeImpl implements AuthFacade {

    private final UserBusiness userBusiness;
    private final JwtBusiness jwtBusiness;
    private final PasswordEncoder passwordEncoder;

    private final String dummyHash;

    public AuthFacadeImpl(UserBusiness userBusiness, JwtBusiness jwtBusiness, PasswordEncoder passwordEncoder) {
        this.userBusiness = userBusiness;
        this.jwtBusiness = jwtBusiness;
        this.passwordEncoder = passwordEncoder;
        this.dummyHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Override
    @ReadOnlyTransaction
    public LoginResult login(LoginRequest request) throws LogicException {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        UsersEntity user = userBusiness.findUserByEmail(email);

        boolean hasPassword = user != null && user.getPasswordHash() != null;
        boolean passwordOk = passwordEncoder.matches(request.getPassword(),
                hasPassword ? user.getPasswordHash() : dummyHash);

        if (!hasPassword || !passwordOk) {
            throw new LogicException(MessageIdEnum.ERROR_INVALID_CREDENTIALS);
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new LogicException(MessageIdEnum.ERROR_USER_LOCKED);
        }

        return new LoginResult(accessToken(user),
                jwtBusiness.generateRefreshToken(user.getId(), user.getTokenVersion()), MeResponse.from(user));
    }

    @Override
    @ReadOnlyTransaction
    public String refresh(String token) throws LogicException {
        var identity = jwtBusiness.parseRefreshToken(token);
        return accessToken(userBusiness.refreshUser(identity.userId(), identity.version()));
    }

    @Override
    public void logout(String token) throws LogicException {
        var identity = jwtBusiness.parseRefreshToken(token);
        userBusiness.revoke(identity.userId(), identity.version());
    }

    private String accessToken(UsersEntity user) {
        LoginUser loginUser = new LoginUser(user.getId(), user.getEmail(), user.getFullName(), user.getRole());
        return jwtBusiness.generateAccessToken(loginUser);
    }

    @Override
    public Long register(RegisterRequest request) throws LogicException {
        return userBusiness.registerUser(request.getEmail(), passwordEncoder.encode(request.getPassword()),
                request.getFullName().trim(), blankToNull(request.getPhone()));
    }

    /** Token còn hạn nhưng tài khoản đã bị khóa sau khi cấp token thì cũng chặn. */
    @Override
    @ReadOnlyTransaction
    public MeResponse me(Long userId) throws LogicException {
        UsersEntity user = userBusiness.getUserById(userId);
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new LogicException(MessageIdEnum.ERROR_USER_LOCKED);
        }
        return MeResponse.from(user);
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
