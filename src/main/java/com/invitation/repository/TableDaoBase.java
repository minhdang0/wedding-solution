package com.invitation.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.util.Assert;

import com.invitation.base.exception.DuplicateException;
import com.invitation.base.exception.LockFailureException;
import com.invitation.base.exception.NotFoundException;

/**
 * DAO nền cho bảng có khóa chính BIGINT đơn và 4 cột quy ước (tương đương TableDaoBase của DTS).
 *
 * Quy ước được ép ở đây, Business không phải nhớ:
 *  - Mọi SELECT tự lọc deleted_flag = FALSE.
 *  - UPDATE / xóa mềm có khóa lạc quan ngay trong WHERE (update_count = :expected),
 *    tự tăng update_count và đặt updated_at = now(). created_at do DEFAULT của DB.
 *  - Tên cột chỉ lấy từ whitelist; whereClause/orderBy phải là hằng số từ SQLCreator,
 *    TUYỆT ĐỐI không nối input người dùng (giá trị luôn đi qua named parameter).
 *  - Không có delete vật lý / deleteAll: dữ liệu nghiệp vụ chỉ xóa mềm.
 *
 * Bảng không theo quy ước (card_publications, card_view_events, orders, payments) viết DAO riêng.
 */
abstract class TableDaoBase<E extends TableEntityBase> {

    protected final NamedParameterJdbcTemplate jdbc;

    private final String table;
    private final String pkColumn;
    private final Set<String> insertableColumns;
    private final Set<String> updatableColumns;
    private final RowMapper<E> rowMapper;

    protected TableDaoBase(NamedParameterJdbcTemplate jdbc, String table, String pkColumn,
            Set<String> insertableColumns, Set<String> updatableColumns, RowMapper<E> rowMapper) {
        this.jdbc = jdbc;
        this.table = table;
        this.pkColumn = pkColumn;
        this.insertableColumns = Set.copyOf(insertableColumns);
        this.updatableColumns = Set.copyOf(updatableColumns);
        this.rowMapper = rowMapper;
    }

    /** Lấy giá trị khóa chính của entity. */
    protected abstract Long getPrimaryKey(E entity);

    // ------------------------------------------------------------------ SELECT

    public E findById(Long id) throws NotFoundException {
        Assert.notNull(id, "id is required");
        List<E> list = jdbc.query(
                "SELECT * FROM " + table + " WHERE " + pkColumn + " = :id AND deleted_flag = FALSE",
                new MapSqlParameterSource("id", id), rowMapper);
        if (list.isEmpty()) {
            throw new NotFoundException(table, id);
        }
        return list.get(0);
    }

    /**
     * Khóa dòng (SELECT ... FOR UPDATE) rồi so update_count client gửi lên.
     * DTS chạy 2 câu SELECT; ở đây 1 câu là đủ vì khóa theo id rồi so sánh trong Java.
     */
    public E findByIdForUpdate(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        Assert.notNull(id, "id is required");
        List<E> list = jdbc.query(
                "SELECT * FROM " + table + " WHERE " + pkColumn + " = :id AND deleted_flag = FALSE FOR UPDATE",
                new MapSqlParameterSource("id", id), rowMapper);
        if (list.isEmpty()) {
            throw new NotFoundException(table, id);
        }
        E entity = list.get(0);
        if (entity.getUpdateCount() != expectedUpdateCount) {
            throw new LockFailureException(table, id);
        }
        return entity;
    }

    public List<E> query(String whereClause, Map<String, ?> params) {
        return query(whereClause, null, params);
    }

    public List<E> query(String whereClause, String orderByClause, Map<String, ?> params) {
        Assert.hasText(whereClause, "whereClause is required");
        String sql = "SELECT * FROM " + table + " WHERE deleted_flag = FALSE AND (" + whereClause + ")"
                + (orderByClause == null ? "" : " ORDER BY " + orderByClause);
        return jdbc.query(sql, params, rowMapper);
    }

    public int count(String whereClause, Map<String, ?> params) {
        Assert.hasText(whereClause, "whereClause is required");
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM " + table + " WHERE deleted_flag = FALSE AND (" + whereClause + ")",
                params, Integer.class);
        return n == null ? 0 : n;
    }

    // ------------------------------------------------------------------ INSERT

    /** Chỉ INSERT các cột đã gọi setter; cột còn lại lấy DEFAULT của DB. Trả về khóa chính mới. */
    public Long insert(E entity) throws DuplicateException {
        Map<String, Object> values = entity.getChangedValues();
        Assert.state(!values.isEmpty(), "nothing to insert");
        checkWhitelist(values.keySet(), insertableColumns, "insert");

        String columns = String.join(", ", values.keySet());
        String placeholders = values.keySet().stream().map(c -> ":" + c).collect(Collectors.joining(", "));
        String sql = "INSERT INTO " + table + " (" + columns + ") VALUES (" + placeholders + ")";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        try {
            jdbc.update(sql, new MapSqlParameterSource(values), keyHolder, new String[] { pkColumn });
        } catch (DuplicateKeyException e) {
            throw new DuplicateException(table, e);
        }
        entity.clearChanged();
        // DTS ép (Long) trực tiếp -> ClassCastException nếu cột là INTEGER. Dùng longValue() cho an toàn.
        return Objects.requireNonNull(keyHolder.getKey(), "no generated key").longValue();
    }

    // ------------------------------------------------------------------ UPDATE

    /**
     * Ghi các cột đã thay đổi của entity (thường là entity lấy từ findByIdForUpdate).
     * Sau khi thành công, entity được cập nhật update_count/updated_at mới để trả về client.
     */
    public void update(E entity) throws NotFoundException, LockFailureException, DuplicateException {
        Long id = getPrimaryKey(entity);
        Integer expected = entity.getUpdateCount();
        Assert.notNull(id, "primary key is required");
        Assert.notNull(expected, "update_count is required");

        Map<String, Object> values = entity.getChangedValues();
        if (values.isEmpty()) {
            return;
        }
        checkWhitelist(values.keySet(), updatableColumns, "update");

        String setClause = values.keySet().stream().map(c -> c + " = :" + c).collect(Collectors.joining(", "));
        String sql = "UPDATE " + table + " SET " + setClause + ", update_count = update_count + 1, updated_at = now()"
                + " WHERE " + pkColumn + " = :_id AND update_count = :_expected AND deleted_flag = FALSE"
                + " RETURNING update_count, updated_at";
        MapSqlParameterSource params = new MapSqlParameterSource(values)
                .addValue("_id", id)
                .addValue("_expected", expected);

        List<Object[]> result;
        try {
            result = jdbc.query(sql, params, TableDaoBase::mapVersion);
        } catch (DuplicateKeyException e) {
            throw new DuplicateException(table, e);
        }
        if (result.isEmpty()) {
            throwNotFoundOrLockFailure(id);
        }
        entity.setUpdateCount((Integer) result.get(0)[0]);
        entity.setUpdatedAt((OffsetDateTime) result.get(0)[1]);
        entity.clearChanged();
    }

    /** Xóa mềm có khóa lạc quan. */
    public void deleteLogical(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException {
        int rows = jdbc.update("UPDATE " + table
                + " SET deleted_flag = TRUE, update_count = update_count + 1, updated_at = now()"
                + " WHERE " + pkColumn + " = :id AND update_count = :expected AND deleted_flag = FALSE",
                new MapSqlParameterSource("id", id).addValue("expected", expectedUpdateCount));
        if (rows == 0) {
            throwNotFoundOrLockFailure(id);
        }
    }

    /**
     * Khôi phục bản ghi đã xóa mềm. Khác DTS: có kiểm tra update_count.
     * Có thể ném DuplicateException nếu unique index partial (vd email) đã bị bản ghi khác chiếm.
     */
    public void restore(Long id, int expectedUpdateCount) throws NotFoundException, LockFailureException, DuplicateException {
        int rows;
        try {
            rows = jdbc.update("UPDATE " + table
                    + " SET deleted_flag = FALSE, update_count = update_count + 1, updated_at = now()"
                    + " WHERE " + pkColumn + " = :id AND update_count = :expected AND deleted_flag = TRUE",
                    new MapSqlParameterSource("id", id).addValue("expected", expectedUpdateCount));
        } catch (DuplicateKeyException e) {
            throw new DuplicateException(table, e);
        }
        if (rows == 0) {
            List<Integer> found = jdbc.queryForList(
                    "SELECT update_count FROM " + table + " WHERE " + pkColumn + " = :id AND deleted_flag = TRUE",
                    new MapSqlParameterSource("id", id), Integer.class);
            if (found.isEmpty()) {
                throw new NotFoundException(table, id);
            }
            throw new LockFailureException(table, id);
        }
    }

    // ------------------------------------------------------------------ helpers

    /** Lớp con gọi trong RowMapper để gán 4 cột quy ước. */
    protected static void mapConventionColumns(ResultSet rs, TableEntityBase entity) throws SQLException {
        entity.setCreatedAt(rs.getObject("created_at", OffsetDateTime.class));
        entity.setUpdatedAt(rs.getObject("updated_at", OffsetDateTime.class));
        entity.setDeletedFlag(rs.getBoolean("deleted_flag"));
        entity.setUpdateCount(rs.getInt("update_count"));
    }

    private static Object[] mapVersion(ResultSet rs, int rowNum) throws SQLException {
        return new Object[] { rs.getInt("update_count"), rs.getObject("updated_at", OffsetDateTime.class) };
    }

    /** UPDATE không trúng dòng nào: phân biệt "không tồn tại" và "đã bị người khác sửa". */
    private void throwNotFoundOrLockFailure(Long id) throws NotFoundException, LockFailureException {
        List<Integer> found = jdbc.queryForList(
                "SELECT update_count FROM " + table + " WHERE " + pkColumn + " = :id AND deleted_flag = FALSE",
                new MapSqlParameterSource("id", id), Integer.class);
        if (found.isEmpty()) {
            throw new NotFoundException(table, id);
        }
        throw new LockFailureException(table, id);
    }

    private void checkWhitelist(Set<String> columns, Set<String> allowed, String op) {
        for (String c : columns) {
            Assert.state(allowed.contains(c), () -> "column " + c + " is not allowed to " + op + " on " + table);
        }
    }
}
