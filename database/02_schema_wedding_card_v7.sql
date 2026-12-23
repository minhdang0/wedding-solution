-- Chỉ chạy trên database thiepcuoi trống, bằng tài khoản có quyền tạo bảng.
-- Các bảng thuộc tài khoản đang mở Query Tool. Backend cần dùng cùng user hoặc được cấp quyền.
-- Nếu để Spring Boot tự chạy Flyway thì bỏ qua file này.
-- Sau khi chạy thủ công, đặt SPRING_FLYWAY_BASELINE_ON_MIGRATE=true
-- và SPRING_FLYWAY_BASELINE_VERSION=7 cho lần khởi động đầu tiên rồi bỏ hai biến.
BEGIN;
SET LOCAL search_path = public;
DO $check$
BEGIN
    IF current_database() <> 'thiepcuoi' OR current_schema() IS DISTINCT FROM 'public'
       OR EXISTS (SELECT FROM pg_class WHERE relnamespace = 'public'::regnamespace
                  AND relkind IN ('r','p','v','m','f','S')) THEN
        RAISE EXCEPTION 'Cần database thiepcuoi có schema public trống. Không ghi đè dữ liệu.';
    END IF;
END
$check$;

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
ALTER TABLE users ADD token_version bigint NOT NULL DEFAULT 0 CHECK (token_version >= 0);
ALTER TABLE templates
    ADD tagline text,
    ADD tags text[] NOT NULL DEFAULT '{}',
    ADD colors text[] NOT NULL DEFAULT '{}',
    ADD features text[] NOT NULL DEFAULT '{}',
    ADD badge text,
    ADD view_count bigint NOT NULL DEFAULT 0 CHECK (view_count >= 0);
CREATE INDEX ix_template_tags ON templates USING gin(tags) WHERE NOT deleted_flag;

-- NULL duration = trọn đời. Giữ giá gói độc lập với giá mẫu.
ALTER TABLE plans ALTER COLUMN duration_days DROP NOT NULL;
ALTER TABLE plans ADD card_limit smallint NOT NULL DEFAULT 1 CHECK (card_limit IN (1,2));

CREATE TABLE template_favorites (
    user_id bigint REFERENCES users,
    template_id bigint REFERENCES templates,
    created_at timestamptz NOT NULL DEFAULT now(),
    PRIMARY KEY(user_id, template_id)
);

CREATE TABLE contact_messages (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name varchar(150) NOT NULL CHECK (btrim(name) <> ''),
    phone varchar(30) NOT NULL CHECK (phone ~ '^(0|[+]84)[0-9]{9,10}$'),
    message text NOT NULL CHECK (length(btrim(message)) >= 5),
    status text NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW','PROCESSING','DONE','SPAM')),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    deleted_flag boolean NOT NULL DEFAULT false,
    update_count integer NOT NULL DEFAULT 0
);
CREATE INDEX ix_contacts_queue ON contact_messages(status,created_at DESC) WHERE NOT deleted_flag;

-- Khách chưa có user/card vẫn gửi được yêu cầu.
CREATE TABLE order_requests (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code varchar(40) NOT NULL UNIQUE DEFAULT gen_random_uuid()::text,
    template_id bigint NOT NULL REFERENCES templates,
    plan_id bigint NOT NULL REFERENCES plans,
    groom_name varchar(40) NOT NULL CHECK (btrim(groom_name) <> ''),
    bride_name varchar(40) NOT NULL CHECK (btrim(bride_name) <> ''),
    wedding_date date NOT NULL,
    ceremony_time time NOT NULL,
    feast_time time NOT NULL,
    venue text NOT NULL CHECK (btrim(venue) <> ''),
    contact_name varchar(150) NOT NULL CHECK (btrim(contact_name) <> ''),
    phone varchar(30) NOT NULL CHECK (phone ~ '^(0|[+]84)[0-9]{9,10}$'),
    email varchar(255),
    note text,
    status text NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW','PROCESSING','CONVERTED','CANCELLED')),
    order_id bigint UNIQUE REFERENCES orders,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    deleted_flag boolean NOT NULL DEFAULT false,
    update_count integer NOT NULL DEFAULT 0,
    CHECK ((status='CONVERTED') = (order_id IS NOT NULL))
);
CREATE INDEX ix_requests_queue ON order_requests(status,created_at DESC) WHERE NOT deleted_flag;

-- Một đơn thanh toán có thiệp chính và tối đa một thiệp phụ cùng chủ.
ALTER TABLE orders ADD UNIQUE(id,user_id);
CREATE TABLE order_cards (
    order_id bigint NOT NULL,
    user_id bigint NOT NULL,
    card_id bigint NOT NULL,
    slot smallint NOT NULL CHECK (slot IN (1,2)),
    PRIMARY KEY(order_id,card_id),
    UNIQUE(order_id,slot),
    FOREIGN KEY(order_id,user_id) REFERENCES orders(id,user_id),
    FOREIGN KEY(card_id,user_id) REFERENCES cards(id,owner_id)
);
INSERT INTO order_cards SELECT id,user_id,card_id,1 FROM orders;
CREATE FUNCTION sync_primary_card() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO order_cards VALUES(NEW.id,NEW.user_id,NEW.card_id,1)
    ON CONFLICT(order_id,slot) DO UPDATE SET card_id=excluded.card_id,user_id=excluded.user_id;
    RETURN NEW;
END $$;
CREATE TRIGGER sync_primary_card AFTER INSERT OR UPDATE OF card_id ON orders
FOR EACH ROW EXECUTE FUNCTION sync_primary_card();
CREATE FUNCTION check_order_slot() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM orders o LEFT JOIN plans p ON p.id=o.plan_id
        WHERE o.id=NEW.order_id AND ((NEW.slot=1 AND NEW.card_id=o.card_id)
            OR (NEW.slot=2 AND p.card_limit=2 AND NEW.card_id<>o.card_id))) THEN
        RAISE EXCEPTION 'Invalid card slot for order %', NEW.order_id;
    END IF;
    RETURN NEW;
END $$;
CREATE TRIGGER check_order_slot BEFORE INSERT OR UPDATE ON order_cards
FOR EACH ROW EXECUTE FUNCTION check_order_slot();
ALTER TABLE deployments DROP CONSTRAINT fk_deployment_order_card,
    ADD FOREIGN KEY(order_id,card_id) REFERENCES order_cards(order_id,card_id);
DROP INDEX uq_deployment_order;
CREATE UNIQUE INDEX uq_deployment_order_card ON deployments(order_id,card_id)
    WHERE order_id IS NOT NULL AND NOT deleted_flag;

CREATE TABLE card_guests (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    card_id bigint NOT NULL REFERENCES cards,
    public_id uuid NOT NULL UNIQUE DEFAULT gen_random_uuid(),
    guest_name varchar(150) NOT NULL CHECK (btrim(guest_name)<>''),
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    deleted_flag boolean NOT NULL DEFAULT false,
    update_count integer NOT NULL DEFAULT 0,
    UNIQUE(card_id,id)
);
ALTER TABLE rsvps ADD guest_id bigint, ADD FOREIGN KEY(card_id,guest_id) REFERENCES card_guests(card_id,id);
INSERT INTO plans(code,name,price,duration_days,features,card_limit)
VALUES ('basic','Gói Riêng',149000,365,'{"perks": ["1 thiệp cho nhà trai hoặc nhà gái", "Làm hộ trọn gói, sửa đến khi ưng", "Tối đa 20 ảnh cưới, nhạc nền", "Mừng cưới QR, nhận lời chúc", "Link dùng 12 tháng"], "highlight": false}',1)
ON CONFLICT(code) WHERE NOT deleted_flag DO NOTHING;
INSERT INTO plans(code,name,price,duration_days,features,card_limit)
VALUES ('standard','Gói Đôi',199000,730,'{"perks": ["1 thiệp chung đủ thông tin 2 nhà", "Tất cả quyền lợi Gói Riêng", "Album không giới hạn ảnh", "Chọn nhạc nền riêng", "Link dùng 2 năm"], "highlight": true}',1)
ON CONFLICT(code) WHERE NOT deleted_flag DO NOTHING;
INSERT INTO plans(code,name,price,duration_days,features,card_limit)
VALUES ('premium','Gói Trọn bộ',249000,NULL,'{"perks": ["2 thiệp riêng nhà trai + nhà gái (khác mẫu được)", "Tất cả quyền lợi Gói Đôi", "Link ghi tên từng khách mời", "Đổi màu, hoạ tiết theo ý", "Lưu thiệp trọn đời"], "highlight": false}',2)
ON CONFLICT(code) WHERE NOT deleted_flag DO NOTHING;
-- Chỉ khởi tạo phiên bản cho mẫu mới, không ghi đè dữ liệu quản trị.
DO $seed$
DECLARE item jsonb; tid bigint; vid bigint; prefix text;
BEGIN
 FOR item IN SELECT value FROM jsonb_array_elements($catalog$ [
  {
    "id": "wek-xuan",
    "name": "Xuân · Linh Lan",
    "tagline": "Trắng ngà xám bạc, hoa lan dập nổi",
    "description": "Bộ thiệp mùa xuân trên phong bì giấy trắng hoa lan dập nổi, dấu sáp ngà hoa lan. Bìa poster tạp chí, album lưới ảnh kiểu tạp chí, đếm ngày trên tờ lịch cổ điển và vé mừng cưới lật ra mã QR.",
    "tags": [
      "Bốn mùa",
      "Pastel"
    ],
    "colors": [
      "#736b64",
      "#e6e3e0",
      "#fcf8f6"
    ],
    "price": 399000,
    "views": 2480,
    "badge": "Mới",
    "url": "invitations/wek-xuan/index.html",
    "poster": "invitations/wek-xuan/assets/img/image10.jpg",
    "preview": {
      "openSelector": "#gate-seal",
      "openDelay": 3200
    },
    "features": [
      "Cổng phong bì dập nổi, dấu sáp",
      "Hero poster tạp chí",
      "Album lưới tạp chí",
      "Đếm ngày trên lịch cổ điển",
      "Vé mừng cưới lật mã QR",
      "Lời chúc trong phong bì"
    ],
    "editor": {
      "sections": {
        "couple": "top",
        "cover": "top",
        "letter": "#letter",
        "album": "#album",
        "event": "#info",
        "places": "#info",
        "countdown": "#countdown",
        "story": null,
        "gift": "#gift",
        "thanks": "footer.thanks",
        "settings": "top"
      },
      "max": {
        "countdown": 4
      }
    },
    "data": {
      "schemaVersion": 2,
      "theme": "xuan",
      "site": {
        "title": "{groom} & {bride} - Wedding Invitation",
        "description": "Thiệp mời cưới {groom} & {bride} — {dateHuman}."
      },
      "couple": {
        "groom": {
          "name": "Minh Quân",
          "parents": {
            "father": "Trần Văn Hải",
            "mother": "Lê Thị Thu"
          },
          "address": [
            "Số 18 Lê Lợi,",
            "Phường Hội An, Quảng Nam"
          ]
        },
        "bride": {
          "name": "Ngọc Diệp",
          "parents": {
            "father": "Nguyễn Đức Thành",
            "mother": "Phạm Thị Hạnh"
          },
          "address": [
            "Số 42 Trần Phú,",
            "Phường Minh An, Quảng Nam"
          ]
        }
      },
      "event": {
        "date": "2027-03-14",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 07/02 năm Đinh Mùi)",
        "venue": "Trung tâm tiệc cưới Hoa Viên",
        "city": null,
        "schedule": [
          {
            "label": "Đón khách",
            "time": "08:30"
          },
          {
            "label": "Lễ thành hôn",
            "time": "09:00"
          },
          {
            "label": "Khai tiệc",
            "time": "10:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Trung tâm tiệc cưới Hoa Viên",
          "address": "Số 5 Nguyễn Tất Thành, Hội An, Quảng Nam",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Trưởng Nam",
          "text": "Từ ngày có em, mùa xuân ở lại mãi bên anh.",
          "image": "./assets/img/groom.jpg",
          "imageAlt": "Chú rể Minh Quân"
        },
        "bride": {
          "role": "Út Nữ",
          "text": "Em gật đầu, vì bên anh mọi ngày đều dịu dàng.",
          "image": "./assets/img/bride.jpg",
          "imageAlt": "Cô dâu Ngọc Diệp"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/image10.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/image2.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/image12.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/image7.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/image4.jpg",
        "gallery": [
          "./assets/img/image2.jpg",
          "./assets/img/image3.jpg",
          "./assets/img/image4.jpg",
          "./assets/img/image5.jpg",
          "./assets/img/image6.jpg",
          "./assets/img/image7.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image9.jpg",
          "./assets/img/image10.jpg",
          "./assets/img/image11.jpg",
          "./assets/img/image12.jpg",
          "./assets/img/hero1.jpg",
          "./assets/img/hero2.jpg",
          "./assets/img/hero3.jpg",
          "./assets/img/hero4.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/image5.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/hero1.jpg",
          "./assets/img/hero2.jpg",
          "./assets/img/hero3.jpg",
          "./assets/img/image4.jpg"
        ],
        "calendar": null,
        "thanks": "./assets/img/image7.jpg"
      },
      "gift": {
        "groom": {
          "holder": "TRAN MINH QUAN",
          "bank": "Vietcombank",
          "accountNumber": "0071000456789",
          "qr": "./assets/img/qr-groom.png"
        },
        "bride": {
          "holder": "NGUYEN NGOC DIEP",
          "bank": "Techcombank",
          "accountNumber": "19034567812345",
          "qr": "./assets/img/qr-bride.png"
        }
      },
      "music": {
        "audio": "./assets/music/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": ""
      }
    }
  },
  {
    "id": "wek-ha",
    "name": "Hạ · Sen Nhỏ",
    "tagline": "Navy hoa viền chỉ vàng, sen và chuồn chuồn",
    "description": "Bộ thiệp mùa hạ trên phong bì navy in hoa viền chỉ vàng, dấu sáp ngà. Cùng bố cục bộ Bốn mùa: album lưới tạp chí, lịch cổ điển, vé mừng cưới lật QR.",
    "tags": [
      "Bốn mùa",
      "Hiện đại"
    ],
    "colors": [
      "#26324c",
      "#d6dbe2",
      "#f8fbfa"
    ],
    "price": 399000,
    "views": 1935,
    "url": "invitations/wek-ha/index.html",
    "poster": "invitations/wek-ha/assets/img/image17.jpg",
    "preview": {
      "openSelector": "#gate-seal",
      "openDelay": 3200
    },
    "features": [
      "Cổng phong bì dập nổi, dấu sáp",
      "Hero poster tạp chí",
      "Album lưới tạp chí",
      "Đếm ngày trên lịch cổ điển",
      "Vé mừng cưới lật mã QR",
      "Lời chúc trong phong bì"
    ],
    "editor": {
      "sections": {
        "couple": "top",
        "cover": "top",
        "letter": "#letter",
        "album": "#album",
        "event": "#info",
        "places": "#info",
        "countdown": "#countdown",
        "story": null,
        "gift": "#gift",
        "thanks": "footer.thanks",
        "settings": "top"
      },
      "max": {
        "countdown": 4
      }
    },
    "data": {
      "schemaVersion": 2,
      "theme": "ha",
      "site": {
        "title": "{groom} & {bride} - Wedding Invitation",
        "description": "Thiệp mời cưới {groom} & {bride} — {dateHuman}."
      },
      "couple": {
        "groom": {
          "name": "Đức Anh",
          "parents": {
            "father": "Phạm Quốc Bảo",
            "mother": "Ngô Thị Mai"
          },
          "address": [
            "Số 27 Hoàng Diệu,",
            "Quận Hải Châu, Đà Nẵng"
          ]
        },
        "bride": {
          "name": "Thanh Hà",
          "parents": {
            "father": "Lê Văn Phúc",
            "mother": "Đỗ Thị Hương"
          },
          "address": [
            "Số 9 Bạch Đằng,",
            "Quận Sơn Trà, Đà Nẵng"
          ]
        }
      },
      "event": {
        "date": "2027-06-19",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 15/05 năm Đinh Mùi)",
        "venue": "Nhà hàng Sen Hồ",
        "city": null,
        "schedule": [
          {
            "label": "Đón khách",
            "time": "08:30"
          },
          {
            "label": "Lễ thành hôn",
            "time": "09:00"
          },
          {
            "label": "Khai tiệc",
            "time": "10:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Nhà hàng Sen Hồ",
          "address": "Số 88 Võ Nguyên Giáp, Sơn Trà, Đà Nẵng",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Trưởng Nam",
          "text": "Anh muốn cùng em đi qua thật nhiều mùa hạ.",
          "image": "./assets/img/image2.jpg",
          "imageAlt": "Chú rể Đức Anh"
        },
        "bride": {
          "role": "Út Nữ",
          "text": "Có anh, mùa hè nào cũng trong xanh.",
          "image": "./assets/img/image3.jpg",
          "imageAlt": "Cô dâu Thanh Hà"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/image17.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/image11.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/image24-portrait.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/image7.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/image16-portrait.jpg",
        "gallery": [
          "./assets/img/image17.jpg",
          "./assets/img/image11.jpg",
          "./assets/img/image10.jpg",
          "./assets/img/image12.jpg",
          "./assets/img/image15-portrait.jpg",
          "./assets/img/image16-portrait.jpg",
          "./assets/img/image4.jpg",
          "./assets/img/image5.jpg",
          "./assets/img/image9.jpg",
          "./assets/img/image7.jpg",
          "./assets/img/image19.jpg",
          "./assets/img/image23-portrait.jpg",
          "./assets/img/image24-portrait.jpg",
          "./assets/img/image3.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/image16-portrait.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/image10.jpg",
          "./assets/img/image4.jpg",
          "./assets/img/image9.jpg",
          "./assets/img/image5.jpg"
        ],
        "calendar": null,
        "thanks": "./assets/img/image7.jpg"
      },
      "gift": {
        "groom": {
          "holder": "PHAM DUC ANH",
          "bank": "MB Bank",
          "accountNumber": "0886123456789",
          "qr": "./assets/img/qr-groom.png"
        },
        "bride": {
          "holder": "LE THANH HA",
          "bank": "ACB",
          "accountNumber": "24681357",
          "qr": "./assets/img/qr-bride.png"
        }
      },
      "music": {
        "audio": "./assets/music/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": ""
      }
    }
  },
  {
    "id": "wek-thu",
    "name": "Thu · Cúc Vàng",
    "tagline": "Xanh xô thơm thanh nhã, cúc và lá phong",
    "description": "Bộ thiệp mùa thu trên phong bì giấy kem cành lá xanh xô thơm, dấu sáp ngà. Cùng bố cục bộ Bốn mùa, hợp tiệc cưới cuối năm.",
    "tags": [
      "Bốn mùa",
      "Cổ điển"
    ],
    "colors": [
      "#5c6a55",
      "#dee3dd",
      "#fcf8f3"
    ],
    "price": 399000,
    "views": 3120,
    "badge": "Bán chạy",
    "url": "invitations/wek-thu/index.html",
    "poster": "invitations/wek-thu/assets/img/gallery-image11.jpg",
    "preview": {
      "openSelector": "#gate-seal",
      "openDelay": 3200
    },
    "features": [
      "Cổng phong bì dập nổi, dấu sáp",
      "Hero poster tạp chí",
      "Album lưới tạp chí",
      "Đếm ngày trên lịch cổ điển",
      "Vé mừng cưới lật mã QR",
      "Lời chúc trong phong bì"
    ],
    "editor": {
      "sections": {
        "couple": "top",
        "cover": "top",
        "letter": "#letter",
        "album": "#album",
        "event": "#info",
        "places": "#info",
        "countdown": "#countdown",
        "story": null,
        "gift": "#gift",
        "thanks": "footer.thanks",
        "settings": "top"
      },
      "max": {
        "countdown": 4
      }
    },
    "data": {
      "schemaVersion": 2,
      "theme": "thu",
      "site": {
        "title": "{groom} & {bride} - Wedding Invitation",
        "description": "Thiệp mời cưới {groom} & {bride} — {dateHuman}."
      },
      "couple": {
        "groom": {
          "name": "Hoàng Long",
          "parents": {
            "father": "Vũ Minh Tuấn",
            "mother": "Hoàng Thị Lan"
          },
          "address": [
            "Số 12 Phan Đình Phùng,",
            "Quận Ba Đình, Hà Nội"
          ]
        },
        "bride": {
          "name": "Bảo Anh",
          "parents": {
            "father": "Đặng Văn Khoa",
            "mother": "Trịnh Thị Nga"
          },
          "address": [
            "Số 31 Hàng Bông,",
            "Quận Hoàn Kiếm, Hà Nội"
          ]
        }
      },
      "event": {
        "date": "2027-10-16",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 17/09 năm Đinh Mùi)",
        "venue": "Trung tâm hội nghị Cốm Vòng",
        "city": null,
        "schedule": [
          {
            "label": "Đón khách",
            "time": "08:30"
          },
          {
            "label": "Lễ thành hôn",
            "time": "09:00"
          },
          {
            "label": "Khai tiệc",
            "time": "10:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Trung tâm hội nghị Cốm Vòng",
          "address": "Số 2 Trần Quang Khải, Hoàn Kiếm, Hà Nội",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Trưởng Nam",
          "text": "Mùa thu năm ấy anh gặp em, và chọn em cho mọi mùa sau.",
          "image": "./assets/img/story-groom.jpg",
          "imageAlt": "Chú rể Hoàng Long"
        },
        "bride": {
          "role": "Út Nữ",
          "text": "Em thương anh, như lá vàng thương gió thu.",
          "image": "./assets/img/story-bride.jpg",
          "imageAlt": "Cô dâu Bảo Anh"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/gallery-image11.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/gallery-image8.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/gallery-image15.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/hero-hero3.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/gallery-image9.jpg",
        "gallery": [
          "./assets/img/gallery-image1.jpg",
          "./assets/img/gallery-image2.jpg",
          "./assets/img/gallery-image3.jpg",
          "./assets/img/gallery-image4.jpg",
          "./assets/img/gallery-image5.jpg",
          "./assets/img/gallery-image6.jpg",
          "./assets/img/gallery-image7.jpg",
          "./assets/img/gallery-image8.jpg",
          "./assets/img/gallery-image9.jpg",
          "./assets/img/gallery-image10.jpg",
          "./assets/img/gallery-image11.jpg",
          "./assets/img/gallery-image12.jpg",
          "./assets/img/gallery-image13.jpg",
          "./assets/img/gallery-image14.jpg",
          "./assets/img/gallery-image15.jpg",
          "./assets/img/gallery-image16.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/gallery-image9.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/gallery-image2.jpg",
          "./assets/img/gallery-image3.jpg",
          "./assets/img/gallery-image4.jpg",
          "./assets/img/gallery-image5.jpg"
        ],
        "calendar": null,
        "thanks": "./assets/img/hero-hero3.jpg"
      },
      "gift": {
        "groom": {
          "holder": "VU HOANG LONG",
          "bank": "BIDV",
          "accountNumber": "12510000987654",
          "qr": "./assets/img/qr-groom.png"
        },
        "bride": {
          "holder": "DANG BAO ANH",
          "bank": "VPBank",
          "accountNumber": "190288776655",
          "qr": "./assets/img/qr-bride.png"
        }
      },
      "music": {
        "audio": "./assets/music/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": ""
      }
    }
  },
  {
    "id": "wek-dong",
    "name": "Đông · Mai Trắng",
    "tagline": "Tím mận dập nổi sang trọng, mai trắng và tuyết",
    "description": "Bộ thiệp mùa đông trên phong bì tím mận dập nổi hoa, dấu sáp ngà, tuyết rơi nhẹ. Cùng bố cục bộ Bốn mùa.",
    "tags": [
      "Bốn mùa",
      "Sang trọng"
    ],
    "colors": [
      "#5a3343",
      "#ede0e5",
      "#f8f9fc"
    ],
    "price": 399000,
    "views": 1764,
    "url": "invitations/wek-dong/index.html",
    "poster": "invitations/wek-dong/assets/img/image14.jpg",
    "preview": {
      "openSelector": "#gate-seal",
      "openDelay": 3200
    },
    "features": [
      "Cổng phong bì dập nổi, dấu sáp",
      "Hero poster tạp chí",
      "Album lưới tạp chí",
      "Đếm ngày trên lịch cổ điển",
      "Vé mừng cưới lật mã QR",
      "Lời chúc trong phong bì"
    ],
    "editor": {
      "sections": {
        "couple": "top",
        "cover": "top",
        "letter": "#letter",
        "album": "#album",
        "event": "#info",
        "places": "#info",
        "countdown": "#countdown",
        "story": null,
        "gift": "#gift",
        "thanks": "footer.thanks",
        "settings": "top"
      },
      "max": {
        "countdown": 4
      }
    },
    "data": {
      "schemaVersion": 2,
      "theme": "dong",
      "site": {
        "title": "{groom} & {bride} - Wedding Invitation",
        "description": "Thiệp mời cưới {groom} & {bride} — {dateHuman}."
      },
      "couple": {
        "groom": {
          "name": "Gia Huy",
          "parents": {
            "father": "Bùi Thanh Sơn",
            "mother": "Lý Thị Hoa"
          },
          "address": [
            "Số 7 Trần Hưng Đạo,",
            "Phường 1, Đà Lạt"
          ]
        },
        "bride": {
          "name": "Khánh Linh",
          "parents": {
            "father": "Phan Văn Nam",
            "mother": "Võ Thị Yến"
          },
          "address": [
            "Số 15 Hùng Vương,",
            "Phường 9, Đà Lạt"
          ]
        }
      },
      "event": {
        "date": "2027-01-09",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 02/12 năm Bính Ngọ)",
        "venue": "Khách sạn Đồi Thông",
        "city": null,
        "schedule": [
          {
            "label": "Đón khách",
            "time": "08:30"
          },
          {
            "label": "Lễ thành hôn",
            "time": "09:00"
          },
          {
            "label": "Khai tiệc",
            "time": "10:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Khách sạn Đồi Thông",
          "address": "Số 1 Phù Đổng Thiên Vương, Đà Lạt, Lâm Đồng",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Trưởng Nam",
          "text": "Mùa đông bên em chẳng bao giờ lạnh.",
          "image": "./assets/img/image18.jpg",
          "imageAlt": "Chú rể Gia Huy"
        },
        "bride": {
          "role": "Út Nữ",
          "text": "Anh là hơi ấm em muốn giữ suốt đời.",
          "image": "./assets/img/image19.jpg",
          "imageAlt": "Cô dâu Khánh Linh"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/image14.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/image13.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/image20.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/couple-intro.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/image21.jpg",
        "gallery": [
          "./assets/img/image14.jpg",
          "./assets/img/image13.jpg",
          "./assets/img/image20.jpg",
          "./assets/img/image21.jpg",
          "./assets/img/image6.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image23-portrait.jpg",
          "./assets/img/image2.jpg",
          "./assets/img/image18.jpg",
          "./assets/img/image19.jpg",
          "./assets/img/thanks.jpg",
          "./assets/img/couple-intro.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/image21.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/image6.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image1.jpg",
          "./assets/img/image23-portrait.jpg"
        ],
        "calendar": null,
        "thanks": "./assets/img/couple-intro.jpg"
      },
      "gift": {
        "groom": {
          "holder": "BUI GIA HUY",
          "bank": "Agribank",
          "accountNumber": "5300205123456",
          "qr": "./assets/img/qr-groom.png"
        },
        "bride": {
          "holder": "PHAN KHANH LINH",
          "bank": "Sacombank",
          "accountNumber": "060123456789",
          "qr": "./assets/img/qr-bride.png"
        }
      },
      "music": {
        "audio": "./assets/music/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": ""
      }
    }
  },
  {
    "id": "wed-rose",
    "name": "Rose Bordeaux",
    "tagline": "Đỏ rượu vang, phong bì giấy thủ công và dấu sáp hoa hồng",
    "description": "Thiệp tông đỏ rượu vang cổ điển. Phong bì giấy thủ công cùng màu, dấu sáp hoa hồng; mở phong bì thì lá thư rút ra và bay vòng như sao chổi rồi đập vào phong bì để lộ thiệp.",
    "tags": [
      "Cổ điển",
      "Sang trọng"
    ],
    "colors": [
      "#4e0707",
      "#c9a227",
      "#fbf6ec"
    ],
    "price": 499000,
    "views": 4210,
    "badge": "Cao cấp",
    "url": "invitations/wed-rose/index.html",
    "poster": "invitations/wed-rose/assets/img/hero1.jpg",
    "preview": {
      "openSelector": "#envelope",
      "openDelay": 5600
    },
    "features": [
      "Phong bì giấy thủ công, dấu sáp hồng",
      "Lá thư bay kiểu sao chổi",
      "Cánh hoa hồng rơi",
      "Album ảnh",
      "Mừng cưới QR",
      "Gửi lời chúc"
    ],
    "editor": {
      "sections": {
        "couple": "section.invite@0",
        "cover": "top",
        "letter": "section@1",
        "album": "section@2",
        "event": "section.invite@0",
        "places": ".wishes-map-section",
        "countdown": "section@4",
        "story": null,
        "gift": null,
        "thanks": null,
        "settings": "top"
      },
      "max": {
        "cover": 2,
        "countdown": 4
      },
      "hide": [
        "couple.address"
      ]
    },
    "data": {
      "schemaVersion": 2,
      "theme": null,
      "site": {
        "title": "Thiệp Cưới — {groom} & {bride} | {dateCompact}",
        "description": "{groom} & {bride} — {dateHuman}, {venue}, {city}."
      },
      "couple": {
        "groom": {
          "name": "Hoàng Vinh",
          "parents": {
            "father": "Nguyễn Văn Hùng",
            "mother": "Trần Thị Lan"
          },
          "address": [
            "Số 96 Nguyễn Vân Bình,",
            "Yên Bắc Duy Tiên Hà Nam"
          ]
        },
        "bride": {
          "name": "Nguyễn Nhung",
          "parents": {
            "father": "Nguyễn Văn Hùng",
            "mother": "Trần Thị Lan"
          },
          "address": [
            "Số 96 Nguyễn Vân Bình,",
            "Yên Bắc Duy Tiên Hà Nam"
          ]
        }
      },
      "event": {
        "date": "2026-12-25",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 15/9 Bính Ngọ)",
        "venue": "GEM Center",
        "city": "Hà Nam",
        "schedule": [
          {
            "label": "Đón khách",
            "time": "17:00"
          },
          {
            "label": "Khai tiệc",
            "time": "18:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Chú rể",
          "address": "Số 96 Nguyễn Vân Bình, Yên Bắc, Duy Tiên, Hà Nam",
          "mapUrl": ""
        },
        {
          "side": "bride",
          "label": "Cô dâu",
          "address": "Số 96 Nguyễn Vân Bình, Yên Bắc, Duy Tiên, Hà Nam",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Chú rể",
          "text": "Gặp em, mọi con đường anh đi đều có điểm đến.",
          "image": "./assets/img/groom.jpg",
          "imageAlt": "Chú rể Hoàng Vinh"
        },
        "bride": {
          "role": "Cô dâu",
          "text": "Anh là bình yên của em, hôm nay và mãi mãi.",
          "image": "./assets/img/bride.jpg",
          "imageAlt": "Cô dâu Nguyễn Nhung"
        }
      },
      "timeline": [
        {
          "year": "2021",
          "title": "Gặp nhau",
          "text": "Một chiều thu Hà Nội, quán cà phê nhỏ trên phố Nguyễn Hữu Huân, và một cuốn sách để quên.",
          "image": "./assets/img/image2.jpg"
        },
        {
          "year": "2023",
          "title": "Cùng đi xa",
          "text": "Chuyến Đà Lạt đầu tiên, chiếc xe máy cũ và một cơn mưa bất chợt. Từ hôm đó mọi kế hoạch đều có hai người.",
          "image": "./assets/img/image3.jpg"
        },
        {
          "year": "2024",
          "title": "Lời cầu hôn",
          "text": "Dưới ánh đèn thành phố, một câu hỏi giản dị và một cái gật đầu đầy nước mắt.",
          "image": "./assets/img/image4.jpg"
        },
        {
          "year": "2026",
          "title": "Về chung một nhà",
          "text": "Và rất mong có bạn ở đó, cùng chứng kiến khoảnh khắc này.",
          "image": "./assets/img/image5.jpg"
        }
      ],
      "images": {
        "envelope": "./assets/icon/couple.png",
        "heroSlides": [
          {
            "src": "./assets/img/hero1.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/hero2.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/hero3.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/hero4.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/image1.jpg",
        "gallery": [
          "./assets/img/image2.jpg",
          "./assets/img/image3.jpg",
          "./assets/img/image4.jpg",
          "./assets/img/image5.jpg",
          "./assets/img/image6.jpg",
          "./assets/img/image7.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image9.jpg",
          "./assets/img/image10.jpg",
          "./assets/img/image11.jpg"
        ],
        "countdownMain": {
          "src": "",
          "alt": ""
        },
        "countdown": [
          "./assets/img/hero1.jpg",
          "./assets/img/hero2.jpg",
          "./assets/img/hero3.jpg",
          "./assets/img/hero4.jpg"
        ],
        "calendar": "./assets/img/hero3.jpg",
        "thanks": null
      },
      "gift": {
        "groom": null,
        "bride": null
      },
      "music": {
        "audio": "./assets/sound/vaycuoi.mp3",
        "icon": "./assets/icon/music-note.png"
      },
      "rsvp": {
        "endpoint": null
      }
    }
  },
  {
    "id": "wek-1",
    "name": "Ivory Leaf",
    "tagline": "Trắng ngà và vàng đồng, phong bì giấy thủ công",
    "description": "Thiệp tối giản tông trắng ngà và vàng đồng. Phong bì giấy thủ công vàng đồng có cành hồng vẽ nét trắng, dấu sáp hoa hồng; lá thư bay kiểu sao chổi khi mở thiệp.",
    "tags": [
      "Tối giản",
      "Cổ điển"
    ],
    "colors": [
      "#a98c63",
      "#f6f1e7",
      "#5e4314"
    ],
    "price": 299000,
    "views": 2890,
    "url": "invitations/wek-1/index.html",
    "poster": "invitations/wek-1/assets/img/hero1.jpg",
    "preview": {
      "openSelector": "#open-invitation",
      "openDelay": 5400
    },
    "features": [
      "Phong bì vàng đồng, dấu sáp hồng",
      "Lá thư bay kiểu sao chổi",
      "Thư tỏ tình",
      "Album ảnh",
      "Mừng cưới QR",
      "Gửi lời chúc"
    ],
    "editor": {
      "sections": {
        "couple": "[data-family=\"groom-father\"]",
        "cover": "top",
        "letter": ".love-section",
        "album": ".moments-section",
        "event": ".info-section",
        "places": ".info-section",
        "countdown": ".countdown-section",
        "story": null,
        "gift": ".gift-section",
        "thanks": null,
        "settings": "top"
      },
      "max": {
        "cover": 3,
        "countdown": 4
      },
      "hide": [
        "couple.address",
        "places.label"
      ]
    },
    "data": {
      "schemaVersion": 2,
      "theme": null,
      "site": {
        "title": "Phùng Vinh - Phương Nhung",
        "description": ""
      },
      "couple": {
        "groom": {
          "name": "Phùng Vinh",
          "parents": {
            "father": "Ông Phùng Văn Thiết",
            "mother": "Bà Hoàng Thị Thuý"
          },
          "address": []
        },
        "bride": {
          "name": "Phương Nhung",
          "parents": {
            "father": "Ông Nguyễn Đức Châu",
            "mother": "Bà Nguyễn Thị Lan"
          },
          "address": []
        }
      },
      "event": {
        "date": null,
        "time": null,
        "countdownTime": null,
        "lunarDate": null,
        "venue": null,
        "city": null,
        "schedule": [],
        "ceremonies": {
          "groom": {
            "date": "2026-11-25",
            "time": "16:30",
            "arrival": "16:00",
            "ceremony": "16:30",
            "banquet": "16:30"
          },
          "bride": {
            "date": "2026-11-24",
            "time": "09:30",
            "arrival": "09:00",
            "ceremony": "09:30",
            "banquet": "12:00"
          }
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Nhà trai",
          "address": "Tại Nhà riêng - Xóm Cổ Phương, xã Trùng Khánh, Tỉnh Cao Bằng",
          "mapUrl": "https://www.google.com/maps/place/22%C2%B047'06.9%22N+106%C2%B030'33.3%22E/@22.7857062,106.508718,17.75z/data=!4m4!3m3!8m2!3d22.785245!4d106.509246?entry=ttu&g_ep=EgoyMDI2MTAyOC4wIKXMDSoASAFQAw%3D%3D"
        },
        {
          "side": "bride",
          "label": "Nhà gái",
          "address": "Đình Quan Nha Tổ dân phố Quan Nha- phường Duy Tiên- tỉnh Ninh Bình",
          "mapUrl": "https://www.google.com/maps/search/?api=1&query=20.63713836669922,105.98127746582031"
        }
      ],
      "stories": {
        "groom": {
          "role": "Chú rể",
          "text": "Anh từng nghĩ hạnh phúc còn xa lắm. Cho đến ngày gặp em.",
          "image": "./assets/img/gallery-optimized/image8.jpg",
          "imageAlt": "Chú rể Hoàng Vinh"
        },
        "bride": {
          "role": "Cô dâu",
          "text": "Chỉ cần một người nắm tay em mỗi sáng thức dậy. Và người ấy, hóa ra, chính là anh.",
          "image": "./assets/img/gallery-optimized/image10.jpg",
          "imageAlt": "Cô dâu Nguyễn Nhung"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/hero-optimized/hero1.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/hero-optimized/hero2.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/hero-optimized/hero3.jpg",
            "alt": "Ảnh cưới 3"
          }
        ],
        "introduction": null,
        "gallery": [
          "./assets/img/gallery-optimized/image1.jpg",
          "./assets/img/gallery-optimized/image2.jpg",
          "./assets/img/gallery-optimized/image3.jpg",
          "./assets/img/gallery-optimized/image4.jpg",
          "./assets/img/gallery-optimized/image5.jpg",
          "./assets/img/gallery-optimized/image6.jpg",
          "./assets/img/gallery-optimized/image7.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/image18.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/hero-optimized/hero1.jpg",
          "./assets/img/hero-optimized/hero2.jpg",
          "./assets/img/hero-optimized/hero3.jpg",
          "./assets/img/hero-optimized/hero4.jpg"
        ],
        "calendar": null,
        "thanks": null
      },
      "gift": {
        "groom": {
          "holder": "PHUNG VAN VINH",
          "bank": "VIB",
          "accountNumber": "044871214",
          "qr": "./assets/img/groom-qr.jpg"
        },
        "bride": {
          "holder": "NGUYEN THI NHUNG",
          "bank": "BIDV",
          "accountNumber": "1280750882",
          "qr": "./assets/img/bride-qr.jpg"
        }
      },
      "music": {
        "audio": "./assets/sound/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": "https://script.google.com/macros/s/AKfycbxojB-5_Pcyp8hBP5q0hm64PLmEYidO4nokolSOIzcuagisBGbb2Dv4qsi7zhujJOo/exec"
      }
    }
  },
  {
    "id": "wek-2",
    "name": "Starlight",
    "tagline": "Xanh đêm, phong bì nhung và sao rơi",
    "description": "Thiệp xanh đêm với sao rơi lấp lánh. Cổng là phong bì nhung xanh hoa dập nổi nhẹ, dấu sáp vàng; chạm dấu sáp, 4 cánh phong bì từ từ mở ra.",
    "tags": [
      "Hiện đại",
      "Sang trọng"
    ],
    "colors": [
      "#26245e",
      "#d8b26a",
      "#f7f3ea"
    ],
    "price": 449000,
    "views": 2275,
    "url": "invitations/wek-2/index.html",
    "poster": "invitations/wek-2/assets/img/hero-optimized/hero1.jpg",
    "preview": {
      "openSelector": "#op-open",
      "openDelay": 3600
    },
    "features": [
      "Cổng phong bì nhung, dấu sáp vàng",
      "Sao rơi lấp lánh",
      "Album ảnh",
      "Mừng cưới QR",
      "Gửi lời chúc"
    ],
    "editor": {
      "sections": {
        "couple": ".introduce",
        "cover": "top",
        "letter": ".introduce",
        "album": "#album",
        "event": "#journey",
        "places": "#journey",
        "countdown": "#countdown",
        "story": null,
        "gift": "#gift",
        "thanks": null,
        "settings": "top"
      },
      "dateFrom": "ceremonies",
      "max": {
        "cover": 3,
        "countdown": 4
      },
      "hide": [
        "couple.address"
      ]
    },
    "data": {
      "schemaVersion": 2,
      "theme": null,
      "site": {
        "title": "Phùng Vinh - Hồng Nhung",
        "description": "Thiệp mời chung vui ngày cưới của chúng mình."
      },
      "couple": {
        "groom": {
          "name": "Phùng Vinh",
          "parents": {
            "father": "Ông Phùng Văn Thiết",
            "mother": "Bà Hoàng Thị Thuý"
          },
          "address": []
        },
        "bride": {
          "name": "Phương Nhung",
          "parents": {
            "father": "Ông Nguyễn Đức Châu",
            "mother": "Bà Nguyễn Thị Lan"
          },
          "address": []
        }
      },
      "event": {
        "date": null,
        "time": null,
        "countdownTime": null,
        "lunarDate": null,
        "venue": null,
        "city": null,
        "schedule": [],
        "ceremonies": {
          "groom": {
            "date": "2026-12-25",
            "time": "16:30",
            "arrival": "16:00",
            "ceremony": "16:30",
            "banquet": "16:30"
          },
          "bride": {
            "date": "2026-12-24",
            "time": "09:30",
            "arrival": "09:00",
            "ceremony": "09:30",
            "banquet": "12:00"
          }
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Nhà trai",
          "address": "Tại Nhà riêng - Xóm Cổ Phương, xã Trùng Khánh, Tỉnh Cao Bằng",
          "mapUrl": "https://www.google.com/maps/place/22%C2%B047'06.9%22N+106%C2%B030'33.3%22E/@22.7857062,106.508718,17.75z/data=!4m4!3m3!8m2!3d22.785245!4d106.509246?entry=ttu&g_ep=EgoyMDI2MTAyOC4wIKXMDSoASAFQAw%3D%3D"
        },
        {
          "side": "bride",
          "label": "Nhà gái",
          "address": "Đình Quan Nha Tổ dân phố Quan Nha- phường Duy Tiên- tỉnh Ninh Bình",
          "mapUrl": "https://www.google.com/maps/search/?api=1&query=20.63713836669922,105.98127746582031"
        }
      ],
      "stories": {
        "groom": {
          "role": "Chú rể",
          "text": "Anh từng nghĩ hạnh phúc còn xa lắm. Cho đến ngày gặp em.",
          "image": "./assets/img/hero-optimized/hero1.jpg",
          "imageAlt": "Chú rể Phùng Vinh"
        },
        "bride": {
          "role": "Cô dâu",
          "text": "Chỉ cần một người nắm tay em mỗi sáng thức dậy. Và người ấy, hóa ra, chính là anh.",
          "image": "./assets/img/hero-optimized/hero3.jpg",
          "imageAlt": "Cô dâu Phương Nhung"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/hero-optimized/hero1.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/hero-optimized/hero2.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/hero-optimized/hero3.jpg",
            "alt": "Ảnh cưới 3"
          }
        ],
        "introduction": "./assets/img/hero-optimized/hero2.jpg",
        "gallery": [
          "./assets/img/gallery-optimized/image1.jpg",
          "./assets/img/gallery-optimized/image2.jpg",
          "./assets/img/gallery-optimized/image3.jpg",
          "./assets/img/gallery-optimized/image4.jpg",
          "./assets/img/gallery-optimized/image5.jpg",
          "./assets/img/gallery-optimized/image6.jpg",
          "./assets/img/gallery-optimized/image7.jpg",
          "./assets/img/gallery-optimized/image8.jpg",
          "./assets/img/gallery-optimized/image9.jpg",
          "./assets/img/gallery-optimized/image10.jpg",
          "./assets/img/gallery-optimized/image11.jpg",
          "./assets/img/gallery-optimized/image12.jpg",
          "./assets/img/gallery-optimized/image13.jpg",
          "./assets/img/gallery-optimized/image14.jpg",
          "./assets/img/gallery-optimized/image15.jpg",
          "./assets/img/gallery-optimized/image16.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/gallery-optimized/image7.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/hero-optimized/hero1.jpg",
          "./assets/img/hero-optimized/hero2.jpg",
          "./assets/img/hero-optimized/hero3.jpg",
          "./assets/img/hero-optimized/hero4.jpg"
        ],
        "calendar": null,
        "thanks": null
      },
      "gift": {
        "groom": {
          "holder": "PHUNG VAN VINH",
          "bank": "VIB",
          "accountNumber": "044871214",
          "qr": "./assets/img/groom-qr.jpg"
        },
        "bride": {
          "holder": "NGUYEN THI NHUNG",
          "bank": "BIDV",
          "accountNumber": "1280750882",
          "qr": "./assets/img/bride-qr.jpg"
        }
      },
      "music": {
        "audio": "./assets/sound/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": "https://script.google.com/macros/s/AKfycbxojB-5_Pcyp8hBP5q0hm64PLmEYidO4nokolSOIzcuagisBGbb2Dv4qsi7zhujJOo/exec"
      }
    }
  },
  {
    "id": "wek-hs1",
    "name": "Daisy Garden",
    "tagline": "Đỏ rượu và cúc hoạ mi, chữ cọ khô",
    "description": "Thiệp cúc hoạ mi tươi tắn, chữ viết cọ khô và hoa cúc rơi. Cổng là phong bì đỏ rượu hoa lan dập nổi nhẹ, dấu sáp vàng hoa lan.",
    "tags": [
      "Pastel",
      "Tối giản"
    ],
    "colors": [
      "#661624",
      "#f3ecdf",
      "#ffffff"
    ],
    "price": 349000,
    "views": 3540,
    "url": "invitations/wek-hs1/index.html",
    "poster": "invitations/wek-hs1/assets/img/image17.jpg",
    "preview": {
      "openSelector": "#gate-seal",
      "openDelay": 3000
    },
    "features": [
      "Cổng phong bì đỏ rượu, dấu sáp vàng",
      "Cúc hoạ mi rơi",
      "Album ảnh",
      "Mừng cưới QR",
      "Gửi lời chúc"
    ],
    "editor": {
      "sections": {
        "couple": "#info",
        "cover": "top",
        "letter": "#letter",
        "album": "#reel",
        "event": "#info",
        "places": "#venue-name",
        "countdown": ".countdown",
        "story": null,
        "gift": ".gift",
        "thanks": "#thanks-text",
        "settings": "top"
      },
      "max": {
        "countdown": 4
      }
    },
    "data": {
      "schemaVersion": 2,
      "theme": null,
      "site": {
        "title": "{groom} & {bride} - Wedding Invitation",
        "description": "Thiệp mời cưới {groom} & {bride} — {dateHuman}."
      },
      "couple": {
        "groom": {
          "name": "Hoàng Nam",
          "parents": {
            "father": "Nguyễn Văn Hùng",
            "mother": "Trần Thị Lan"
          },
          "address": [
            "Số 96 Nguyễn Vân Bình,",
            "Yên Bắc Duy Tiên Hà Nam"
          ]
        },
        "bride": {
          "name": "Nguyễn Hoài",
          "parents": {
            "father": "Lê Văn Bình",
            "mother": "Phạm Thị Mai"
          },
          "address": [
            "Số 213 Nguyễn Hữu Tiến,",
            "Đồng Văn Duy Tiên Hà Nam"
          ]
        }
      },
      "event": {
        "date": "2026-12-19",
        "time": "10:30",
        "countdownTime": "09:00",
        "lunarDate": "(Tức ngày 19/11 Bính Ngọ)",
        "venue": "Tư gia họ nhà trai",
        "city": null,
        "schedule": [
          {
            "label": "Lễ thành hôn",
            "time": "09:00"
          },
          {
            "label": "Đón khách",
            "time": "17:00"
          },
          {
            "label": "Khai tiệc",
            "time": "18:30"
          }
        ],
        "ceremonies": {
          "groom": null,
          "bride": null
        }
      },
      "locations": [
        {
          "side": "groom",
          "label": "Tư gia họ nhà trai",
          "address": "Số 213 Nguyễn Hữu Tiến, Đồng Văn Duy Tiên Hà Nam",
          "mapUrl": ""
        }
      ],
      "stories": {
        "groom": {
          "role": "Trưởng Nam",
          "text": "Tình yêu không chỉ là lời nói, mà là cách chúng ta cùng bước đi qua những năm tháng.",
          "image": "./assets/img/image2.jpg",
          "imageAlt": "Chú rể Hoàng Nam"
        },
        "bride": {
          "role": "Út Nữ",
          "text": "Em chọn cùng anh viết tiếp chương hạnh phúc nhất đời mình.",
          "image": "./assets/img/image3.jpg",
          "imageAlt": "Cô dâu"
        }
      },
      "timeline": [],
      "images": {
        "envelope": null,
        "heroSlides": [
          {
            "src": "./assets/img/image17.jpg",
            "alt": "Ảnh cưới 1"
          },
          {
            "src": "./assets/img/image12.jpg",
            "alt": "Ảnh cưới 2"
          },
          {
            "src": "./assets/img/image21.jpg",
            "alt": "Ảnh cưới 3"
          },
          {
            "src": "./assets/img/thanks.jpg",
            "alt": "Ảnh cưới 4"
          }
        ],
        "introduction": "./assets/img/couple-intro.jpg",
        "gallery": [
          "./assets/img/image4.jpg",
          "./assets/img/image5.jpg",
          "./assets/img/image6.jpg",
          "./assets/img/image7.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image9.jpg",
          "./assets/img/image10.jpg",
          "./assets/img/image11.jpg",
          "./assets/img/image12.jpg",
          "./assets/img/image13.jpg",
          "./assets/img/image16-portrait.jpg",
          "./assets/img/image23-portrait.jpg",
          "./assets/img/image14.jpg",
          "./assets/img/image15-portrait.jpg",
          "./assets/img/image24-portrait.jpg"
        ],
        "countdownMain": {
          "src": "./assets/img/image10.jpg",
          "alt": "Ảnh cưới"
        },
        "countdown": [
          "./assets/img/image4.jpg",
          "./assets/img/image6.jpg",
          "./assets/img/image8.jpg",
          "./assets/img/image5.jpg"
        ],
        "calendar": null,
        "thanks": "./assets/img/thanks.jpg"
      },
      "gift": {
        "groom": {
          "holder": "",
          "bank": "",
          "accountNumber": "1234567890",
          "qr": ""
        },
        "bride": null
      },
      "music": {
        "audio": "./assets/music/vaycuoi.mp3",
        "icon": null
      },
      "rsvp": {
        "endpoint": ""
      }
    }
  }
] $catalog$::jsonb)
 LOOP
    INSERT INTO templates(code,name,description,thumbnail_url,base_price,tagline,tags,colors,features,badge,view_count)
    VALUES(item->>'id',item->>'name',item->>'description',item->>'poster',(item->>'price')::numeric,
        item->>'tagline',ARRAY(SELECT jsonb_array_elements_text(item->'tags')),
        ARRAY(SELECT jsonb_array_elements_text(item->'colors')),ARRAY(SELECT jsonb_array_elements_text(item->'features')),
        item->>'badge',(item->>'views')::bigint)
    ON CONFLICT(code) WHERE NOT deleted_flag DO NOTHING RETURNING id INTO tid;
    CONTINUE WHEN tid IS NULL;
    prefix := regexp_replace(item->>'url','[^/]+$','');
    INSERT INTO template_versions(template_id,version_no,storage_prefix,public_base_url,manifest,default_data,status)
    VALUES(tid,1,prefix,'/'||prefix,jsonb_build_object('preview',item->'preview','editor',item->'editor'),item->'data','READY')
    RETURNING id INTO vid;
    UPDATE templates SET current_version_id=vid,status='ACTIVE' WHERE id=tid;
 END LOOP;
END $seed$;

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
SELECT current_database() AS database_name,
       (SELECT count(*) FROM pg_tables WHERE schemaname='public') AS tables,
       (SELECT count(*) FROM public.templates) AS templates,
       (SELECT count(*) FROM public.plans) AS plans;
