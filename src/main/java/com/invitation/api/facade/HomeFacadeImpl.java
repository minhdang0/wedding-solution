package com.invitation.api.facade;

import java.util.List;
import com.invitation.api.dto.HomeTemplateDto;
import com.invitation.api.sql.HomeSQLCreator;
import com.invitation.base.annotation.Facade;
import com.invitation.base.annotation.ReadOnlyTransaction;
import com.invitation.base.exception.LogicException;
import com.invitation.repository.QueryDao;

@Facade
public class HomeFacadeImpl implements HomeFacade {
    private final QueryDao queryDao;
    private final HomeSQLCreator sqlCreator = new HomeSQLCreator();

    public HomeFacadeImpl(QueryDao queryDao) {
        this.queryDao = queryDao;
    }

    @Override
    @ReadOnlyTransaction
    public List<HomeTemplateDto> getTemplateOutStanding() throws LogicException {
        String sql = sqlCreator.getTemplateOutStanding();
        return queryDao.queryForList(sql, null, HomeTemplateDto.class);
    }
}
