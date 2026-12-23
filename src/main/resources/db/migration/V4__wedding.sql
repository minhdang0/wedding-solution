-- =====================================================================
-- WEDDING CARD ONLINE - SCHEMA v4 (PostgreSQL 15+)  | Kiến trúc A
--   * Mỗi template version = 1 bộ HTML/CSS/JS/asset trên Object Storage/CDN (bất biến).
--   * Mỗi thiệp (cards) chỉ lưu DATA (JSONB), không nhân bản source.
--   * Khách mời chỉ xem card_publications (snapshot), không xem bản nháp cards.data.
--
-- QUY ƯỚC
--   * Bảng nghiệp vụ có updated_at, deleted_flag, update_count (= @Version Hibernate, KHÔNG dùng trigger).
--     Native SQL/upsert phải tự "update_count = update_count + 1".
--   * Ngoại lệ có chủ đích:
--       card_view_events  : log chỉ INSERT, không có 3 cột.
--       card_publications : snapshot bất biến (chỉ is_current đổi được), không có 3 cột.
--       orders, payments  : dữ liệu tài chính, KHÔNG soft delete (có updated_at, update_count).
--   * Soft delete không tự áp vào JOIN/native SQL: phải lọc deleted_flag từng bảng.
--     Xóa user: service xóa mềm cards của user, thu hồi deployments; orders/payments giữ nguyên.
--   * Doanh thu (v_paid_orders) chỉ lọc trên orders; tiền đã thu vẫn tính dù user/thiệp đã xóa.
--   * Hạn dùng: NGUỒN CHÍNH là deployments.expires_at (cards không còn cột expires_at).
--   * Dùng Flyway: file này không có BEGIN/COMMIT (Flyway tự bọc transaction).
--   * URL thiệp: https://{subdomain}.thiepcuoi.com  (wildcard DNS + wildcard SSL, mọi thiệp dùng chung 1 backend).
--     Trang quản lý chạy ở host riêng (vd app.thiepcuoi.com). Cookie đăng nhập là host-only:
--     KHÔNG đặt Domain=.thiepcuoi.com, để trang thiệp (chứa dữ liệu người dùng) không đọc/gửi được cookie quản lý.
--     custom_domain đã bỏ ở MVP; khi cần sẽ thêm bảng card_domains riêng.
--   * subdomain là duy nhất TOÀN CỤC (kể cả thiệp đã xóa mềm) và không đổi được sau khi đã xuất bản,
--     để link đã gửi cho khách không bao giờ trỏ sang thiệp của người khác.
-- =====================================================================

-- 1. USERS -------------------------------------------------------------
CREATE TABLE users (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email           VARCHAR(255) NOT NULL,
    password_hash   VARCHAR(255),
    full_name       VARCHAR(150),
    phone           VARCHAR(20),
    role            VARCHAR(20) NOT NULL DEFAULT 'USER',
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag    BOOLEAN NOT NULL DEFAULT FALSE,
    update_count    INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT ck_users_role   CHECK (role   IN ('USER','ADMIN','DESIGNER')),
    CONSTRAINT ck_users_status CHECK (status IN ('ACTIVE','LOCKED'))
);
CREATE UNIQUE INDEX uq_users_email_active ON users (lower(email)) WHERE deleted_flag = FALSE;

-- 2. TEMPLATES (danh mục mẫu, không chứa HTML/CSS/JS) --------------------
CREATE TABLE templates (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code                VARCHAR(50)  NOT NULL,
    name                VARCHAR(150) NOT NULL,
    description         TEXT,
    category            VARCHAR(50),
    thumbnail_url       TEXT,
    base_price          NUMERIC(12,0) NOT NULL DEFAULT 0,
    current_version_id  BIGINT,                     -- FK composite thêm sau; trigger bắt buộc version READY
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag        BOOLEAN NOT NULL DEFAULT FALSE,
    update_count        INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT ck_templates_price  CHECK (base_price >= 0),
    CONSTRAINT ck_templates_status CHECK (status IN ('DRAFT','ACTIVE','HIDDEN'))
);
CREATE UNIQUE INDEX uq_templates_code_active ON templates(code) WHERE deleted_flag = FALSE;

-- 3. TEMPLATE_VERSIONS (mỗi lần upload zip = 1 version; READY/RETIRED là bất biến) ----
CREATE TABLE template_versions (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    template_id         BIGINT NOT NULL REFERENCES templates(id),
    version_no          INTEGER NOT NULL,
    version_label       VARCHAR(30),
    storage_prefix      TEXT NOT NULL,              -- templates/rose-gold/v3/
    public_base_url     TEXT NOT NULL,              -- https://cdn.xxx/templates/rose-gold/v3/
    entry_file          VARCHAR(200) NOT NULL DEFAULT 'index.html',
    manifest            JSONB NOT NULL DEFAULT '{}'::jsonb,
    data_schema         JSONB NOT NULL DEFAULT '{}'::jsonb,
    default_data        JSONB NOT NULL DEFAULT '{}'::jsonb,   -- data mẫu (đã bỏ key _demo)
    demo_comments       JSONB,                                -- lời chúc giả cho trang /demo
    mock_prefix         TEXT,                                 -- .../preview/mock/ : nhận biết ảnh mẫu chưa thay
    source_zip_key      TEXT,
    checksum            VARCHAR(64),
    file_count          INTEGER NOT NULL DEFAULT 0,
    total_size_bytes    BIGINT NOT NULL DEFAULT 0,
    status              VARCHAR(20) NOT NULL DEFAULT 'PROCESSING',
    error_message       TEXT,
    created_by          BIGINT REFERENCES users(id),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag        BOOLEAN NOT NULL DEFAULT FALSE,
    update_count        INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT uq_template_version_pair UNIQUE (template_id, id),
    CONSTRAINT uq_template_version_no   UNIQUE (template_id, version_no),
    CONSTRAINT ck_template_version_no   CHECK (version_no > 0),
    CONSTRAINT ck_template_version_counts CHECK (file_count >= 0 AND total_size_bytes >= 0),
    CONSTRAINT ck_template_version_status CHECK (status IN ('PROCESSING','READY','FAILED','RETIRED')),
    CONSTRAINT ck_template_version_json CHECK (
        jsonb_typeof(manifest) = 'object' AND jsonb_typeof(data_schema) = 'object'
        AND jsonb_typeof(default_data) = 'object')
);
CREATE INDEX ix_template_versions_template ON template_versions(template_id);
CREATE INDEX ix_template_versions_creator  ON template_versions(created_by) WHERE created_by IS NOT NULL;

ALTER TABLE templates
    ADD CONSTRAINT fk_templates_current_version
    FOREIGN KEY (id, current_version_id) REFERENCES template_versions(template_id, id);

-- 4. TEMPLATE_FILES (chỉ ghi danh sách file, không chứa byte) -----------------
CREATE TABLE template_files (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    version_id      BIGINT NOT NULL REFERENCES template_versions(id),
    path            VARCHAR(500) NOT NULL,
    storage_key     TEXT NOT NULL,
    file_type       VARCHAR(20),
    mime_type       VARCHAR(100),
    size_bytes      BIGINT,
    checksum        VARCHAR(64),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag    BOOLEAN NOT NULL DEFAULT FALSE,
    update_count    INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT ck_template_file_type CHECK (file_type IS NULL OR file_type IN
        ('HTML','CSS','JS','IMAGE','ICON','FONT','AUDIO','JSON','OTHER')),
    CONSTRAINT ck_template_file_size CHECK (size_bytes IS NULL OR size_bytes >= 0)
);
CREATE UNIQUE INDEX uq_template_file_path ON template_files(version_id, path) WHERE deleted_flag = FALSE;
CREATE INDEX ix_template_files_version ON template_files(version_id);

-- 5. CARDS (1 dòng = 1 thiệp; chỉ chứa DATA bản nháp) ------------------------
CREATE TABLE cards (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    public_id           UUID NOT NULL DEFAULT gen_random_uuid(),   -- định danh công khai (API, analytics)
    owner_id            BIGINT NOT NULL REFERENCES users(id),
    template_id         BIGINT NOT NULL,
    template_version_id BIGINT NOT NULL,            -- version bản NHÁP đang dùng; bản công khai nằm ở publication
    title               VARCHAR(200),
    subdomain           VARCHAR(63)  NOT NULL,      -- {subdomain}.thiepcuoi.com; 63 = giới hạn nhãn DNS
    data                JSONB NOT NULL DEFAULT '{}'::jsonb,
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    published_at        TIMESTAMPTZ,                -- lần xuất bản đầu tiên
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag        BOOLEAN NOT NULL DEFAULT FALSE,
    update_count        INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT uq_cards_public_id      UNIQUE (public_id),
    CONSTRAINT uq_cards_id_template    UNIQUE (id, template_id),
    CONSTRAINT uq_cards_id_owner       UNIQUE (id, owner_id),
    CONSTRAINT fk_cards_template_version FOREIGN KEY (template_id, template_version_id)
        REFERENCES template_versions(template_id, id),
    CONSTRAINT ck_cards_status CHECK (status IN ('DRAFT','PENDING_PAYMENT','PUBLISHED','EXPIRED','SUSPENDED')),
    CONSTRAINT ck_cards_data_object CHECK (jsonb_typeof(data) = 'object'),
    CONSTRAINT uq_cards_subdomain      UNIQUE (subdomain),   -- toàn cục, KHÔNG partial theo deleted_flag
    -- chữ thường/số/gạch ngang, 3-63 ký tự, không mở đầu/kết thúc bằng '-', không có '--' (chặn luôn 'xn--')
    CONSTRAINT ck_cards_subdomain_format CHECK (
        length(subdomain) BETWEEN 3 AND 63
        AND subdomain ~ '^[a-z0-9]+(-[a-z0-9]+)*$'),
    CONSTRAINT ck_cards_subdomain_reserved CHECK (subdomain NOT IN
        ('api','admin','app','www','thiep','demo','sdk','static','assets','cdn','img','images','media','files',
         'upload','uploads','login','register','logout','signup','dashboard','editor','manage','pay','payment',
         'checkout','billing','account','auth','sso','oauth','health','status','mail','email','webmail','smtp',
         'imap','pop','pop3','mx','ftp','sftp','ns','ns1','ns2','dns','autoconfig','autodiscover','vpn',
         'staging','stage','test','dev','beta','preview','sandbox','blog','news','support','help','docs',
         'about','contact','terms','privacy','m','mobile','root','system','null','undefined')),
    CONSTRAINT ck_cards_published_at CHECK (status NOT IN ('PUBLISHED','EXPIRED','SUSPENDED') OR published_at IS NOT NULL)
);
-- uq_cards_subdomain (constraint ở trên) đã tạo index, dùng trực tiếp cho tra cứu theo hostname.
CREATE INDEX ix_cards_owner            ON cards(owner_id) WHERE deleted_flag = FALSE;
CREATE INDEX ix_cards_status           ON cards(status)   WHERE deleted_flag = FALSE;
CREATE INDEX ix_cards_template_version ON cards(template_id, template_version_id);
-- Không tạo GIN trên cards.data: autosave cập nhật JSONB liên tục, GIN làm chậm ghi. Thêm sau nếu cần tìm trong JSON.

-- 6. CARD_PUBLICATIONS (snapshot đã xuất bản, bất biến) -------------------------
CREATE TABLE card_publications (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    card_id             BIGINT NOT NULL,
    template_id         BIGINT NOT NULL,
    template_version_id BIGINT NOT NULL,            -- version tại thời điểm publish
    publication_no      INTEGER NOT NULL,
    data_snapshot       JSONB NOT NULL,
    published_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    is_current          BOOLEAN NOT NULL DEFAULT TRUE,
    created_by          BIGINT REFERENCES users(id),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_publication_card_no UNIQUE (card_id, publication_no),
    CONSTRAINT fk_publication_card_template FOREIGN KEY (card_id, template_id)
        REFERENCES cards(id, template_id),
    CONSTRAINT fk_publication_template_version FOREIGN KEY (template_id, template_version_id)
        REFERENCES template_versions(template_id, id),
    CONSTRAINT ck_publication_no CHECK (publication_no > 0),
    CONSTRAINT ck_publication_snapshot_object CHECK (jsonb_typeof(data_snapshot) = 'object')
);
CREATE UNIQUE INDEX uq_card_current_publication ON card_publications(card_id) WHERE is_current = TRUE;
CREATE INDEX ix_card_publications_version ON card_publications(template_id, template_version_id);

-- 7. MEDIA_ASSETS (ảnh/nhạc/QR của khách) ------------------------------------
CREATE TABLE media_assets (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id        BIGINT NOT NULL REFERENCES users(id),
    card_id         BIGINT,
    storage_key     TEXT NOT NULL,
    public_url      TEXT,
    original_name   VARCHAR(255),
    mime_type       VARCHAR(100) NOT NULL,
    size_bytes      BIGINT NOT NULL,
    width           INTEGER,
    height          INTEGER,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag    BOOLEAN NOT NULL DEFAULT FALSE,
    update_count    INTEGER NOT NULL DEFAULT 0,
    -- ảnh gắn vào thiệp thì thiệp phải cùng chủ (card_id NULL = ảnh chưa gắn thiệp)
    CONSTRAINT fk_media_card_owner FOREIGN KEY (card_id, owner_id) REFERENCES cards(id, owner_id),
    CONSTRAINT ck_media_size CHECK (size_bytes >= 0),
    CONSTRAINT ck_media_dimensions CHECK ((width IS NULL OR width > 0) AND (height IS NULL OR height > 0))
);
CREATE INDEX ix_media_owner ON media_assets(owner_id) WHERE deleted_flag = FALSE;
CREATE INDEX ix_media_card  ON media_assets(card_id)  WHERE deleted_flag = FALSE;
-- Job dọn file: xem quy tắc 11 ở cuối file.

-- 8. COMMENTS -----------------------------------------------------------------
CREATE TABLE comments (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    card_id         BIGINT NOT NULL REFERENCES cards(id),
    guest_name      VARCHAR(100) NOT NULL,
    content         TEXT NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'VISIBLE',
    ip_hash         VARCHAR(64),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag    BOOLEAN NOT NULL DEFAULT FALSE,
    update_count    INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT ck_comments_status CHECK (status IN ('VISIBLE','HIDDEN','SPAM'))
);
CREATE INDEX ix_comments_card_created ON comments(card_id, created_at DESC) WHERE deleted_flag = FALSE;

-- 9. RSVPS --------------------------------------------------------------------
CREATE TABLE rsvps (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    card_id         BIGINT NOT NULL REFERENCES cards(id),
    guest_name      VARCHAR(100) NOT NULL,
    phone           VARCHAR(20),
    attending       BOOLEAN NOT NULL,
    guest_count     INTEGER NOT NULL DEFAULT 1,
    side            VARCHAR(10),
    note            TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag    BOOLEAN NOT NULL DEFAULT FALSE,
    update_count    INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT ck_rsvps_side CHECK (side IS NULL OR side IN ('GROOM','BRIDE')),
    CONSTRAINT ck_rsvps_guest_count CHECK (guest_count >= 1)
);
CREATE INDEX ix_rsvps_card ON rsvps(card_id) WHERE deleted_flag = FALSE;

-- 10. CARD_COUNTERS (tự tạo dòng khi tạo thiệp; cập nhật bằng native SQL, không @Version) ----
CREATE TABLE card_counters (
    card_id         BIGINT PRIMARY KEY REFERENCES cards(id),
    view_count      BIGINT NOT NULL DEFAULT 0,
    comment_count   BIGINT NOT NULL DEFAULT 0,
    rsvp_count      BIGINT NOT NULL DEFAULT 0,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag    BOOLEAN NOT NULL DEFAULT FALSE,
    update_count    INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT ck_card_counters_nonneg CHECK (view_count >= 0 AND comment_count >= 0 AND rsvp_count >= 0)
);

-- 11. CARD_VIEW_EVENTS (log append-only; chưa partition) -------------------------
-- Dọn theo lịch: DELETE ... WHERE viewed_at < now() - interval '180 days'.
-- Khi lớn (hàng chục triệu dòng) mới chuyển sang PARTITION BY RANGE (viewed_at).
CREATE TABLE card_view_events (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    card_id         BIGINT NOT NULL,
    visitor_hash    VARCHAR(64),
    referrer        TEXT,
    user_agent      TEXT,
    country         VARCHAR(2),
    viewed_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ix_view_events_card_time ON card_view_events(card_id, viewed_at DESC);
CREATE INDEX ix_view_events_time      ON card_view_events(viewed_at);

-- 12. CARD_DAILY_STATS ----------------------------------------------------------
CREATE TABLE card_daily_stats (
    card_id          BIGINT NOT NULL REFERENCES cards(id),
    stat_date        DATE NOT NULL,
    views            BIGINT NOT NULL DEFAULT 0,
    unique_visitors  BIGINT NOT NULL DEFAULT 0,
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag     BOOLEAN NOT NULL DEFAULT FALSE,
    update_count     INTEGER NOT NULL DEFAULT 0,
    PRIMARY KEY (card_id, stat_date),
    CONSTRAINT ck_card_daily_stats_nonneg CHECK (views >= 0 AND unique_visitors >= 0)
);

-- 13. PLANS ---------------------------------------------------------------------
CREATE TABLE plans (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code            VARCHAR(50) NOT NULL,
    name            VARCHAR(100) NOT NULL,
    price           NUMERIC(12,0) NOT NULL,
    duration_days   INTEGER NOT NULL,
    features        JSONB NOT NULL DEFAULT '{}'::jsonb,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag    BOOLEAN NOT NULL DEFAULT FALSE,
    update_count    INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT ck_plans_price_duration CHECK (price >= 0 AND duration_days > 0),
    CONSTRAINT ck_plans_status CHECK (status IN ('ACTIVE','HIDDEN'))
);
CREATE UNIQUE INDEX uq_plans_code_active ON plans(code) WHERE deleted_flag = FALSE;

-- 14. COUPONS -------------------------------------------------------------------
CREATE TABLE coupons (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code            VARCHAR(50) NOT NULL,
    discount_type   VARCHAR(10) NOT NULL,
    value           NUMERIC(12,2) NOT NULL,
    max_uses        INTEGER,
    used_count      INTEGER NOT NULL DEFAULT 0,
    valid_from      TIMESTAMPTZ,
    valid_to        TIMESTAMPTZ,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag    BOOLEAN NOT NULL DEFAULT FALSE,
    update_count    INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT ck_coupon_type   CHECK (discount_type IN ('PERCENT','FIXED')),
    CONSTRAINT ck_coupon_value  CHECK (value > 0 AND (discount_type <> 'PERCENT' OR value <= 100)),
    CONSTRAINT ck_coupon_uses   CHECK (used_count >= 0 AND (max_uses IS NULL OR (max_uses > 0 AND used_count <= max_uses))),
    CONSTRAINT ck_coupon_dates  CHECK (valid_from IS NULL OR valid_to IS NULL OR valid_from < valid_to),
    CONSTRAINT ck_coupon_status CHECK (status IN ('ACTIVE','INACTIVE'))
);
CREATE UNIQUE INDEX uq_coupon_code_active ON coupons(code) WHERE deleted_flag = FALSE;

-- 15. ORDERS (không soft delete) -------------------------------------------------
CREATE TABLE orders (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_code      VARCHAR(40) NOT NULL UNIQUE,
    user_id         BIGINT NOT NULL REFERENCES users(id),
    card_id         BIGINT NOT NULL,
    plan_id         BIGINT REFERENCES plans(id),
    amount          NUMERIC(12,0) NOT NULL,          -- giá gốc; thực thu = amount - discount
    discount        NUMERIC(12,0) NOT NULL DEFAULT 0,
    coupon_id       BIGINT REFERENCES coupons(id),
    coupon_code     VARCHAR(50),                     -- snapshot lúc mua
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    paid_at         TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    update_count    INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT uq_orders_id_card UNIQUE (id, card_id),
    -- người mua phải là chủ thiệp
    CONSTRAINT fk_orders_card_owner FOREIGN KEY (card_id, user_id) REFERENCES cards(id, owner_id),
    CONSTRAINT ck_orders_amount CHECK (amount >= 0 AND discount >= 0 AND discount <= amount),
    CONSTRAINT ck_orders_status CHECK (status IN ('PENDING','PAID','FAILED','CANCELLED','REFUNDED')),
    CONSTRAINT ck_orders_paid_at CHECK (status NOT IN ('PAID','REFUNDED') OR paid_at IS NOT NULL)
);
CREATE INDEX ix_orders_user   ON orders(user_id, created_at DESC);
CREATE INDEX ix_orders_card   ON orders(card_id, created_at DESC);
CREATE INDEX ix_orders_plan   ON orders(plan_id)   WHERE plan_id IS NOT NULL;
CREATE INDEX ix_orders_coupon ON orders(coupon_id) WHERE coupon_id IS NOT NULL;
CREATE INDEX ix_orders_paid   ON orders(paid_at)   WHERE status = 'PAID';

-- 16. PAYMENTS (mỗi lần thử thanh toán 1 dòng; không soft delete) ----------------
CREATE TABLE payments (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    order_id            BIGINT NOT NULL REFERENCES orders(id),
    attempt_no          INTEGER NOT NULL DEFAULT 1,
    payment_ref         VARCHAR(64) NOT NULL UNIQUE,   -- mã gửi cổng, mỗi lần thử một mã
    provider            VARCHAR(20) NOT NULL,
    provider_txn_id     VARCHAR(100),                  -- NULL đến khi cổng trả về
    amount              NUMERIC(12,0) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    processed_at        TIMESTAMPTZ,                   -- IPN đã xử lý xong (idempotent)
    raw_payload         JSONB,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    update_count        INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT uq_payment_attempt      UNIQUE (order_id, attempt_no),
    CONSTRAINT uq_payment_provider_txn UNIQUE (provider, provider_txn_id),
    CONSTRAINT ck_payment_provider CHECK (provider IN ('VNPAY','MOMO','PAYOS','BANK')),
    CONSTRAINT ck_payment_attempt  CHECK (attempt_no >= 1),
    CONSTRAINT ck_payment_amount   CHECK (amount >= 0),
    CONSTRAINT ck_payment_status   CHECK (status IN ('PENDING','SUCCESS','FAILED','CANCELLED','REFUNDED'))
);
CREATE UNIQUE INDEX uq_one_success_payment_per_order ON payments(order_id) WHERE status = 'SUCCESS';
CREATE INDEX ix_payments_order ON payments(order_id);

-- 17. DEPLOYMENTS (quyền hiển thị công khai + hạn dùng; NGUỒN CHÍNH của hạn) ---
-- 1 order -> tối đa 1 deployment; 1 thiệp -> tối đa 1 deployment ACTIVE.
-- Gia hạn: cùng transaction, đổi deployment cũ sang SUPERSEDED rồi tạo deployment mới ACTIVE.
CREATE TABLE deployments (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    card_id             BIGINT NOT NULL REFERENCES cards(id),
    order_id            BIGINT,
    url                 TEXT,
    status              VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    deployed_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    expires_at          TIMESTAMPTZ,
    suspended_reason    TEXT,
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_flag        BOOLEAN NOT NULL DEFAULT FALSE,
    update_count        INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT fk_deployment_order_card FOREIGN KEY (order_id, card_id) REFERENCES orders(id, card_id),
    CONSTRAINT ck_deployment_status CHECK (status IN ('ACTIVE','EXPIRED','SUSPENDED','REVOKED','SUPERSEDED')),
    CONSTRAINT ck_deployment_expiry CHECK (expires_at IS NULL OR expires_at > deployed_at)
);
CREATE UNIQUE INDEX uq_deployment_active_card ON deployments(card_id)  WHERE status = 'ACTIVE' AND deleted_flag = FALSE;
CREATE UNIQUE INDEX uq_deployment_order       ON deployments(order_id) WHERE order_id IS NOT NULL AND deleted_flag = FALSE;
CREATE INDEX ix_deployments_card   ON deployments(card_id) WHERE deleted_flag = FALSE;
CREATE INDEX ix_deployments_expiry ON deployments(status, expires_at) WHERE deleted_flag = FALSE;

-- =====================================================================
-- TRIGGER BẢO VỆ TÍNH BẤT BIẾN & TOÀN VẸN
-- =====================================================================

-- (a) Version READY/RETIRED: không được sửa source/metadata; chỉ READY <-> RETIRED.
CREATE FUNCTION trg_template_version_immutable() RETURNS trigger AS $$
BEGIN
  IF OLD.status IN ('READY','RETIRED') THEN
    IF (NEW.template_id, NEW.version_no, NEW.version_label, NEW.storage_prefix, NEW.public_base_url,
        NEW.entry_file, NEW.manifest, NEW.data_schema, NEW.default_data, NEW.demo_comments,
        NEW.mock_prefix, NEW.source_zip_key, NEW.checksum, NEW.file_count, NEW.total_size_bytes)
       IS DISTINCT FROM
       (OLD.template_id, OLD.version_no, OLD.version_label, OLD.storage_prefix, OLD.public_base_url,
        OLD.entry_file, OLD.manifest, OLD.data_schema, OLD.default_data, OLD.demo_comments,
        OLD.mock_prefix, OLD.source_zip_key, OLD.checksum, OLD.file_count, OLD.total_size_bytes) THEN
      RAISE EXCEPTION 'template_version % is %: source/metadata are immutable, publish a new version', OLD.id, OLD.status;
    END IF;
    IF NEW.status NOT IN ('READY','RETIRED') THEN
      RAISE EXCEPTION 'template_version %: cannot move from % back to %', OLD.id, OLD.status, NEW.status;
    END IF;
    -- thiệp đã xuất bản có thể đang dùng version này: không cho xóa mềm (muốn ngừng bán thì RETIRED)
    IF NEW.deleted_flag AND NOT OLD.deleted_flag THEN
      RAISE EXCEPTION 'template_version % is %: cannot be soft-deleted, use RETIRED instead', OLD.id, OLD.status;
    END IF;
  END IF;
  RETURN NEW;
END $$ LANGUAGE plpgsql;
CREATE TRIGGER tpl_version_immutable BEFORE UPDATE ON template_versions
  FOR EACH ROW EXECUTE FUNCTION trg_template_version_immutable();

-- (a2) Không xóa cứng version READY/RETIRED.
CREATE FUNCTION trg_template_version_no_delete() RETURNS trigger AS $$
BEGIN
  IF OLD.status IN ('READY','RETIRED') THEN
    RAISE EXCEPTION 'template_version % is %: cannot be deleted', OLD.id, OLD.status;
  END IF;
  RETURN OLD;
END $$ LANGUAGE plpgsql;
CREATE TRIGGER tpl_version_no_delete BEFORE DELETE ON template_versions
  FOR EACH ROW EXECUTE FUNCTION trg_template_version_no_delete();

-- (b) File của version chỉ được thêm/sửa/xóa (mềm hoặc cứng) khi version còn PROCESSING.
--     Version FAILED vẫn được dọn file.
CREATE FUNCTION trg_template_file_guard() RETURNS trigger AS $$
DECLARE v_status VARCHAR(20);
BEGIN
  IF TG_OP = 'DELETE' THEN
    SELECT status INTO v_status FROM template_versions WHERE id = OLD.version_id;
    IF v_status IN ('READY','RETIRED') THEN
      RAISE EXCEPTION 'cannot delete files of template_version % in status %', OLD.version_id, v_status;
    END IF;
    RETURN OLD;
  END IF;
  SELECT status INTO v_status FROM template_versions WHERE id = NEW.version_id;
  IF TG_OP = 'INSERT' THEN
    IF v_status <> 'PROCESSING' THEN
      RAISE EXCEPTION 'cannot add files to template_version % in status %', NEW.version_id, v_status;
    END IF;
  ELSIF v_status IN ('READY','RETIRED') AND
        (NEW.version_id, NEW.path, NEW.storage_key, NEW.size_bytes, NEW.checksum, NEW.mime_type, NEW.file_type,
         NEW.deleted_flag)
        IS DISTINCT FROM
        (OLD.version_id, OLD.path, OLD.storage_key, OLD.size_bytes, OLD.checksum, OLD.mime_type, OLD.file_type,
         OLD.deleted_flag) THEN
    RAISE EXCEPTION 'template_files of version % are immutable (status %)', NEW.version_id, v_status;
  END IF;
  RETURN NEW;
END $$ LANGUAGE plpgsql;
CREATE TRIGGER tpl_file_guard BEFORE INSERT OR UPDATE OR DELETE ON template_files
  FOR EACH ROW EXECUTE FUNCTION trg_template_file_guard();

-- (c) current_version_id phải là version READY.
CREATE FUNCTION trg_template_current_ready() RETURNS trigger AS $$
DECLARE v_status VARCHAR(20);
BEGIN
  IF NEW.current_version_id IS NOT NULL
     AND (TG_OP = 'INSERT' OR NEW.current_version_id IS DISTINCT FROM OLD.current_version_id) THEN
    SELECT status INTO v_status FROM template_versions WHERE id = NEW.current_version_id;
    IF v_status IS DISTINCT FROM 'READY' THEN
      RAISE EXCEPTION 'current_version_id % must be READY (is %)', NEW.current_version_id, v_status;
    END IF;
  END IF;
  RETURN NEW;
END $$ LANGUAGE plpgsql;
CREATE TRIGGER tpl_current_ready BEFORE INSERT OR UPDATE OF current_version_id ON templates
  FOR EACH ROW EXECUTE FUNCTION trg_template_current_ready();

-- (d) Publication: snapshot bất biến (chỉ is_current đổi được); version phải READY/RETIRED.
CREATE FUNCTION trg_publication_guard() RETURNS trigger AS $$
DECLARE v_status VARCHAR(20);
BEGIN
  IF TG_OP = 'INSERT' THEN
    SELECT status INTO v_status FROM template_versions WHERE id = NEW.template_version_id;
    IF v_status NOT IN ('READY','RETIRED') THEN
      RAISE EXCEPTION 'cannot publish with template_version % in status %', NEW.template_version_id, v_status;
    END IF;
  ELSIF (NEW.card_id, NEW.template_id, NEW.template_version_id, NEW.publication_no,
         NEW.data_snapshot, NEW.published_at, NEW.created_by, NEW.created_at)
        IS DISTINCT FROM
        (OLD.card_id, OLD.template_id, OLD.template_version_id, OLD.publication_no,
         OLD.data_snapshot, OLD.published_at, OLD.created_by, OLD.created_at) THEN
    RAISE EXCEPTION 'card_publications % is immutable (only is_current may change)', OLD.id;
  END IF;
  RETURN NEW;
END $$ LANGUAGE plpgsql;
CREATE TRIGGER publication_guard BEFORE INSERT OR UPDATE ON card_publications
  FOR EACH ROW EXECUTE FUNCTION trg_publication_guard();

-- (d2) Publication là lịch sử bất biến: không xóa cứng.
CREATE FUNCTION trg_publication_no_delete() RETURNS trigger AS $$
BEGIN
  RAISE EXCEPTION 'card_publications % cannot be deleted', OLD.id;
END $$ LANGUAGE plpgsql;
CREATE TRIGGER publication_no_delete BEFORE DELETE ON card_publications
  FOR EACH ROW EXECUTE FUNCTION trg_publication_no_delete();

-- (e) Tự tạo dòng card_counters khi tạo thiệp.
CREATE FUNCTION trg_cards_counter_row() RETURNS trigger AS $$
BEGIN
  INSERT INTO card_counters(card_id) VALUES (NEW.id) ON CONFLICT DO NOTHING;
  RETURN NEW;
END $$ LANGUAGE plpgsql;
CREATE TRIGGER cards_counter_row AFTER INSERT ON cards
  FOR EACH ROW EXECUTE FUNCTION trg_cards_counter_row();

-- (f) Đã xuất bản (published_at NOT NULL) thì không đổi subdomain: link đã gửi khách phải giữ nguyên.
CREATE FUNCTION trg_cards_subdomain_locked() RETURNS trigger AS $$
BEGIN
  IF OLD.published_at IS NOT NULL AND NEW.subdomain IS DISTINCT FROM OLD.subdomain THEN
    RAISE EXCEPTION 'card %: subdomain cannot change after first publish', OLD.id;
  END IF;
  RETURN NEW;
END $$ LANGUAGE plpgsql;
CREATE TRIGGER cards_subdomain_locked BEFORE UPDATE OF subdomain ON cards
  FOR EACH ROW EXECUTE FUNCTION trg_cards_subdomain_locked();

-- =====================================================================
-- VIEW
-- =====================================================================

-- Truy vấn xem thiệp công khai: dùng publication hiện tại + deployment còn hạn.
-- Cách dùng:  SELECT * FROM v_public_card WHERE subdomain = :subdomain;   -- đã lowercase ở CardResolver
-- Version RETIRED vẫn phục vụ (chỉ ngừng bán), nên không lọc status = 'READY'.
-- Điều kiện hiển thị: thiệp PUBLISHED chưa xóa, chủ thiệp chưa xóa/không bị khóa,
-- có publication hiện tại, version chưa xóa, deployment ACTIVE chưa xóa và còn hạn (kiểm tra lúc đọc).
CREATE VIEW v_public_card AS
SELECT c.id AS card_id, c.public_id, c.subdomain,
       p.id AS publication_id, p.publication_no, p.data_snapshot, p.published_at AS publication_published_at,
       tv.id AS template_version_id, tv.public_base_url, tv.entry_file,
       d.expires_at
FROM cards c
JOIN card_publications p ON p.card_id = c.id AND p.is_current
JOIN template_versions tv ON tv.template_id = p.template_id AND tv.id = p.template_version_id
                         AND tv.status IN ('READY','RETIRED') AND tv.deleted_flag = FALSE
JOIN users u ON u.id = c.owner_id AND u.deleted_flag = FALSE AND u.status = 'ACTIVE'
JOIN deployments d ON d.card_id = c.id AND d.status = 'ACTIVE' AND d.deleted_flag = FALSE
                  AND (d.expires_at IS NULL OR d.expires_at > now())
WHERE c.deleted_flag = FALSE AND c.status = 'PUBLISHED';

-- Doanh thu: chỉ lọc trên orders (không lọc user/thiệp đã xóa).
CREATE VIEW v_paid_orders AS
SELECT o.id, o.order_code, o.user_id, o.card_id, c.template_id, o.plan_id,
       o.amount, o.discount, (o.amount - o.discount) AS revenue, o.paid_at
FROM orders o
JOIN cards c ON c.id = o.card_id
WHERE o.status = 'PAID';

-- =====================================================================
-- QUY TẮC ỨNG DỤNG (DB không ép được)
-- 1) Upload template: ghi file lên CDN -> insert template_versions(PROCESSING) + template_files
--    -> validate -> status READY -> set templates.current_version_id.
-- 2) Tạo thiệp: copy deep default_data (bỏ _demo) vào cards.data.
-- 3) Sửa nháp: UPDATE cards SET data=:d, update_count=update_count+1
--      WHERE id=:id AND owner_id=:uid AND update_count=:expected  -- khóa lạc quan
--    Validate theo data_schema; chặn xuất bản nếu còn ảnh/tên mẫu (so với mock_prefix/default_data).
-- 4) Thanh toán: IPN idempotent theo payment_ref + provider_txn_id + processed_at;
--    kiểm tra payments.amount = orders.amount - orders.discount; không tin redirect trình duyệt.
-- 5) Publish (1 transaction): khóa dòng cards (FOR UPDATE) -> publication cũ is_current=FALSE
--    -> insert publication mới (publication_no = max+1, data_snapshot = cards.data)
--    -> cards.status='PUBLISHED', published_at (nếu NULL) -> deployment ACTIVE (SUPERSEDED cái cũ)
--    -> xóa cache Redis theo subdomain (key card:sd:{subdomain}) / purge CDN.
--    Mọi thao tác đổi trạng thái hiển thị (gia hạn, hết hạn, khóa, xóa) cũng phải xóa key này.
-- 6) Job hết hạn: deployments.status='EXPIRED' và cards.status='EXPIRED' khi expires_at < now().
-- 7) Xem thiệp: CardResolver lấy Host header (Nginx phải giữ nguyên Host), bỏ port, lowercase,
--    bỏ hậu tố '.thiepcuoi.com' -> subdomain; host trang quản lý / không khớp hậu tố -> 404.
--    Spring lấy v_public_card theo subdomain (cache Redis, luôn kiểm tra expires_at lúc đọc),
--    lấy index.html của version (cache), chèn <base href>, thẻ OG (cho Zalo/Facebook),
--    window.CARD = snapshot (escape '<' thành \u003c). API công khai dùng subdomain/public_id, không dùng id số.
-- 8) Mọi API phía chủ thiệp tìm thiệp bằng (id AND owner_id) trước khi đụng bảng con.
-- 9) Không bao giờ ghi đè file của version cũ; không chèn dữ liệu người dùng vào HTML/JS không escape.
-- 10) Kiểm tra subdomain còn trống: SELECT 1 FROM cards WHERE subdomain = :sd  (KHÔNG lọc deleted_flag).
--     Vẫn bắt lỗi unique violation khi INSERT vì có thể có request đồng thời.
-- 11) Job dọn media: chỉ xóa file không có trong data_snapshot của BẤT KỲ publication nào của thiệp
--     còn deployment ACTIVE, và không có trong cards.data bản nháp.
-- =====================================================================
