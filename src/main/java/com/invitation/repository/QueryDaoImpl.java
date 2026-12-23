package com.invitation.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.Assert;
import com.fasterxml.jackson.databind.ObjectMapper;

@Repository
public class QueryDaoImpl implements QueryDao {
    private final NamedParameterJdbcTemplate jdbc;

    private final ObjectMapper objectMapper;

    public QueryDaoImpl(NamedParameterJdbcTemplate jdbc, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.jdbc = jdbc;
    }

    @Override
    public <T> List<T> queryForList(String sql, Map<String, ?> params, Class<T> dtoType) {
        Assert.notNull(dtoType, "DTO type is required");
        return query(sql, params, new DtoRowMapper<>(dtoType, objectMapper));
    }

    @Override
    public <T> List<T> query(String sql, Map<String, ?> params, RowMapper<T> mapper) {
        validate(sql, params);
        Assert.notNull(mapper, "RowMapper is required");
        return jdbc.query(sql, parameters(params), mapper);
    }

    @Override
    public <T> Optional<T> queryOne(String sql, Map<String, ?> params, RowMapper<T> mapper) {
        return DataAccessUtils.optionalResult(query(sql, params, mapper));
    }

    @Override
    public <T> T queryForScalar(String sql, Map<String, ?> params, Class<T> requiredType) {
        validate(sql, params);
        Assert.notNull(requiredType, "Scalar type is required");
        return jdbc.queryForObject(sql, parameters(params), requiredType);
    }

    @Override
    public List<Map<String, Object>> queryForList(String sql, Map<String, ?> params) {
        validate(sql, params);
        return jdbc.queryForList(sql, parameters(params));
    }

    private static void validate(String sql, Map<String, ?> params) {
        Assert.hasText(sql, "SQL is required");

    }
    private static Map<String, ?> parameters(Map<String, ?> params) {
        return params == null ? Map.of() : params;
    }
}
