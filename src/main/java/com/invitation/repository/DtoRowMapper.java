package com.invitation.repository;

import java.beans.PropertyDescriptor;
import java.sql.ResultSet;
import java.sql.SQLException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.BeanPropertyRowMapper;

/** DTO cần constructor không tham số và setter. Nhãn cột/snake_case khớp thuộc tính. */
final class DtoRowMapper<T> extends BeanPropertyRowMapper<T> {
    private final ObjectMapper objectMapper;

    DtoRowMapper(Class<T> dtoType, ObjectMapper objectMapper) {
        super(dtoType);
        this.objectMapper = objectMapper;
    }

    @Override
    protected Object getColumnValue(ResultSet rs, int index, PropertyDescriptor property) throws SQLException {
        if (JsonNode.class.isAssignableFrom(property.getPropertyType())) {
            String json = rs.getString(index);
            if (json == null) return null;
            try {
                return objectMapper.readTree(json);
            } catch (JsonProcessingException e) {
                throw new SQLException("Invalid JSON for DTO property " + property.getName(), e);
            }
        }
        if (property.getPropertyType() == String[].class) {
            var array = rs.getArray(index);
            if (array == null) return null;
            try {
                return (String[]) array.getArray();
            } finally {
                array.free();
            }
        }
        return super.getColumnValue(rs, index, property);
    }
}
