package com.invitation.api.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.invitation.api.dto.HomeTemplateDto;
import com.invitation.api.facade.HomeFacade;
import com.invitation.base.exception.LogicException;
import com.invitation.common.api.ApiResponse;

@RestController
@RequestMapping("/api/home")
public class HomeController {
	@Autowired
	private  HomeFacade facade;
	
	@GetMapping("/templates")
	public ApiResponse<List<HomeTemplateDto>> getTemplatesOutStanding () throws LogicException {
		List<HomeTemplateDto> templates = facade.getTemplateOutStanding();
		return ApiResponse.ok(templates);
	}
	
}
