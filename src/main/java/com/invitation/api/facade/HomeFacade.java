package com.invitation.api.facade;

import java.util.List;

import com.invitation.api.dto.HomeTemplateDto;
import com.invitation.base.exception.LogicException;

public  interface HomeFacade {
	List<HomeTemplateDto> getTemplateOutStanding() throws LogicException; 
}
