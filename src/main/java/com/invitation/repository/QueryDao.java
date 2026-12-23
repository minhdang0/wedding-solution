package com.invitation.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;

/**
 * Truy vấn đọc dùng chung cho DTO, báo cáo và SELECT JOIN.
 * SQL phải đến từ SQLCreator hoặc hằng số trong mã nguồn.
 * Giá trị request được bind qua params, không nối trực tiếp vào SQL.
 * Transaction được quản lý tại Facade. Lỗi SQL/kết nối giữ nguyên DataAccessException.
 */
public interface QueryDao {
    /** Tự map SQL alias/snake_case sang thuộc tính DTO. params có thể null. */
    <T> List<T> queryForList(String sql, Map<String, ?> params, Class<T> dtoType);

    /** Không có dữ liệu trả danh sách rỗng. */
    <T> List<T> query(String sql, Map<String, ?> params, RowMapper<T> mapper);

    /** Không có dòng trả Optional.empty. Nhiều hơn một dòng là lỗi sai số lượng kết quả. */
    <T> Optional<T> queryOne(String sql, Map<String, ?> params, RowMapper<T> mapper);

    /** Chính xác một dòng và một cột. SQL NULL trả null. Hỗ trợ SELECT EXISTS và COUNT. */
    <T> T queryForScalar(String sql, Map<String, ?> params, Class<T> requiredType);

    /** Truy vấn động theo cột khi chưa cần DTO. Danh sách rỗng nếu không có dòng. */
    List<Map<String, Object>> queryForList(String sql, Map<String, ?> params);
}
