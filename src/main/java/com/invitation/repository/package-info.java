/**
 * Entity và DAO JDBC cho 22 bảng nghiệp vụ của schema V7.
 *
 * <p>Inject interface DAO vào Business. Facade giữ transaction, đặc biệt khi gọi
 * findByIdForUpdate rồi update hoặc khi ghi nhiều bảng. Các tham số whereClause
 * và orderBy là SQL tin cậy từ mã nguồn, giá trị người dùng đi qua named parameter.</p>
 *
 * <p>Entity đầy đủ bốn cột quy ước kế thừa TableEntityBase. Các bảng còn lại kế thừa
 * JdbcEntityBase và chỉ khai báo cột thực sự tồn tại. RowMapper gán tường minh và
 * clearChanged sau khi đọc. ID tự sinh được gán bởi DAO qua setter package-private.</p>
 *
 * <p>JSONB map vào String, text[] map vào String[], tiền map vào BigDecimal,
 * timestamptz map vào OffsetDateTime, UUID map vào UUID. SchemaDaoBase bind và ép kiểu
 * JSONB/mảng trong SQL. Insert trả ID với bảng identity, trả void với khóa tự cung cấp.</p>
 *
 * <p>Bảng có update_count dùng khóa lạc quan. Update trả entity đọc lại và đồng bộ
 * updateCount/updatedAt vào entity truyền vào. Dùng entity đọc từ DAO trước khi sửa.
 * ID trả về từ insert được dùng để findById và lấy các giá trị DEFAULT từ database.</p>
 *
 * <p>card_daily_stats, order_cards và template_favorites dùng đầy đủ các phần khóa
 * trong findById. Chỉ bảng có deleted_flag mới có deleteLogical. Chỉ liên kết
 * template_favorites có remove để bỏ yêu thích. card_view_events và order_cards
 * không có update tổng quát. card_publications chỉ cho cập nhật is_current,
 * giữ nguyên JSON đã phát hành. Các trigger bất biến của database vẫn áp dụng.</p>
 */
package com.invitation.repository;
