package com.invitation.api.facade;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.invitation.api.dto.HomeTemplateDto;
import com.invitation.api.sql.HomeSQLCreator;
import com.invitation.base.annotation.Facade;
import com.invitation.base.annotation.ReadOnlyTransaction;
import com.invitation.base.exception.LogicException;
import com.invitation.repository.QueryDao;

@Facade
public class HomeFacadeImpl implements HomeFacade {

	private final HomeSQLCreator sqlCreator = new HomeSQLCreator();

	@Autowired
	private QueryDao queryDao;

	@Autowired
	private ObjectMapper mapper;

	@Override
	@ReadOnlyTransaction
	public List<HomeTemplateDto> getTemplateOutStanding() throws LogicException {
		return queryDao.query(sqlCreator.getTemplateOutStanding(), Map.of(), this::toDto);
	}

	private HomeTemplateDto toDto(ResultSet rs, int row) throws SQLException {
		HomeTemplateDto dto = new HomeTemplateDto();
		dto.setId(rs.getLong("id"));
		dto.setCode(rs.getString("code"));
		dto.setName(rs.getString("name"));
		dto.setTagline(rs.getString("tagline"));
		dto.setPoster(rs.getString("poster"));
		dto.setPrice(rs.getBigDecimal("price"));
		dto.setTags((String[]) rs.getArray("tags").getArray());
		dto.setColors((String[]) rs.getArray("colors").getArray());
		dto.setFeatures((String[]) rs.getArray("features").getArray());
		dto.setBadge(rs.getString("badge"));
		dto.setViews(rs.getLong("views"));
		dto.setPublicBaseUrl(rs.getString("public_base_url"));
		dto.setEntryFile(rs.getString("entry_file"));
		String preview = rs.getString("preview");
		try {
			dto.setPreview(preview == null ? null : mapper.readTree(preview));
		} catch (JsonProcessingException e) {
			throw new SQLException("Cột preview không phải JSON hợp lệ", e);
		}
		return dto;
	}
}
