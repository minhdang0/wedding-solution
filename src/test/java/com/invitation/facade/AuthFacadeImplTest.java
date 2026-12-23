package com.invitation.facade;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.invitation.base.exception.LogicException;
import com.invitation.common.business.JwtBusiness;
import com.invitation.common.business.UserBusiness;
import com.invitation.common.constant.MessageIdEnum;
import com.invitation.common.constant.UserRole;
import com.invitation.common.constant.UserStatus;
import com.invitation.repository.UsersEntity;
import com.invitation.web.request.LoginRequest;

@ExtendWith(MockitoExtension.class)
class AuthFacadeImplTest {

    @Mock
    UserBusiness userBusiness;

    @Mock
    JwtBusiness jwtBusiness;

    PasswordEncoder passwordEncoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();

    AuthFacadeImpl facade;

    @BeforeEach
    void setUp() {
        facade = new AuthFacadeImpl(userBusiness, jwtBusiness, passwordEncoder);
    }

    private UsersEntity user(UserStatus status) {
        UsersEntity u = new UsersEntity();
        u.setEmail("admin@example.com");
        u.setPasswordHash(passwordEncoder.encode("Admin@123456"));
        u.setFullName("Admin");
        u.setRole(UserRole.ADMIN);
        u.setStatus(status);
        return u;
    }

    @Test
    void login_success_returnsTokensAndUser() throws Exception {
        when(userBusiness.findUserByEmail("admin@example.com")).thenReturn(user(UserStatus.ACTIVE));
        when(jwtBusiness.generateAccessToken(any())).thenReturn("jwt");
        when(jwtBusiness.generateRefreshToken(any(), anyLong())).thenReturn("refresh");

        LoginResult res = facade.login(new LoginRequest(" Admin@Example.com ", "Admin@123456"));

        assertThat(res.accessToken()).isEqualTo("jwt");
        assertThat(res.refreshToken()).isEqualTo("refresh");
        assertThat(res.user().getEmail()).isEqualTo("admin@example.com");
    }

    @Test
    void login_wrongPassword() {
        when(userBusiness.findUserByEmail("admin@example.com")).thenReturn(user(UserStatus.ACTIVE));

        assertThatThrownBy(() -> facade.login(new LoginRequest("admin@example.com", "wrong")))
                .isInstanceOf(LogicException.class)
                .extracting(e -> ((LogicException) e).getMessageId())
                .isEqualTo(MessageIdEnum.ERROR_INVALID_CREDENTIALS);
        verify(jwtBusiness, never()).generateAccessToken(any());
    }

    @Test
    void login_unknownEmail_sameErrorAsWrongPassword() {
        when(userBusiness.findUserByEmail("nobody@example.com")).thenReturn(null);

        assertThatThrownBy(() -> facade.login(new LoginRequest("nobody@example.com", "whatever")))
                .isInstanceOf(LogicException.class)
                .extracting(e -> ((LogicException) e).getMessageId())
                .isEqualTo(MessageIdEnum.ERROR_INVALID_CREDENTIALS);
    }

    @Test
    void login_lockedUser() {
        when(userBusiness.findUserByEmail("admin@example.com")).thenReturn(user(UserStatus.LOCKED));

        assertThatThrownBy(() -> facade.login(new LoginRequest("admin@example.com", "Admin@123456")))
                .isInstanceOf(LogicException.class)
                .extracting(e -> ((LogicException) e).getMessageId())
                .isEqualTo(MessageIdEnum.ERROR_USER_LOCKED);
    }
}
