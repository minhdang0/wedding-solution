-- Nâng cấp duy nhất DB V6 cài thủ công. DB có Flyway dùng migration tự động.
-- Đăng nhập bằng chủ sở hữu các bảng. Sao lưu trước khi chạy.
BEGIN;
SET LOCAL search_path = public;
SET LOCAL lock_timeout = '5s';
DO $check$
BEGIN
    IF to_regclass('public.flyway_schema_history') IS NOT NULL
       OR to_regclass('public.order_cards') IS NULL
       OR to_regclass('public.v_public_card') IS NULL
       OR NOT EXISTS (SELECT 1 FROM information_schema.columns
           WHERE table_schema='public' AND table_name='cards' AND column_name='data' AND data_type='jsonb')
    THEN RAISE EXCEPTION 'Chỉ chạy với schema V6 thủ công chưa có lịch sử Flyway.';
    END IF;
END
$check$;
-- Đổi tên tại chỗ để giữ toàn bộ JSONB, khóa và dữ liệu đã xuất bản.
ALTER TABLE cards RENAME COLUMN data TO wedding_data;
ALTER TABLE cards RENAME CONSTRAINT ck_cards_data_object TO ck_cards_wedding_data_object;
COMMENT ON COLUMN cards.wedding_data IS
    'JSON gốc của từng thiệp theo template_version_id. JDBC ghi CAST(:weddingData AS jsonb), đọc getString("wedding_data").';
COMMENT ON COLUMN card_publications.data_snapshot IS
    'Bản sao cards.wedding_data khi xuất bản. Chỉ phục vụ phiên bản công khai qua v_public_card.';

-- Chỉ bản nháp chưa từng phát hành mới có thể chưa chọn tên miền.
ALTER TABLE cards
    ALTER COLUMN subdomain DROP NOT NULL,
    ADD CONSTRAINT ck_cards_require_subdomain CHECK (
        subdomain IS NOT NULL OR (status = 'DRAFT' AND published_at IS NULL)
    );

-- Khách có thể gửi yêu cầu kèm cấu hình trước khi có tài khoản.
ALTER TABLE order_requests
    ADD COLUMN user_id bigint REFERENCES users(id),
    ADD COLUMN template_version_id bigint,
    ADD COLUMN draft_data jsonb,
    ADD COLUMN requested_subdomain varchar(63),
    ADD CONSTRAINT fk_request_template_version FOREIGN KEY (template_id, template_version_id)
        REFERENCES template_versions(template_id, id),
    ADD CONSTRAINT ck_request_draft CHECK (
        draft_data IS NULL OR (jsonb_typeof(draft_data) = 'object' AND template_version_id IS NOT NULL)
    ),
    ADD CONSTRAINT ck_request_subdomain CHECK (
        length(requested_subdomain) BETWEEN 3 AND 63
        AND requested_subdomain ~ '^[a-z0-9]+(-[a-z0-9]+)*$'
    );
COMMENT ON COLUMN order_requests.requested_subdomain IS
    'Tên đề xuất, chưa giữ chỗ. Chỉ cards.subdomain xác nhận quyền sử dụng.';
CREATE INDEX ix_requests_user ON order_requests(user_id) WHERE user_id IS NOT NULL;

COMMIT;
SELECT column_name, data_type FROM information_schema.columns
WHERE table_schema='public' AND table_name='cards' AND column_name='wedding_data';
