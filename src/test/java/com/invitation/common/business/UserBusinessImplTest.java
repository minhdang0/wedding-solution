package com.invitation.common.business;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.invitation.base.exception.DuplicateException;
import com.invitation.base.exception.LogicException;
import com.invitation.common.constant.MessageIdEnum;
import com.invitation.common.constant.UserRole;
import com.invitation.common.constant.UserStatus;
import com.invitation.repository.UsersDao;
import com.invitation.repository.UsersEntity;

@ExtendWith(MockitoExtension.class)
class UserBusinessImplTest {

    @Mock
    UsersDao usersDao;

    @InjectMocks
    UserBusinessImpl business;

    @Test
    void registerUser_normalizesEmail_andCreatesActiveUser() throws Exception {
        when(usersDao.emailTaken(anyString(), org.mockito.ArgumentMatchers.eq(0L))).thenReturn(false);
        when(usersDao.insert(any())).thenReturn(10L);

        Long id = business.registerUser("  Co.Dau@Example.COM ", "{bcrypt}hash", "Cô Dâu", null);

        assertThat(id).isEqualTo(10L);
        ArgumentCaptor<UsersEntity> captor = ArgumentCaptor.forClass(UsersEntity.class);
        verify(usersDao).insert(captor.capture());
        UsersEntity saved = captor.getValue();
        assertThat(saved.getEmail()).isEqualTo("co.dau@example.com");
        assertThat(saved.getRole()).isEqualTo(UserRole.USER);
        assertThat(saved.getStatus()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    void registerUser_emailAlreadyUsed() throws Exception {
        when(usersDao.emailTaken("a@b.com", 0)).thenReturn(true);

        assertThatThrownBy(() -> business.registerUser("a@b.com", "h", "A", null))
                .isInstanceOf(LogicException.class)
                .extracting(e -> ((LogicException) e).getMessageId())
                .isEqualTo(MessageIdEnum.ERROR_EMAIL_ALREADY_USED);
        verify(usersDao, never()).insert(any());
    }

    @Test
    void registerUser_duplicateRaceCondition_mapsToLogicException() throws Exception {
        when(usersDao.emailTaken(anyString(), org.mockito.ArgumentMatchers.eq(0L))).thenReturn(false);
        when(usersDao.insert(any())).thenThrow(new DuplicateException("users", "a@b.com"));

        assertThatThrownBy(() -> business.registerUser("a@b.com", "h", "A", null))
                .isInstanceOf(LogicException.class)
                .extracting(e -> ((LogicException) e).getMessageId())
                .isEqualTo(MessageIdEnum.ERROR_EMAIL_ALREADY_USED);
    }
}
