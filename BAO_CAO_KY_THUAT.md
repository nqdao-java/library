# BÁO CÁO KỸ THUẬT DỰ ÁN: HỆ THỐNG WEB QUẢN LÝ SÁCH THƯ VIỆN (LIBRARY MANAGER)

**Đơn vị:** Học viện Công nghệ Bưu chính Viễn thông (PTIT)  
**Học phần:** Thực tập tốt nghiệp  
**Đề tài:** Xây dựng web quản lý sách thư viện (`libraryManager`)  
**Giảng viên hướng dẫn:** Nguyễn Mạnh Sơn  
**Sinh viên thực hiện:** Nguyễn Quang Đạo – Mã sinh viên: `K23DTCN342`  
**Thời gian:** Hà Nội – Tháng 3/2026  

---

## PHẦN 1: TÀI LIỆU KỸ THUẬT MÔ TẢ CHỨC NĂNG

### 1.1. Tổng quan công nghệ áp dụng
Hệ thống **LMS – Quản lý thư viện** được phát triển theo kiến trúc ứng dụng Web Server-Side Rendering (Monolithic Spring MVC) với bộ công nghệ thực tế trong mã nguồn:
- **Ngôn ngữ & Runtime:** Java 17 (`maven-compiler-plugin` target 17).
- **Backend Framework:** Spring Boot `4.0.5` (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-session-jdbc`, `spring-boot-starter-jdbc`, `lombok`).
- **Template Engine & Frontend:** Thymeleaf + `thymeleaf-extras-springsecurity6`, HTML5, CSS3, Bootstrap 5.3.0, Bootstrap Icons 1.11.0.
- **Cơ sở dữ liệu & Phiên làm việc:** MySQL 8.x (`com.mysql:mysql-connector-j`), Hibernate ORM (`MySQLDialect`), Spring Session JDBC lưu phiên đăng nhập trực tiếp trong MySQL.
- **Kiểm thử:** JUnit 5, Mockito (`spring-boot-starter-test`).

> **Lưu ý đồng bộ tài liệu:** So với bản đề cương khảo sát ban đầu có đề cập SQL Server và JWT, mã nguồn thực tế của dự án sử dụng **MySQL** làm hệ quản trị cơ sở dữ liệu chính và xác thực bằng **Spring Security Form Login kết hợp BCrypt + Spring Session JDBC** (hai lớp DTO `LoginRequest` và `JwtAuthResponse` hiện chỉ mang tính tham khảo/dự phòng cho mở rộng REST API, chưa gắn bộ lọc JWT).

---

### 1.2. Danh sách chức năng thực hiện

#### A. Nhóm chức năng Công khai / Độc giả (OPAC)
1. **Trang chủ & Danh mục sách (`/` và `/books`):**
   - Hiển thị danh sách đầu sách dưới dạng lưới thẻ (Bootstrap Cards) gồm: danh mục, tiêu đề, tác giả, tóm tắt.
   - Tìm kiếm đầu sách theo từ khóa (khớp không phân biệt hoa/thường trên **tiêu đề** và **tác giả**).
   - Lọc đầu sách theo **Danh mục (`categoryId`)**, giữ nguyên trạng thái bộ lọc trên giao diện.
2. **Xem chi tiết đầu sách (`/books/detail?id=...`):**
   - Hiển thị tiêu đề, tác giả, mã ISBN, mô tả tóm tắt nội dung sách.
3. **Xác thực người dùng (`/auth/login`, `/login`, `/logout`):**
   - Đăng nhập bằng tên đăng nhập và mật khẩu (được kiểm tra với hash BCrypt trong bảng `users`).
   - Tự động kiểm tra trạng thái tài khoản (`ACTIVE` mới được phép đăng nhập; `LOCKED` bị từ chối).
   - Điều hướng sau đăng nhập theo vai trò và hỗ trợ đăng xuất an toàn qua POST + CSRF token.

#### B. Nhóm chức năng Quản trị & Thủ thư (`/admin/**`)
4. **Bảng điều khiển tổng quan (`/admin/home`, `/admin/dashboard`):**
   - Thống kê thời gian thực 4 chỉ số: Tổng số đầu sách, Tổng số bản sao vật lý, Số phiếu mượn đang mở, Số phiếu phạt chưa thanh toán.
5. **Quản lý Đầu sách (`/admin/books`):**
   - Liệt kê, tìm kiếm đầu sách theo tiêu đề; xem chi tiết đầu sách (ISBN, nhà xuất bản, năm xuất bản, trạng thái, tóm tắt).
   - Thêm mới, chỉnh sửa (gán danh mục, trạng thái `AVAILABLE`/`BORROWED`) và xóa đầu sách.
6. **Quản lý Bản sao vật lý (`/admin/book-items`):**
   - Quản lý từng cuốn sách vật lý gắn với đầu sách gốc: mã vạch (`barcode`), vị trí kệ (`location`), trạng thái (`AVAILABLE`, `BORROWED`, `LOST`).
   - Tìm kiếm nhanh bản sao theo mã vạch, xem chi tiết, thêm mới, cập nhật và xóa bản sao.
7. **Quản lý Danh mục sách (`/admin/categories`):**
   - Thêm, sửa, xóa, tìm kiếm danh mục theo tên; xem chi tiết danh mục kèm toàn bộ danh sách đầu sách thuộc danh mục đó.
8. **Quản lý Mượn / Trả sách (`/admin/loans`):**
   - Xem danh sách các phiếu mượn đang mở (`returnDate IS NULL`).
   - Lập phiếu mượn mới (`/admin/loans/borrow`): chọn bản sao có trạng thái `AVAILABLE`, nhập tên người mượn; tự động tính ngày hẹn trả dựa trên cấu hình `default_borrow_days` (mặc định 14 ngày) và chuyển trạng thái bản sao sang `BORROWED` trong giao dịch `@Transactional`.
   - Trả sách (`POST /admin/loans/{id}`): ghi nhận ngày trả thực tế, đưa bản sao về trạng thái `AVAILABLE`. Nếu quá hạn (`returnDate > dueDate`), tự động tính số ngày trễ và sinh phiếu phạt trong bảng `fines` theo đơn giá `fine_per_day` (mặc định 5.000 VNĐ/ngày).
9. **Quản lý Phiếu phạt (`/admin/fines`):**
   - Xem danh sách toàn bộ phiếu phạt (người mượn, tên sách, số tiền phạt, trạng thái thanh toán).
   - Xác nhận thanh toán phiếu phạt (`POST /admin/fines/{id}/pay`), cập nhật `paid = true` và lưu `paidAt`.
10. **Quản lý Người dùng (`/admin/users`):**
    - Xem danh sách tài khoản, tạo mới người dùng, phân quyền vai trò (`ADMIN`, `LIBRARIAN`, `STUDENT`, `LECTURER`), khóa/mở khóa trạng thái (`ACTIVE`, `LOCKED`), đổi mật khẩu (mã hóa BCrypt; giữ nguyên mật khẩu cũ nếu để trống khi cập nhật) và xóa người dùng.
11. **Quản lý Cấu hình hệ thống (`/admin/settings`):**
    - Thêm, sửa, xóa cặp tham số cấu hình động (`keyName`, `settingValue`) trong bảng `system_settings` (ví dụ: `fine_per_day`, `default_borrow_days`, `MAX_BOOKS_STUDENT`, `MAX_BOOKS_LECTURER`).

---

### 1.3. Kiến trúc chi tiết hệ thống

#### 1.3.1. Kiến trúc phân lớp (Layered Architecture)
Hệ thống áp dụng kiến trúc phân tầng chuẩn **Spring MVC 4 lớp** kết hợp lớp cấu hình bảo mật cắt ngang:

```mermaid
flowchart TD
    Client["Trình duyệt (HTML5 + Bootstrap 5 + Thymeleaf Views)"]
    Sec["Security Layer\n(SecurityConfig + UserDetailsServiceImpl + Spring Session JDBC)"]
    Ctrl["Presentation / Controller Layer\n(12 Spring MVC Controllers)"]
    Svc["Business Logic / Service Layer\n(7 Services + @Transactional)"]
    Repo["Data Access / Repository Layer\n(7 Spring Data JPA Repositories)"]
    DB[("Database Layer\nMySQL 8.x: library")]

    Client -->|"HTTP Request + Session Cookie + CSRF Token"| Sec
    Sec -->|"Authenticated Principal"| Ctrl
    Ctrl -->|"Gọi nghiệp vụ qua DI"| Svc
    Ctrl -->|"Truy vấn đếm nhanh (Dashboard)"| Repo
    Svc -->|"Thao tác Entity & Transaction"| Repo
    Repo -->|"Hibernate ORM / JDBC (HikariCP)"| DB
    Ctrl -->|"Model + Tên View"| Client
```

#### 1.3.2. Chi tiết các thành phần và kết nối giữa các thành phần
1. **Presentation Layer (`src/main/resources/libraryWed/**` & `static/css/style.css`):**
   - Cấu hình `spring.thymeleaf.prefix=classpath:/libraryWed/` trong `application.properties`.
   - Giao diện sử dụng mẫu bố cục dùng chung `layout/base.html` (`th:fragment="layout(content)"`), đa ngôn ngữ qua `messages.properties` (`spring.mvc.locale=vi`, UTF-8).
   - Kết nối tới Controller thông qua các form HTML (`method="get"` / `method="post"` kèm `_csrf` token) và liên kết động `th:href="@{...}"`.
2. **Security Layer (`libraryManager.config.SecurityConfig`, `libraryManager.security.UserDetailsServiceImpl`):**
   - `SecurityFilterChain` chặn mọi HTTP request để kiểm tra quyền truy cập URL và xác thực CSRF token cho các request `POST`.
   - Khi đăng nhập (`POST /login`), `AuthenticationManager` gọi `UserDetailsServiceImpl.loadUserByUsername()` để lấy thông tin `User` từ `UserService`, đối chiếu mật khẩu qua `BCryptPasswordEncoder`, kiểm tra `status == ACTIVE`.
   - Sau khi xác thực thành công, phiên làm việc được lưu vào bảng `SPRING_SESSION` thông qua `spring-boot-starter-session-jdbc`, và `customSuccessHandler` điều hướng theo vai trò.
3. **Controller Layer (`libraryManager.controller.*`):**
   - Nhận tham số HTTP (`@RequestParam`, `@PathVariable`, `@ModelAttribute`), điều phối gọi tầng Service, nạp dữ liệu vào `org.springframework.ui.Model` và trả về tên template Thymeleaf hoặc chuỗi `redirect:/...`.
   - Tiêm phụ thuộc (Constructor Injection) từ tầng Service.
4. **Service Layer (`libraryManager.service.*`):**
   - Đóng gói toàn bộ quy tắc nghiệp vụ: chuẩn hóa từ khóa tìm kiếm, kiểm tra trạng thái `BookItem.Status.AVAILABLE` trước khi cho mượn, quản lý giao dịch `@Transactional` đồng bộ 3 bảng (`loans`, `book_items`, `fines`) khi trả sách trễ hạn, đọc tham số cấu hình kèm cơ chế fallback giá trị mặc định an toàn.
5. **Repository Layer (`libraryManager.repository.*`):**
   - Kế thừa `JpaRepository<Entity, Long>`, sử dụng Derived Query Methods (`findByReturnDateIsNull`, `findByPaidFalse`, `findByBarcodeContainingIgnoreCase`, ...) và JPQL `@Query` (`BookRepository.searchBooks`).
6. **Database Layer (MySQL `localhost:3306/library`):**
   - Hibernate tự động đồng bộ lược đồ bảng từ các JPA Entity qua `spring.jpa.hibernate.ddl-auto=update`.
   - `DataInitializer` (`CommandLineRunner`) tự động kiểm tra và tạo tài khoản `admin` khi khởi động nếu bảng `users` chưa có tài khoản này.

---

### 1.4. Mô tả mã nguồn đáp ứng chức năng

#### 1.4.1. Liệt kê và mô tả các Lớp & Hàm

##### A. Tầng Khởi chạy & Cấu hình (`libraryManager`, `libraryManager.config`, `libraryManager.security`)
| Lớp | Hàm / Thành phần chính | Mô tả chức năng |
|---|---|---|
| `LibraryManagerApplication` | `main(String[] args)` | Điểm khởi chạy ứng dụng Spring Boot (`@SpringBootApplication`). |
| `DataInitializer` | `createAdmin(UserService, PasswordEncoder)` | Tạo bean `CommandLineRunner`, kiểm tra `existsByUsername("admin")`; nếu chưa có thì tạo tài khoản `admin`/`admin` với `Role.ADMIN`, `Status.ACTIVE`, mật khẩu mã hóa BCrypt. |
| `SecurityConfig` | `passwordEncoder()`, `authenticationManager(...)`, `customSuccessHandler()`, `filterChain(HttpSecurity)` | Cấu hình BCrypt, `AuthenticationManager`, điều hướng sau đăng nhập (`customSuccessHandler`), form login `/auth/login`, xử lý `/login`, logout và phân quyền URL. *(Lưu ý: xem mục 1.5 về cấu hình phân quyền `/admin/books` hiện tại)*. |
| `UserDetailsServiceImpl` | `loadUserByUsername(String username)` | Truy vấn `User` qua `UserService`, chuyển `role` thành `ROLE_<NAME>`, gán cờ kích hoạt `user.getStatus() == User.Status.ACTIVE` trả về `UserDetails`. |

##### B. Tầng Thực thể (`libraryManager.entity` & `libraryManager.entity.Enum`)
| Lớp | Thuộc tính & Phương thức nổi bật | Mô tả |
|---|---|---|
| `Book` | `id`, `category` (`@ManyToOne`), `isbn`, `title`, `author`, `publisher`, `publishYear`, `summary`, `status` (`AVAILABLE`, `BORROWED`) | Thực thể đầu sách (bảng `book`). |
| `BookItem` | `id`, `barcode`, `book` (`@ManyToOne`), `location`, `status` (`AVAILABLE`, `BORROWED`, `LOST`) | Thực thể bản sao vật lý dán mã vạch (bảng `book_items`). |
| `Category` | `id`, `name`, `description` | Thực thể danh mục phân loại sách (bảng `categories`). |
| `Loan` | `id`, `bookItem` (`@ManyToOne`), `borrowerName`, `borrowDate`, `dueDate`, `returnDate`; hàm `getOverdueDays()` (`@Transient`) | Thực thể phiếu mượn. `getOverdueDays()` tính `Math.max(0, ChronoUnit.DAYS.between(dueDate, end))` với `end = returnDate != null ? returnDate : LocalDate.now()`. |
| `Fine` | `id`, `loan` (`@ManyToOne`), `amount`, `paid`, `createdAt`, `paidAt`, `overdueDays`; hàm `prePersist()` (`@PrePersist`) | Thực thể phiếu phạt. `prePersist()` tự gán `createdAt = LocalDateTime.now()` khi tạo mới. |
| `SystemSetting` | `id`, `keyName` (unique), `settingValue` | Thực thể cặp cấu hình hệ thống (bảng `system_settings`). |
| `User` | `id`, `username` (unique), `password`, `fullName`, `email` (unique), `role` (`ADMIN`, `LIBRARIAN`, `STUDENT`, `LECTURER`), `status` (`ACTIVE`, `LOCKED`), `createdAt` | Thực thể tài khoản người dùng (bảng `users`). |
| `Enum/*`, `dto/*` | `EBookItemStatus`, `EFineStatus`, `ELoanStatus`, `ERole`, `LoginRequest`, `JwtAuthResponse` | Các enum và DTO dự phòng từ giai đoạn thiết kế ban đầu (chưa sử dụng trực tiếp trong luồng runtime hiện tại). |

##### C. Tầng Truy xuất dữ liệu (`libraryManager.repository`)
| Interface | Hàm khai báo bổ sung (ngoài `JpaRepository`) | Mô tả |
|---|---|---|
| `BookRepository` | `findByTitleContainingIgnoreCase(String q)`<br>`searchBooks(String q, Long categoryId)` (`@Query`)<br>`findByCategoryId(Long categoryId)` | Tìm đầu sách theo tiêu đề, tìm kết hợp từ khóa (tiêu đề/tác giả) + danh mục, hoặc lọc theo danh mục. |
| `BookItemRepository` | `findByBarcodeContainingIgnoreCase(String q)` | Tìm bản sao vật lý theo mã vạch. |
| `CategoryRepository` | `findByNameContainingIgnoreCase(String q)` | Tìm danh mục theo tên. |
| `LoanRepository` | `findByReturnDateIsNull()` | Lấy các phiếu mượn đang mở (chưa trả sách). |
| `FineRepository` | `findByPaidFalse()` | Lấy các phiếu phạt chưa thanh toán. |
| `SystemSettingRepository` | `findByKeyName(String keyName)` | Tra cứu bản ghi cấu hình theo tên khóa. |
| `UserRepository` | `findByUsername(String username)`<br>`existsByUsername(String username)` | Tìm người dùng theo username và kiểm tra tồn tại username. |

##### D. Tầng Nghiệp vụ (`libraryManager.service`)
| Lớp | Danh sách hàm | Mô tả chi tiết |
|---|---|---|
| `BookService` | `findAll()`, `search(String q)`, `search(String q, Long categoryId)`, `findById(Long id)`, `save(Book)`, `deleteById(Long id)`, `findByCategoryId(Long)`, `findByTitleContainingIgnoreCase(String)` | CRUD đầu sách và tìm kiếm; `search(q, categoryId)` chuẩn hóa chuỗi rỗng thành `null` trước khi gọi `bookRepository.searchBooks`. |
| `BookItemService` | `listAll()`, `search(String q)`, `findById(Long id)`, `save(BookItem)`, `deleteById(Long id)` | CRUD bản sao vật lý và tìm kiếm theo mã vạch. |
| `CategoryService` | `listAll()`, `search(String q)`, `findById(Long id)`, `save(Category)`, `deleteById(Long id)` | CRUD danh mục và tìm kiếm theo tên. |
| `LoanService` | `openLoans()`, `borrowBook(Long bookItemId, String borrowerName, int days)`, `returnBook(Long loanId)` | `borrowBook` (`@Transactional`): kiểm tra trạng thái `BookItem.Status.AVAILABLE`, đọc số ngày mượn mặc định nếu `days <= 0`, chuyển bản sao sang `BORROWED`, tạo `Loan`.<br>`returnBook` (`@Transactional`): ghi `returnDate = LocalDate.now()`, chuyển bản sao về `AVAILABLE`, nếu `getOverdueDays() > 0` gọi `FineService.createFine` theo đơn giá từ `SystemSettingService.getFinePerDay()`. |
| `FineService` | `listAll()`, `openFines()`, `createFine(Loan, int overdueDays, BigDecimal perDay)`, `payFine(Long id)` | `createFine` (`@Transactional`): tính `amount = perDay * overdueDays`, lưu `overdueDays` và `paid = false`.<br>`payFine` (`@Transactional`): đặt `paid = true`, `paidAt = LocalDateTime.now()`. |
| `SystemSettingService` | `getFinePerDay()`, `getDefaultBorrowDays()`, `listAll()`, `findById(Long id)`, `save(SystemSetting)`, `delete(Long id)`, `findByKey(String key)` | Đọc cấu hình động an toàn (fallback về `5000` VNĐ/ngày và `14` ngày mượn nếu thiếu hoặc lỗi định dạng số) và CRUD bảng cấu hình. |
| `UserService` | `findByUsername(String)`, `findAll()`, `findById(Long)`, `deleteById(Long)`, `existsByUsername(String)`, `save(User)` | Bọc các thao tác truy vấn và lưu trữ thực thể `User`. |

##### E. Tầng Điều khiển (`libraryManager.controller`)
| Lớp | Base Path | Các phương thức xử lý |
|---|---|---|
| `HomeController` | `/` | `listBooks(q, categoryId, model)` -> `books/list`; `detail(id, model)` -> `books/detail`. |
| `BookController` | `/books` | `list(q, categoryId, authentication, model)` -> trả về `admin/books/list` nếu `ROLE_ADMIN`, ngược lại `books/list`; `isAdmin(authentication)`. |
| `AuthController` | `/auth/login` | `login()` -> `auth/login`. |
| `AdminController` | `/admin/dashboard` | `dashboard()` -> `redirect:/admin/home`. |
| `AdminDashboardController` | `/admin/home` | `dashboard(model)` -> nạp `bookCount`, `itemCount`, `activeLoans`, `openFines` -> `admin/dashboard`. |
| `AdminBookController` | `/admin/books` | `list(q, model)`, `createForm(model)`, `create(book)`, `editForm(id, model)`, `delete(id)`, `detail(id, model)`. |
| `AdminBookItemController` | `/admin/book-items` | `list(q, model)`, `createForm(model)`, `create(item)`, `editForm(id, model)`, `delete(id)`, `detail(id, model)`. |
| `AdminCategoryController` | `/admin/categories` | `list(q, model)`, `createForm(model)`, `create(category)`, `editForm(id, model)`, `detail(id, model)`, `delete(id)`. |
| `LoanController` | `/admin/loans` | `list(model)`, `borrowForm(model)`, `borrow(bookId, borrowerName)`, `returnLoan(id)`. |
| `FineController` | `/admin/fines` | `list(model)`, `pay(id)`. |
| `AdminUserController` | `/admin/users` | `list(model)`, `createForm(model)`, `create(user)` (giữ nguyên mật khẩu cũ nếu để trống khi sửa), `editForm(id, model)`, `delete(id)`. |
| `AdminSystemSettingController` | `/admin/settings` | `list(model)`, `createForm(model)`, `save(setting)`, `edit(id, model)`, `delete(id)`. |

---

#### 1.4.2. Mô tả các bảng trong Cơ sở dữ liệu (MySQL `library`)

1. **Bảng `users`** (ánh xạ từ `User`):
   - `id` (`BIGINT`, PK, Auto Increment)
   - `username` (`VARCHAR(255)`, NOT NULL, UNIQUE)
   - `password` (`VARCHAR(255)`, NOT NULL – mã hóa BCrypt)
   - `full_name` (`VARCHAR(255)`)
   - `email` (`VARCHAR(255)`, UNIQUE)
   - `role` (`ENUM('ADMIN','LIBRARIAN','STUDENT','LECTURER')`)
   - `status` (`ENUM('ACTIVE','LOCKED')`)
   - `created_at` (`DATETIME(6)`)

2. **Bảng `categories`** (ánh xạ từ `Category`):
   - `id` (`BIGINT`, PK, Auto Increment)
   - `name` (`VARCHAR(255)`)
   - `description` (`VARCHAR(255)`)

3. **Bảng `book`** (ánh xạ từ `Book`):
   - `id` (`BIGINT`, PK, Auto Increment)
   - `category_id` (`BIGINT`, FK -> `categories.id`)
   - `isbn` (`VARCHAR(255)`)
   - `title` (`VARCHAR(255)`)
   - `author` (`VARCHAR(255)`)
   - `publisher` (`VARCHAR(255)`)
   - `publish_year` (`INT`)
   - `summary` (`VARCHAR(2000)`)
   - `status` (`ENUM('AVAILABLE','BORROWED')`)

4. **Bảng `book_items`** (ánh xạ từ `BookItem`):
   - `id` (`BIGINT`, PK, Auto Increment)
   - `book_id` (`BIGINT`, FK -> `book.id`)
   - `barcode` (`VARCHAR(255)`)
   - `location` (`VARCHAR(255)`)
   - `status` (`ENUM('AVAILABLE','BORROWED','LOST')`)

5. **Bảng `loans`** (ánh xạ từ `Loan`):
   - `id` (`BIGINT`, PK, Auto Increment)
   - `book_item_id` (`BIGINT`, FK -> `book_items.id`)
   - `borrower_name` (`VARCHAR(255)`)
   - `borrow_date` (`DATE`)
   - `due_date` (`DATE`)
   - `return_date` (`DATE`, NULL nếu đang mượn)

6. **Bảng `fines`** (ánh xạ từ `Fine`):
   - `id` (`BIGINT`, PK, Auto Increment)
   - `loan_id` (`BIGINT`, FK -> `loans.id`)
   - `amount` (`DECIMAL(38,2)`)
   - `overdue_days` (`INT`)
   - `paid` (`BIT(1)`)
   - `created_at` (`DATETIME(6)`)
   - `paid_at` (`DATETIME(6)`, NULL nếu chưa đóng)

7. **Bảng `system_settings`** (ánh xạ từ `SystemSetting`):
   - `id` (`BIGINT`, PK, Auto Increment)
   - `key_name` (`VARCHAR(255)`, NOT NULL, UNIQUE)
   - `setting_value` (`VARCHAR(255)`, NOT NULL)

8. **Bảng phiên làm việc của Spring Session JDBC** (tự động tạo khi `spring.session.jdbc.initialize-schema=always`):
   - `SPRING_SESSION` & `SPRING_SESSION_ATTRIBUTES`: lưu trữ `JSESSIONID` và `SecurityContext` bền vững trong MySQL.

---

#### 1.4.3. API gọi ngoài và Danh sách Endpoint nội bộ

- **API gọi ngoài (External APIs):**  
  Tầng Backend của dự án **không gọi bất kỳ REST API bên thứ ba nào** (toàn bộ nghiệp vụ thực thi nội bộ trên Spring Boot + MySQL).  
  Ở tầng Frontend (trình duyệt người dùng), các file HTML nạp tài nguyên CDN tĩnh sau:
  1. `https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css` (CSS Bootstrap 5.3.0 tại `layout/base.html`)
  2. `https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js` (JS Bootstrap 5.3.0 tại `layout/base.html`)
  3. `https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.0/font/bootstrap-icons.css` (Biểu tượng Bootstrap Icons tại một số view danh sách/form).

- **Tổng hợp Endpoints nội bộ của ứng dụng:**

| Method | Đường dẫn (URL) | Controller xử lý | Chức năng |
|---|---|---|---|
| `GET` | `/`, `/books` | `HomeController`, `BookController` | Tra cứu danh mục sách công khai, lọc theo `categoryId` & từ khóa `q` |
| `GET` | `/books/detail?id={id}` | `HomeController` | Xem chi tiết đầu sách |
| `GET` / `POST` | `/auth/login`, `/login`, `/logout` | `AuthController` / Spring Security | Đăng nhập & đăng xuất |
| `GET` | `/admin/home`, `/admin/dashboard` | `AdminDashboardController`, `AdminController` | Trang tổng quan thống kê |
| `GET` / `POST` | `/admin/books/**` | `AdminBookController` | CRUD & tìm kiếm đầu sách |
| `GET` / `POST` | `/admin/book-items/**` | `AdminBookItemController` | CRUD & tìm kiếm bản sao vật lý |
| `GET` / `POST` | `/admin/categories/**` | `AdminCategoryController` | CRUD & xem sách theo danh mục |
| `GET` / `POST` | `/admin/loans/**` | `LoanController` | Danh sách phiếu mở, lập phiếu mượn, trả sách |
| `GET` / `POST` | `/admin/fines/**` | `FineController` | Danh sách phiếu phạt, xác nhận đã thu phạt |
| `GET` / `POST` | `/admin/users/**` | `AdminUserController` | CRUD người dùng, phân quyền & khóa/mở tài khoản |
| `GET` / `POST` | `/admin/settings/**` | `AdminSystemSettingController` | CRUD tham số cấu hình hệ thống |

---

### 1.5. Hướng dẫn và Các lưu ý khi cài đặt, triển khai

#### 1.5.1. Yêu cầu môi trường
- **JDK:** Phiên bản `17` trở lên.
- **Database:** MySQL Server `8.0` (chạy trên cổng mặc định `3306`).
- **Build tool:** Không cần cài Maven rời; dùng trực tiếp Maven Wrapper (`mvnw.cmd` trên Windows hoặc `./mvnw` trên Linux/macOS).

#### 1.5.2. Các bước cài đặt và chạy
1. **Tạo cơ sở dữ liệu MySQL:**
   ```sql
   CREATE DATABASE IF NOT EXISTS library CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. **Cấu hình kết nối trong `src/main/resources/application.properties`:**
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/library
   spring.datasource.username=root
   spring.datasource.password=123456789
   ```
   *(Cập nhật `username` và `password` đúng với máy chủ MySQL thực tế).*
3. **Chạy Unit Test kiểm tra logic nghiệp vụ (không cần bật MySQL):**
   ```powershell
   .\mvnw.cmd test
   ```
4. **Build và khởi chạy ứng dụng:**
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
5. **Truy cập ứng dụng:**
   - Trang chủ tra cứu: `http://localhost:8080/`
   - Trang đăng nhập: `http://localhost:8080/auth/login`
   - Tài khoản quản trị mặc định (tạo bởi `DataInitializer`): **`admin` / `admin`**.

#### 1.5.3. Các lưu ý quan trọng khi triển khai
1. **Cấu hình `spring.jpa.hibernate.ddl-auto=update` & `spring.session.jdbc.initialize-schema=always`:**
   - Phù hợp môi trường phát triển/demo. Khi triển khai chính thức (Production), nên chuyển `ddl-auto` sang `validate` và dùng công cụ migration (Flyway/Liquibase) để tránh thay đổi bảng ngoài ý muốn.
2. **Tệp dữ liệu mẫu `data.sql`:**
   - Tệp `src/main/resources/data.sql` chứa câu lệnh `INSERT INTO BOOK (id, ...)` với ID cố định `1, 2, 3`. Trong Spring Boot mặc định, `spring.sql.init.mode` là `embedded` nên không tự chạy với MySQL; nếu bật `always`, cần lưu ý tránh lỗi trùng khóa chính sau lần khởi động đầu tiên.
3. **Bảo mật thông tin nhạy cảm & HTTPS:**
   - Không commit mật khẩu database thực hoặc `logging.level.org.springframework.security=DEBUG` lên môi trường Production.
   - Đổi mật khẩu tài khoản `admin` ngay sau khi cài đặt lần đầu.
4. **Lưu ý về cấu hình `SecurityConfig.java` hiện tại:**
   - Trong file `SecurityConfig.java` gốc chưa được chỉnh sửa do giữ nguyên cấu hình phân quyền: dòng `.requestMatchers("/admin/books").hasAnyRole("STUDENT")` đang giới hạn `/admin/books` cho `STUDENT` và `/admin/**` chỉ cho `ADMIN` (chưa mở cho `LIBRARIAN`), đồng thời `customSuccessHandler` mới xử lý `ROLE_ADMIN` và `ROLE_STUDENT`. Khi triển khai thực tế cho nhiều vai trò (`LIBRARIAN`, `LECTURER`), cần cập nhật lại hai quy tắc này trong `SecurityConfig.java`.

---

## PHẦN 2: PHẦN MÃ NGUỒN (CODE) & HƯỚNG DẪN UPLOAD GITHUB

### 2.1. Tổng quan tối ưu hóa và bổ sung comment mã nguồn
Trong quá trình rà soát và hoàn thiện dự án `libraryManager`, các hạng mục sau đã được thực hiện:
1. **Sửa lỗi biên dịch & cấu hình:**
   - Loại bỏ khai báo dependency trùng lặp `thymeleaf-extras-springsecurity6` trong `pom.xml` (hết cảnh báo Maven model warning).
   - Loại bỏ các dòng log lỗi nhạy cảm (`log.error(passwordEncoder.encode("admin"))`) trong `DataInitializer.java` và `LibraryManagerApplication.java`.
2. **Sửa lỗi nghiệp vụ & luồng điều khiển:**
   - `BookController` & `HomeController`: truyền `categoryId` xuống `BookService.search(q, categoryId)` và truyền lại `selectedCatId` ra view để bộ lọc danh mục hoạt động chính xác.
   - `BookService`: chuẩn hóa từ khóa rỗng/khoảng trắng thành `null` khi truy vấn JPQL; xóa import thừa.
   - `AdminUserController` & `admin/users/form.html`: bổ sung danh sách `roles` và `statuses` khi chỉnh sửa người dùng; giữ nguyên mật khẩu cũ nếu quản trị viên bỏ trống ô mật khẩu khi sửa; hỗ trợ khóa/mở khóa trạng thái (`ACTIVE`/`LOCKED`).
   - `LoanService` & `SystemSettingService`: kiểm tra chặt chẽ `item.getStatus() != BookItem.Status.AVAILABLE` (tránh cho mượn nhầm sách `LOST`); bổ sung `getDefaultBorrowDays()` đọc cấu hình `default_borrow_days` (mặc định 14 ngày); gán đầy đủ `overdueDays` khi tạo `Fine` trong `FineService.createFine`.
   - `AdminCategoryController` & `AdminSystemSettingController`: bỏ truy vấn trùng lặp `findById`, dùng `SystemSettingService.findById` thay vì load toàn bộ bảng.
   - `AdminBookController`: xóa method `/books` trả về view không tồn tại `books/index`.
   - Sửa lỗi cú pháp HTML/Thymeleaf nhỏ ở `layout/base.html`, `admin/users/form.html`, `admin/books/detail.html`, `admin/loans.html`.
3. **Bổ sung đầy đủ Javadoc & Comments:**
   - Viết đầy đủ Javadoc bằng tiếng Việt rõ ràng cho toàn bộ lớp và phương thức trong `entity`, `repository`, `service`, `controller`, `DataInitializer`, `LibraryManagerApplication`.
4. **Bổ sung Unit Tests (`mvn test` chạy độc lập không cần MySQL):**
   - Sửa `LibraryManagerApplicationTests.java` và thêm `LoanServiceTest.java`, `SystemSettingServiceTest.java`, `BookServiceTest.java` (tổng 12 test cases chạy thành công).

---

### 2.2. Mô tả chi tiết các file liên quan đến nội dung cá nhân thực hiện

| Nhóm | Đường dẫn file | Vai trò & Chức năng đảm nhiệm |
|---|---|---|
| **Khởi chạy & Cấu hình** | `pom.xml` | Khai báo thư viện Spring Boot 4.0.5, JPA, Security, Session JDBC, Thymeleaf, MySQL. |
| | `src/main/resources/application.properties` | Cấu hình MySQL, Thymeleaf prefix (`/libraryWed/`), Session JDBC, locale tiếng Việt. |
| | `src/main/java/libraryManager/LibraryManagerApplication.java` | Lớp `main` khởi chạy ứng dụng. |
| | `src/main/java/libraryManager/config/DataInitializer.java` | Tự động khởi tạo tài khoản `admin` mặc định. |
| | `src/main/java/libraryManager/config/SecurityConfig.java` | Cấu hình Spring Security, BCrypt, Form Login và phân quyền URL. |
| | `src/main/java/libraryManager/security/UserDetailsServiceImpl.java` | Nạp thông tin người dùng và quyền hạn từ DB khi đăng nhập. |
| **Thực thể (Entities)** | `src/main/java/libraryManager/entity/Book.java` | Mô hình bảng `book` (đầu sách). |
| | `src/main/java/libraryManager/entity/BookItem.java` | Mô hình bảng `book_items` (bản sao vật lý, mã vạch). |
| | `src/main/java/libraryManager/entity/Category.java` | Mô hình bảng `categories` (danh mục). |
| | `src/main/java/libraryManager/entity/Loan.java` | Mô hình bảng `loans` (phiếu mượn & tính ngày quá hạn). |
| | `src/main/java/libraryManager/entity/Fine.java` | Mô hình bảng `fines` (phiếu phạt). |
| | `src/main/java/libraryManager/entity/SystemSetting.java` | Mô hình bảng `system_settings` (cấu hình hệ thống). |
| | `src/main/java/libraryManager/entity/User.java` | Mô hình bảng `users` (người dùng, vai trò, trạng thái). |
| **Truy vấn (Repositories)** | `src/main/java/libraryManager/repository/*.java` | 7 interface `JpaRepository` cho `Book`, `BookItem`, `Category`, `Loan`, `Fine`, `SystemSetting`, `User`. |
| **Nghiệp vụ (Services)** | `src/main/java/libraryManager/service/*.java` | 7 lớp Service xử lý CRUD, tìm kiếm, giao dịch mượn/trả và tính phạt tự động. |
| **Điều khiển (Controllers)** | `src/main/java/libraryManager/controller/*.java` | 12 lớp Controller điều hướng trang công khai và khu vực quản trị `/admin/**`. |
| **Giao diện (Thymeleaf)** | `src/main/resources/libraryWed/**` | Toàn bộ template HTML (`layout/base.html`, `auth/login.html`, `books/*`, `admin/**`). |
| | `src/main/resources/messages.properties` | File nhãn đa ngôn ngữ tiếng Việt cho giao diện. |
| **Kiểm thử (Tests)** | `src/test/java/com/example/librarymanager/LibraryManagerApplicationTests.java` | Test cấu hình ứng dụng và `DataInitializer`. |
| | `src/test/java/libraryManager/service/*.java` | Unit test cho `LoanService`, `SystemSettingService`, `BookService`. |

---

### 2.3. Liên kết mã nguồn GitHub (Repository chính thức)
- **Link Repository GitHub:** `https://github.com/nqdao-java/library`
- **Nhánh chứa mã nguồn hoàn thiện:** `master` (`https://github.com/nqdao-java/library/tree/master`)
- **Liên kết nhanh tới các gói mã nguồn cá nhân thực hiện:**
  - Tầng Điều khiển (Controllers): `https://github.com/nqdao-java/library/tree/master/src/main/java/libraryManager/controller`
  - Tầng Nghiệp vụ (Services): `https://github.com/nqdao-java/library/tree/master/src/main/java/libraryManager/service`
  - Tầng Truy xuất dữ liệu (Repositories): `https://github.com/nqdao-java/library/tree/master/src/main/java/libraryManager/repository`
  - Tầng Thực thể (Entities): `https://github.com/nqdao-java/library/tree/master/src/main/java/libraryManager/entity`
  - Giao diện Thymeleaf: `https://github.com/nqdao-java/library/tree/master/src/main/resources/libraryWed`
  - Kiểm thử đơn vị (Unit Tests): `https://github.com/nqdao-java/library/tree/master/src/test/java`

**Lệnh đồng bộ mã nguồn lên GitHub:**
```powershell
cd C:\Users\Admin\IdeaProjects\libraryManager
git add .
git commit -m "Update technical report with GitHub links"
git push origin master
```
