package com.invitation.web.response;

import com.invitation.repository.UsersEntity;
import lombok.Getter;

@Getter
public class UserDetail {
    private final MeResponse user;
    private final int updateCount;

    public UserDetail(UsersEntity entity) {
        user = MeResponse.from(entity);
        updateCount = entity.getUpdateCount();
    }
}
