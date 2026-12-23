-- PostgreSQL local/dev. Mở Query Tool trên database postgres bằng tài khoản postgres.
-- Bật Auto-commit. Chạy riêng từng khối bằng cách bôi đen và nhấn F5.
-- Khối 1 giữ nguyên mật khẩu nếu role đã tồn tại.
DO $dev$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'thiepcuoi') THEN
        CREATE ROLE thiepcuoi LOGIN PASSWORD 'thiepcuoi'
            NOSUPERUSER NOCREATEDB NOCREATEROLE;
    END IF;
END
$dev$;

-- Khối 2 chạy riêng, ngoài transaction. Bỏ qua nếu database đã có.
CREATE DATABASE thiepcuoi OWNER thiepcuoi ENCODING 'UTF8' TEMPLATE template0;
