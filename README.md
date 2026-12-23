# wedding-solution

Spring Boot 3.5.7, Java 21, Maven, PostgreSQL, JDBC, Flyway, Spring Security và Thymeleaf.
Mã nguồn nằm trong `com.invitation`. Controller gọi Facade, Facade quản lý transaction và gọi Business, Business gọi DAO.

## Chạy cục bộ

1. Chuẩn bị PostgreSQL và database trống. Mặc định ứng dụng kết nối tới `localhost:5432/thiepcuoi` với user và password cùng là `thiepcuoi`. Có thể đặt `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` để dùng kết nối khác.
2. Chạy `mvn spring-boot:run`. Flyway tự áp dụng [các migration V4–V7](src/main/resources/db/migration). Với DB đã có bảng, kiểm tra lịch sử Flyway và phiên bản schema trước khi chạy.
3. Mở [đăng nhập](http://localhost:8080/login). Profile dev khởi tạo `admin@thiepcuoi.local` / `admin12345` nếu chưa có email đó. Đặt `ADMIN_EMAIL`, `ADMIN_PASSWORD` trước lần chạy đầu để thay giá trị mặc định. Đổi biến môi trường sau đó không ghi đè tài khoản đã tồn tại.

Dùng `SPRING_PROFILES_ACTIVE=prod` khi triển khai. Đặt `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (Base64 chuẩn, sinh bằng `openssl rand -base64 32`). Cổng cấu hình bằng `PORT`. Token cũ trước thay đổi khóa và claim phải đăng nhập lại. Không dùng khóa và tài khoản dev cho production.

## API

Phản hồi JSON có `success`, `message`, `data`. Trang quản trị sử dụng session 30 phút và CSRF riêng.

Token không nằm trong response body. Đăng nhập đặt hai cookie `HttpOnly`, `SameSite=Strict`: `accessToken` (Path `/api`) và `refreshToken` (Path `/api/auth`). Trình duyệt tự gửi cookie, API không còn nhận header `Authorization: Bearer`. Cookie có `Secure`, riêng profile dev tắt để chạy `http://localhost`. Ghi đè bằng `AUTH_COOKIE_SECURE`.

Mọi request POST, PUT, PATCH, DELETE tới `/api/**`, kể cả đăng nhập, phải gửi header `X-XSRF-TOKEN` bằng giá trị cookie `XSRF-TOKEN`. Gọi `GET /api/auth/csrf` để lấy cookie này. Thiếu hoặc sai trả 403. Frontend và API cần cùng site (proxy hoặc rewrite `/api`).

| Phương thức | Đường dẫn | Dữ liệu và quyền |
|---|---|---|
| GET | /api/auth/csrf | Công khai. Đặt cookie XSRF-TOKEN, trả token, headerName |
| POST | /api/auth/login | email, password. Đặt cookie accessToken, refreshToken. Trả thông tin người dùng |
| POST | /api/auth/refresh | Đọc cookie refreshToken, không cần body. Đặt cookie accessToken mới theo quyền hiện tại, giữ hạn refresh ban đầu |
| POST | /api/auth/logout | Đọc cookie refreshToken, không cần body. Thu hồi mọi refresh token của tài khoản và xóa cookie |
| GET | /api/auth/me | Người dùng đăng nhập |
| PUT | /api/auth/password | currentPassword, password. Đổi mật khẩu của chính mình |
| POST | /api/auth/register | ADMIN tạo USER qua API cũ. Đã đóng đăng ký công khai |
| POST | /api/users | ADMIN gửi email, password, fullName, phone tùy chọn, role. Trả 201 và Location |
| GET | /api/users/{id} | ADMIN xem user và updateCount |
| PUT | /api/users | ADMIN gửi id, updateCount, newEmail, fullName, phone, password trống để giữ nguyên |
| PATCH | /api/users/{id}/access | ADMIN gửi role, status, updateCount |
| DELETE | /api/users/{id}?updateCount=0 | ADMIN xóa mềm theo phiên bản vừa đọc |

Access token mặc định có hạn 900 giây. Refresh token có hạn 14 ngày. Đổi email, mật khẩu hoặc quyền cũng thu hồi refresh token. Access token đã ký vẫn có quyền cũ tới khi hết hạn. Phiên web đã đăng nhập có vòng đời riêng.

## Kiểm thử

`mvn test` chạy unit test. Để chạy thêm MockMvc và Flyway, đặt `WEDDING_TEST_URL` là JDBC URL tới **DB PostgreSQL trống dành riêng cho test**, kèm `DB_USERNAME` và `DB_PASSWORD`. Test tạo dữ liệu và tài khoản quản trị thử nghiệm. Đóng gói bằng `mvn package`.

## Thiệp và dữ liệu JSON từ V7

Các truy vấn SELECT JOIN phục vụ màn hình dùng chung `repository.QueryDao`, không cần DAO riêng cho từng màn hình. Inject `QueryDao` vào Facade. SQL lấy từ SQLCreator, tham số bind bằng `Map<String, ?>`, kết quả map qua `RowMapper<T>`. `HomeFacadeImpl.getTemplateOutStanding()` là ví dụ đầy đủ cho `HomeTemplateDto`, gồm text[] và JSON preview.

| Method của QueryDao | Kết quả |
|---|---|
| `query(sql, params, mapper)` | Danh sách DTO, rỗng khi không có dòng |
| `queryOne(sql, params, mapper)` | Optional, lỗi nếu có nhiều hơn một dòng |
| `queryForScalar(sql, params, requiredType)` | Một dòng/một cột như EXISTS, COUNT. SQL NULL trả null, không có dòng là lỗi |
| `queryForList(sql, params, Dto.class)` | Danh sách DTO tự map, gồm String[] và JsonNode. DTO cần constructor rỗng và setter |
| `queryForList(sql, params)` | Danh sách Map theo nhãn cột SELECT |

Method truy vấn chỉ đọc ở Facade dùng `@ReadOnlyTransaction`. SQL là mã tin cậy của ứng dụng, không nhận SQL, tên cột hoặc ORDER BY trực tiếp từ request. Có thể truyền `null` hoặc `Map.of()` khi không có tham số. Lỗi SQL/kết nối giữ nguyên `DataAccessException` để handler hệ thống xử lý. QueryDao không tự kiểm tra quyền người dùng, Facade và Security quản lý quyền của từng API.

Toàn bộ 22 bảng có Entity, DAO interface và DAO implementation trong `src/main/java/com/invitation/repository`. Xem `package-info.java` để biết cách map JSON, khóa ghép và transaction. Các DAO mới dùng `SchemaDaoBase`, giữ nguyên `UsersDao` và `TableDaoBase` đang phục vụ xác thực. Các bảng thiếu cột quy ước dùng `JdbcEntityBase` để tránh truy vấn cột không tồn tại.

Mỗi bảng có Business interface và implementation trong `common.business`. `UserBusiness` giữ nghiệp vụ tài khoản hiện có. Các Business mới cung cấp `getById`, `getLock`, `query`, `count`, `insert` và tùy bảng có `save`, `deleteLogical` hoặc `remove`. Inject interface vào Facade. Facade quản lý transaction và kiểm tra quyền cho use case. Xem `common/business/package-info.java` để biết phạm vi sử dụng và chuyển lỗi.

Test `RepositoriesIntegrationTest` đọc đủ 22 bảng trên PostgreSQL riêng cho test, kiểm tra JSON, mảng, khóa ghép và khóa lạc quan. Chạy bằng các biến `WEDDING_TEST_URL`, `DB_USERNAME`, `DB_PASSWORD` như hướng dẫn kiểm thử ở trên.

- Database mới ưu tiên chạy Flyway. Nếu dùng pgAdmin thủ công, tạo DB bằng `database/01_create_database.sql`, sau đó chạy `database/02_schema_wedding_card_v7.sql` trên DB thiepcuoi trống. Không chạy kèm file cài V6.
- Database V6 đã có lịch sử Flyway sẽ tự lên V7 khi ứng dụng khởi động. Với V6 cài thủ công chưa có lịch sử, sao lưu rồi dùng `database/03_upgrade_v6_to_v7.sql` bằng chủ bảng.
- Sau khi cài thủ công đến V7, chỉ với schema đã kiểm tra khớp V7, đặt `SPRING_FLYWAY_BASELINE_ON_MIGRATE=true` và `SPRING_FLYWAY_BASELINE_VERSION=7` cho lần khởi động đầu rồi gỡ hai biến.
- Mỗi thiệp lưu một JSON object ở `cards.wedding_data`. JDBC truyền String qua `CAST(:weddingData AS jsonb)` và đọc bằng `rs.getString("wedding_data")`. Không serialize chuỗi lần hai. PostgreSQL có thể chuẩn hóa khoảng trắng và thứ tự khóa.
- Bản nháp chưa xuất bản có thể chưa chọn subdomain. Khi xuất bản, sao chép JSON sang `card_publications.data_snapshot`. Tra cứu công khai qua `v_public_card` theo subdomain, không đọc trực tiếp bản nháp.

Khi chạy file tạo schema bằng pgAdmin, các bảng thuộc tài khoản đang mở Query Tool. Nếu chưa tạo role thiepcuoi, chạy khối DO trong database/01_create_database.sql bằng postgres trước. Sau đó kết nối Query Tool bằng thiepcuoi để tạo schema khớp user mặc định của backend.
