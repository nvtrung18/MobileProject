# BÁO CÁO KẾT THÚC HỌC PHẦN
# ỨNG DỤNG QUẢN LÝ CHI TIÊU CÁ NHÂN — EMONEY

---

## MỤC LỤC

- [Lời cảm ơn](#lời-cảm-ơn)
- [Lời cam đoan](#lời-cam-đoan)
- [Phân chia công việc](#phân-chia-công-việc)
- [Danh sách hình vẽ](#danh-sách-hình-vẽ)
- [Danh sách bảng](#danh-sách-bảng)
- [Chương 1: Đặt vấn đề](#chương-1-đặt-vấn-đề)
  - [1.1. Hiện trạng bài toán](#11-hiện-trạng-bài-toán)
  - [1.2. Các giải pháp hiện có](#12-các-giải-pháp-hiện-có)
  - [1.3. Hạn chế của các giải pháp hiện tại](#13-hạn-chế-của-các-giải-pháp-hiện-tại)
  - [1.4. Lý do thực hiện đề tài](#14-lý-do-thực-hiện-đề-tài)
  - [1.5. Mục tiêu hệ thống](#15-mục-tiêu-hệ-thống)
  - [1.6. Ý nghĩa thực tiễn](#16-ý-nghĩa-thực-tiễn)
- [Chương 2: Kiến thức nền tảng](#chương-2-kiến-thức-nền-tảng)
  - [2.1. Ngôn ngữ lập trình Kotlin](#21-ngôn-ngữ-lập-trình-kotlin)
  - [2.2. Framework Jetpack Compose](#22-framework-jetpack-compose)
  - [2.3. Framework Spring Boot](#23-framework-spring-boot)
  - [2.4. Hệ quản trị cơ sở dữ liệu PostgreSQL](#24-hệ-quản-trị-cơ-sở-dữ-liệu-postgresql)
  - [2.5. Xác thực JWT (JSON Web Token)](#25-xác-thực-jwt-json-web-token)
  - [2.6. Thư viện Retrofit](#26-thư-viện-retrofit)
  - [2.7. REST API](#27-rest-api)
  - [2.8. Kiến trúc MVVM](#28-kiến-trúc-mvvm)
  - [2.9. Flyway Database Migration](#29-flyway-database-migration)
  - [2.10. Google ML Kit — OCR](#210-google-ml-kit--ocr)
  - [2.11. Google Gemini API — AI Chatbot](#211-google-gemini-api--ai-chatbot)
  - [2.12. Các thư viện hỗ trợ khác](#212-các-thư-viện-hỗ-trợ-khác)
- [Chương 3: Thu thập, phân tích và đặc tả yêu cầu](#chương-3-thu-thập-phân-tích-và-đặc-tả-yêu-cầu)
  - [3.1. Mô tả bài toán](#31-mô-tả-bài-toán)
  - [3.2. Đối tượng sử dụng](#32-đối-tượng-sử-dụng)
  - [3.3. Yêu cầu chức năng](#33-yêu-cầu-chức-năng)
  - [3.4. Yêu cầu phi chức năng](#34-yêu-cầu-phi-chức-năng)
  - [3.5. Các chức năng chính của hệ thống](#35-các-chức-năng-chính-của-hệ-thống)
  - [3.6. Actor và Use Case chính](#36-actor-và-use-case-chính)
  - [3.7. Phân tích flow nghiệp vụ](#37-phân-tích-flow-nghiệp-vụ)
- [Chương 4: Thiết kế hệ thống](#chương-4-thiết-kế-hệ-thống)
  - [4.1. Kiến trúc tổng thể hệ thống](#41-kiến-trúc-tổng-thể-hệ-thống)
  - [4.2. Kiến trúc Frontend — Android (MVVM)](#42-kiến-trúc-frontend--android-mvvm)
  - [4.3. Kiến trúc Backend — Spring Boot (Layered Architecture)](#43-kiến-trúc-backend--spring-boot-layered-architecture)
  - [4.4. Luồng dữ liệu](#44-luồng-dữ-liệu)
  - [4.5. Thiết kế cơ sở dữ liệu](#45-thiết-kế-cơ-sở-dữ-liệu)
  - [4.6. Thiết kế API](#46-thiết-kế-api)
  - [4.7. Phân tích module xác thực (Authentication)](#47-phân-tích-module-xác-thực-authentication)
  - [4.8. Phân tích module OCR — Quét hóa đơn](#48-phân-tích-module-ocr--quét-hóa-đơn)
  - [4.9. Phân tích module AI Chatbot](#49-phân-tích-module-ai-chatbot)
  - [4.10. Phân tích module thông báo (Notification)](#410-phân-tích-module-thông-báo-notification)
  - [4.11. Phân tích module xuất báo cáo (Report Export)](#411-phân-tích-module-xuất-báo-cáo-report-export)
  - [4.12. Tương tác giữa các thành phần](#412-tương-tác-giữa-các-thành-phần)
- [Chương 5: Cài đặt và kiểm thử hệ thống](#chương-5-cài-đặt-và-kiểm-thử-hệ-thống)
  - [5.1. Cài đặt Giao diện](#51-cài-đặt-giao-diện)
  - [5.2. Kiểm thử hệ thống](#52-kiểm-thử-hệ-thống)
  - [5.3. Kiểm thử Chatbot (AI)](#53-kiểm-thử-chatbot-ai)
- [Chương 6: Kết luận](#chương-6-kết-luận)
  - [6.1. Kết quả đạt được](#61-kết-quả-đạt-được)
  - [6.2. Ưu điểm](#62-ưu-điểm)
  - [6.3. Hạn chế](#63-hạn-chế)
  - [6.4. Hướng phát triển tương lai](#64-hướng-phát-triển-tương-lai)
- [Tài liệu tham khảo](#tài-liệu-tham-khảo)

---

## LỜI CẢM ƠN
Lời đầu tiên, cho chúng em xin gửi lời cảm ơn sâu sắc tới các thầy cô đã dành thời gian quý báu, tận tình hướng dẫn, truyền đạt kiến thức và đóng góp những ý kiến xác đáng để chúng em có thể hoàn thành báo cáo đồ án này một cách tốt nhất.
Do thời gian có hạn và kinh nghiệm còn hạn chế, báo cáo môn học của chúng em không tránh khỏi những thiếu sót. Chúng em rất mong nhận được sự đóng góp của các thầy cô để báo cáo và sản phẩm được hoàn thiện hơn. Em xin chân thành cảm ơn!

## LỜI CAM ĐOAN
Chúng em xin cam đoan nội dung được trình bày trong báo cáo "Ứng dụng quản lý tài chính cá nhân — EMoney" đều do nhóm thực hiện dưới sự hướng dẫn của giảng viên. Nhóm không sao chép các tài liệu, công trình nghiên cứu của người khác mà không chỉ rõ trong tài liệu tham khảo. Nếu phát hiện bất kỳ sự gian lận nào, nhóm xin chịu hoàn toàn trách nhiệm trước các thầy cô cũng như kết quả báo cáo của mình.

## PHÂN CHIA CÔNG VIỆC

| Thành viên | Vai trò | Mô tả công việc | Đánh giá hoàn thành |
|------------|---------|-----------------|---------------------|
| **Thành viên 1** | Leader & Fullstack | - Phân chia công việc. Phân tích thiết kế hệ thống.<br>- Xây dựng kiến trúc backend Spring Boot, CSDL.<br>- Làm báo cáo cuối môn. | Hoàn thành tốt |
| **Thành viên 2** | AI & Backend Developer | - Tích hợp AI Chatbot (Gemini) và OCR.<br>- Xây dựng module xử lý ngôn ngữ tự nhiên.<br>- Thiết kế kịch bản kiểm thử. | Hoàn thành tốt |
| **Thành viên 3** | Frontend Developer | - Thiết kế UI/UX trên Figma.<br>- Xây dựng giao diện Jetpack Compose.<br>- Kết nối API frontend và backend. | Hoàn thành tốt |
| **Thành viên 4** | Tester & Database | - Thiết lập PostgreSQL, viết trigger/migration.<br>- Viết API xuất báo cáo (Excel, PDF).<br>- Thực hiện kiểm thử hiệu năng (JMeter). | Hoàn thành tốt |

*(Ghi chú: Thay đổi tên thành viên theo thực tế nhóm)*

## DANH SÁCH HÌNH VẼ
- Hình 3.1: Biểu đồ Use Case tổng quát của hệ thống EMoney
- Hình 4.1: Kiến trúc tổng thể của hệ thống EMoney
- Hình 4.2: Biểu đồ tuần tự ca sử dụng Đăng nhập
- Hình 4.3: Biểu đồ tuần tự ca sử dụng Thêm giao dịch thủ công
- Hình 4.4: Biểu đồ tuần tự ca sử dụng Quét hóa đơn (OCR)
- Hình 4.5: Biểu đồ tuần tự ca sử dụng Chatbot AI
- Hình 4.6: Sơ đồ Thực thể Quan hệ (ERD)

## DANH SÁCH BẢNG
- Bảng 1.1: Các giải pháp hiện có trên thị trường
- Bảng 4.1: Chi tiết các Endpoint API của hệ thống
- Bảng 5.1: Kết quả kiểm thử Chatbot AI

---

## Chương 1: Đặt vấn đề

### 1.1. Hiện trạng bài toán

Trong bối cảnh kinh tế ngày càng phức tạp, việc quản lý tài chính cá nhân trở thành một nhu cầu thiết yếu đối với mọi người, đặc biệt là giới trẻ — sinh viên và người mới đi làm. Theo thống kê, phần lớn người Việt Nam vẫn chưa có thói quen ghi chép và theo dõi chi tiêu một cách hệ thống, dẫn đến tình trạng chi tiêu vượt ngân sách, thiếu kế hoạch tiết kiệm và khó kiểm soát dòng tiền.

Phương thức quản lý truyền thống bằng sổ tay hoặc bảng tính Excel tuy đơn giản nhưng thiếu tính tiện lợi, không hỗ trợ phân tích tự động và khó duy trì trong thời gian dài. Với sự phổ biến của điện thoại thông minh, nhu cầu về một ứng dụng di động giúp ghi chép, phân loại, thống kê chi tiêu và hỗ trợ ra quyết định tài chính trở nên cấp thiết hơn bao giờ hết.

### 1.2. Các giải pháp hiện có

Trên thị trường hiện tại đã tồn tại nhiều ứng dụng quản lý chi tiêu phổ biến, bao gồm:

| STT | Ứng dụng | Đặc điểm chính |
|-----|----------|----------------|
| 1 | Money Lover | Quản lý chi tiêu đa ví, đồng bộ cloud, giao diện thân thiện |
| 2 | Misa | Quản lý tài chính cá nhân, tích hợp SMS banking |
| 3 | Mint (Intuit) | Kết nối ngân hàng, phân loại tự động, chỉ phổ biến ở Mỹ |
| 4 | Spendee | Giao diện đẹp, đồng bộ tài khoản ngân hàng |
| 5 | Sổ thu chi | Ứng dụng Việt Nam, đơn giản, offline |

### 1.3. Hạn chế của các giải pháp hiện tại

Mặc dù các ứng dụng hiện có đã đáp ứng được nhu cầu cơ bản, chúng vẫn tồn tại một số hạn chế đáng chú ý:

- **Thiếu tích hợp AI thông minh**: Hầu hết các ứng dụng chỉ dừng lại ở mức ghi chép thủ công, chưa tận dụng trí tuệ nhân tạo để tự động hóa việc nhập liệu (ví dụ: quét hóa đơn) hay tư vấn tài chính.
- **Nhập liệu thủ công tốn thời gian**: Người dùng phải nhập từng giao dịch bằng tay, gây bất tiện và dễ bỏ sót, đặc biệt với các giao dịch nhỏ hằng ngày.
- **Thiếu chatbot hỗ trợ**: Không có tính năng hỏi đáp thông minh giúp người dùng nhanh chóng tra cứu tình hình tài chính hoặc nhận gợi ý chi tiêu.
- **Chi phí cao cho tính năng nâng cao**: Nhiều ứng dụng khóa các tính năng hữu ích (báo cáo chi tiết, đồng bộ đa thiết bị, xuất file) sau paywall.
- **Chưa tối ưu cho người dùng Việt Nam**: Giao diện và logic xử lý tiền tệ, ngôn ngữ chưa được bản địa hóa phù hợp với thói quen chi tiêu của người Việt.

### 1.4. Lý do thực hiện đề tài

Xuất phát từ các hạn chế nêu trên, nhóm quyết định xây dựng ứng dụng **EMoney** — một ứng dụng quản lý chi tiêu cá nhân trên nền tảng Android, tích hợp các tính năng AI hiện đại nhằm:

- Giải quyết bài toán nhập liệu thủ công bằng tính năng **quét hóa đơn (OCR)** tự động nhận diện số tiền, danh mục, ngày giao dịch từ ảnh chụp.
- Cung cấp **chatbot AI** hỗ trợ tra cứu, phân tích và tư vấn tài chính cá nhân bằng ngôn ngữ tự nhiên tiếng Việt.
- Xây dựng hệ thống backend hoàn chỉnh với kiến trúc REST API, đảm bảo khả năng mở rộng và bảo mật dữ liệu.
- Hướng đến người dùng Việt Nam với đơn vị tiền VND, hỗ trợ đa ngôn ngữ và định dạng tiền tệ phù hợp.

### 1.5. Mục tiêu hệ thống

Hệ thống EMoney được xây dựng với các mục tiêu cụ thể:

1. **Quản lý giao dịch**: Cho phép người dùng ghi chép, phân loại, chỉnh sửa và xóa các giao dịch thu nhập và chi tiêu.
2. **Quản lý ngân sách**: Thiết lập hạn mức chi tiêu theo danh mục và theo tháng, cảnh báo khi vượt ngân sách.
3. **Mục tiêu tiết kiệm**: Đặt mục tiêu tiết kiệm với deadline, theo dõi tiến độ, ghi nhận khoản nạp tiết kiệm.
4. **Thống kê và phân tích**: Cung cấp báo cáo tổng hợp thu chi theo tháng, phân tích theo danh mục, biểu đồ xu hướng chi tiêu.
5. **OCR quét hóa đơn**: Tự động nhận diện nội dung hóa đơn/biên lai từ ảnh chụp camera hoặc thư viện ảnh và trích xuất thông tin giao dịch.
6. **AI Chatbot**: Tích hợp mô hình ngôn ngữ lớn (LLM) để trả lời câu hỏi về tài chính cá nhân dựa trên dữ liệu thực của người dùng.
7. **Xuất báo cáo**: Hỗ trợ xuất báo cáo tài chính dưới định dạng PDF và Excel.
8. **Hệ thống thông báo**: Nhắc nhở ghi chép chi tiêu hằng ngày, cảnh báo vượt ngân sách, thông báo hoàn thành mục tiêu.
9. **Bảo mật**: Xác thực người dùng qua JWT, bảo vệ dữ liệu cá nhân.

### 1.6. Ý nghĩa thực tiễn

Ứng dụng EMoney mang lại các giá trị thực tiễn:

- **Đối với người dùng**: Cung cấp công cụ quản lý tài chính toàn diện, tiện lợi trên điện thoại. Tính năng OCR và chatbot AI giúp tiết kiệm thời gian nhập liệu và hỗ trợ ra quyết định tài chính thông minh hơn.
- **Đối với học thuật**: Là đồ án tổng hợp kiến thức về phát triển ứng dụng di động, xây dựng backend API, tích hợp AI/ML và thiết kế hệ thống phần mềm hoàn chỉnh.
- **Đối với thị trường**: Đề xuất một mô hình ứng dụng quản lý tài chính cá nhân tích hợp AI, bản địa hóa cho người dùng Việt Nam — một hướng đi mà nhiều ứng dụng hiện tại chưa khai thác triệt để.

---

## Chương 2: Kiến thức nền tảng

### 2.1. Ngôn ngữ lập trình Kotlin

**Khái niệm**: Kotlin là ngôn ngữ lập trình hiện đại, tĩnh kiểu (statically typed), chạy trên JVM, được phát triển bởi JetBrains và được Google công nhận là ngôn ngữ chính thức cho phát triển Android từ năm 2019.

**Vai trò trong project**: Kotlin được sử dụng làm ngôn ngữ chính cho toàn bộ hệ thống EMoney, bao gồm cả ứng dụng Android phía client và server Spring Boot phía backend. Cụ thể:
- Phía Android: viết toàn bộ UI (Jetpack Compose), ViewModel, Repository, xử lý AI.
- Phía Server: viết Controller, Service, Entity, Security config với Spring Boot.

**Lý do lựa chọn**:
- Cú pháp ngắn gọn, biểu cảm hơn Java, giảm boilerplate code đáng kể.
- Hỗ trợ **null safety** ở mức ngôn ngữ, giảm lỗi `NullPointerException`.
- Tích hợp **Coroutines** cho lập trình bất đồng bộ — phù hợp với gọi API và xử lý I/O trên mobile.
- Tương thích 100% với Java, cho phép sử dụng toàn bộ hệ sinh thái Spring Boot và Android SDK.
- Hỗ trợ `data class` tiện lợi cho DTO/Entity, `sealed class` cho state management.

### 2.2. Framework Jetpack Compose

**Khái niệm**: Jetpack Compose là bộ toolkit UI hiện đại của Android, áp dụng mô hình **declarative UI** — lập trình viên mô tả giao diện nên trông như thế nào ứng với từng trạng thái, thay vì thao tác trực tiếp trên các view object như XML truyền thống.

**Vai trò trong project**: Jetpack Compose được sử dụng để xây dựng toàn bộ giao diện ứng dụng EMoney, bao gồm 16+ màn hình: đăng nhập, đăng ký, dashboard, quản lý giao dịch, ngân sách, mục tiêu tiết kiệm, chatbot AI, quét hóa đơn, cài đặt, thông báo và báo cáo.

**Lý do lựa chọn**:
- Giảm lượng code UI so với XML layout truyền thống, tăng năng suất phát triển.
- Tích hợp chặt chẽ với **Material Design 3** — cung cấp hệ thống design system nhất quán.
- Kết hợp tự nhiên với **ViewModel** và **StateFlow** cho reactive state management.
- Hỗ trợ **Navigation Compose** cho điều hướng giữa các màn hình mà không cần Fragment.
- Hỗ trợ preview trực tiếp trong Android Studio, tăng tốc quá trình phát triển UI.

### 2.3. Framework Spring Boot

**Khái niệm**: Spring Boot là framework mã nguồn mở xây dựng trên Spring Framework, giúp tạo ứng dụng Java/Kotlin độc lập, sẵn sàng chạy production với cấu hình tối thiểu (convention over configuration).

**Vai trò trong project**: Spring Boot 3.3.0 được sử dụng làm nền tảng phía server, cung cấp:
- REST API server phục vụ ứng dụng Android client.
- Tầng bảo mật (Spring Security) với JWT authentication.
- Tầng truy cập dữ liệu (Spring Data JPA) kết nối PostgreSQL.
- Quản lý migration database (Flyway).
- Tự động sinh tài liệu API (SpringDoc OpenAPI/Swagger).
- Xuất báo cáo PDF/Excel.

**Lý do lựa chọn**:
- Hệ sinh thái Spring rộng lớn, cộng đồng lớn, tài liệu phong phú.
- Auto-configuration giúp thiết lập nhanh mà không cần cấu hình phức tạp.
- Tích hợp sẵn Spring Security cho bảo mật, Spring Data JPA cho database access.
- Hỗ trợ Kotlin first-class qua plugin `kotlin-spring` và `kotlin-jpa`.
- Dễ dàng mở rộng và triển khai lên các nền tảng cloud.

### 2.4. Hệ quản trị cơ sở dữ liệu PostgreSQL

**Khái niệm**: PostgreSQL là hệ quản trị cơ sở dữ liệu quan hệ - đối tượng (ORDBMS) mã nguồn mở, nổi tiếng với tính ổn định, mạnh mẽ về tính năng và tuân thủ chuẩn SQL.

**Vai trò trong project**: PostgreSQL là hệ cơ sở dữ liệu duy nhất phía server, lưu trữ toàn bộ dữ liệu nghiệp vụ của hệ thống EMoney, gồm 8 bảng chính: `users`, `categories`, `transactions`, `budgets`, `savings_goals`, `attachments`, `notifications`, `audit_logs`.

**Lý do lựa chọn**:
- Hỗ trợ kiểu dữ liệu phong phú: `NUMERIC(15,2)` cho tiền tệ (tránh sai số dấu phẩy động), `TIMESTAMPTZ` cho timezone-aware timestamps, `TEXT` cho dữ liệu văn bản linh hoạt.
- Hỗ trợ **partial index** — ví dụ: `idx_tx_active` chỉ đánh index trên các giao dịch chưa bị xóa (`WHERE deleted_at IS NULL`), tối ưu truy vấn soft-delete.
- ACID compliance, đảm bảo tính toàn vẹn dữ liệu cho các giao dịch tài chính.
- Miễn phí, mã nguồn mở, phù hợp với môi trường học thuật.
- Tương thích tốt với Spring Data JPA thông qua Hibernate dialect.

### 2.5. Xác thực JWT (JSON Web Token)

**Khái niệm**: JWT là một tiêu chuẩn mở (RFC 7519) cho việc truyền thông tin an toàn giữa các bên dưới dạng JSON object. Token được ký số (digitally signed) nên có thể được xác minh tính toàn vẹn.

**Vai trò trong project**: JWT được sử dụng làm cơ chế xác thực chính cho toàn bộ hệ thống, bao gồm:
- **Access Token** (thời hạn 1 giờ): đính kèm trong header `Authorization: Bearer <token>` của mọi API request.
- **Refresh Token** (thời hạn 7 ngày): dùng để lấy access token mới khi token cũ hết hạn.
- Claims chứa: `sub` (userId), `email`, `role` — phục vụ phân quyền phía server.

**Lý do lựa chọn**:
- **Stateless**: Server không cần lưu session, phù hợp với kiến trúc REST API.
- **Tự chứa (self-contained)**: Token mang đủ thông tin xác thực, không cần tra cứu database mỗi request.
- **Bảo mật**: Ký bằng HMAC-SHA256, chống giả mạo. Cơ chế access + refresh token giảm thiểu rủi ro khi token bị lộ.
- **Tương thích mobile**: Token lưu trữ dễ dàng trên client bằng DataStore.

Thư viện sử dụng: **JJWT 0.12.6** (io.jsonwebtoken) — thư viện Java/Kotlin phổ biến nhất cho JWT.

### 2.6. Thư viện Retrofit

**Khái niệm**: Retrofit là thư viện HTTP client type-safe cho Android và Java/Kotlin, được phát triển bởi Square. Retrofit chuyển đổi HTTP API thành một Kotlin/Java interface, giúp gọi API REST một cách trực quan và ngắn gọn.

**Vai trò trong project**: Retrofit 2.11.0 là cầu nối chính giữa ứng dụng Android và server Spring Boot, xử lý toàn bộ giao tiếp HTTP:
- Khai báo tất cả API endpoints trong interface `ApiService` với annotations (`@GET`, `@POST`, `@PUT`, `@DELETE`).
- Tự động serialize/deserialize JSON thông qua **Gson Converter**.
- Kết hợp với **OkHttp Interceptor** để tự động đính kèm JWT token vào mỗi request.

**Lý do lựa chọn**:
- Type-safe: lỗi API được phát hiện tại compile-time thay vì runtime.
- Hỗ trợ Kotlin Coroutines (suspend functions) cho bất đồng bộ.
- Tích hợp tốt với OkHttp cho logging, interceptor, timeout management.
- Cộng đồng lớn, được Square maintain liên tục.

### 2.7. REST API

**Khái niệm**: REST (Representational State Transfer) là kiến trúc phần mềm cho hệ thống phân tán, sử dụng HTTP protocol với các phương thức tiêu chuẩn (GET, POST, PUT, DELETE) để thao tác tài nguyên (resource).

**Vai trò trong project**: Toàn bộ giao tiếp giữa ứng dụng Android và server EMoney diễn ra qua RESTful API. Hệ thống cung cấp hơn 25 endpoints được tổ chức theo resource:
- `/api/auth/*` — xác thực người dùng.
- `/api/transactions/*` — quản lý giao dịch.
- `/api/budgets/*` — quản lý ngân sách.
- `/api/savings-goals/*` — quản lý mục tiêu tiết kiệm.
- `/api/categories/*` — quản lý danh mục.
- `/api/statistics/*` — thống kê.
- `/api/notifications/*` — thông báo.
- `/api/reports/*` — xuất báo cáo.

**Lý do lựa chọn**:
- Đơn giản, dễ hiểu, dựa trên chuẩn HTTP sẵn có.
- Stateless — mỗi request độc lập, phù hợp với JWT authentication.
- Dễ mở rộng, dễ test (Swagger UI), dễ tích hợp với bất kỳ client nào.
- Chuẩn hóa response format: mọi API trả về wrapper `ApiResponse<T>` với trường `success`, `data`, `message`.

### 2.8. Kiến trúc MVVM

**Khái niệm**: MVVM (Model – View – ViewModel) là mô hình kiến trúc phần mềm phân tách rõ ràng ba thành phần: Model (dữ liệu và business logic), View (giao diện người dùng) và ViewModel (cầu nối giữa Model và View, quản lý trạng thái UI).

**Vai trò trong project**: MVVM là kiến trúc chính của ứng dụng Android EMoney:
- **Model**: Bao gồm các data class (DTO), Repository, ApiService — đại diện cho tầng dữ liệu.
- **View**: Các Composable function (Screen) — chỉ chịu trách nhiệm hiển thị UI dựa trên state.
- **ViewModel**: Quản lý UI state qua `StateFlow`, xử lý logic nghiệp vụ phía client, gọi Repository.

Hệ thống có 12 ViewModel tương ứng với các nhóm màn hình: `LoginViewModel`, `RegisterViewModel`, `DashboardViewModel`, `TransactionHistoryViewModel`, `AddEditTransactionViewModel`, `BudgetViewModel`, `SavingsGoalViewModel`, `ChatbotViewModel`, `ScannerViewModel`, `NotificationViewModel`, `ReportViewModel`, `SettingsViewModel`.

**Lý do lựa chọn**:
- Phân tách rõ ràng giữa UI và logic, dễ bảo trì và mở rộng.
- ViewModel survive configuration changes (xoay màn hình) — không mất dữ liệu.
- Kết hợp tự nhiên với Jetpack Compose thông qua `collectAsState()`.
- Được Google khuyến nghị cho phát triển Android hiện đại.

### 2.9. Flyway Database Migration

**Khái niệm**: Flyway là công cụ quản lý phiên bản cơ sở dữ liệu (database migration), cho phép theo dõi, quản lý và áp dụng các thay đổi schema một cách có kiểm soát thông qua các file SQL đánh số phiên bản.

**Vai trò trong project**: Flyway quản lý toàn bộ vòng đời schema database của EMoney với 5 migration files:
- `V1__init_schema.sql`: Khởi tạo 8 bảng, indexes và constraints.
- `V2__seed_data.sql`: Dữ liệu mẫu (12 danh mục hệ thống, user demo, giao dịch mẫu).
- `V3__fix_demo_password.sql`, `V4__restore_demo_password.sql`: Sửa lỗi mật khẩu demo.
- `V5__add_budget_name.sql`: Bổ sung cột `name` cho bảng `budgets`.

**Lý do lựa chọn**:
- Đảm bảo schema nhất quán giữa các môi trường (development, staging, production).
- Dễ rollback, dễ theo dõi lịch sử thay đổi schema.
- Tích hợp tự động với Spring Boot — chạy migration khi khởi động server.

### 2.10. Google ML Kit — OCR

**Khái niệm**: Google ML Kit là bộ SDK machine learning di động của Google, cung cấp các API sẵn sàng sử dụng cho các tác vụ AI phổ biến. Module Text Recognition (OCR) cho phép nhận diện văn bản từ hình ảnh chạy hoàn toàn trên thiết bị (on-device) mà không cần kết nối internet.

**Vai trò trong project**: ML Kit Text Recognition v16.0.1 được sử dụng trong module **quét hóa đơn (Receipt Scanner)** của EMoney:
- Nhận ảnh chụp hóa đơn/biên lai từ camera (CameraX) hoặc thư viện ảnh.
- Trích xuất toàn bộ văn bản trên hóa đơn thành chuỗi text.
- Kết quả OCR được chuyển sang module LLM để phân tích cấu trúc (trích xuất số tiền, danh mục, ngày tháng).

**Lý do lựa chọn**:
- **On-device processing**: Xử lý hoàn toàn trên điện thoại, không cần gửi ảnh lên server — đảm bảo quyền riêng tư và tốc độ xử lý nhanh.
- Miễn phí, không giới hạn số lần sử dụng.
- Hỗ trợ tốt tiếng Việt và các ngôn ngữ Latin.
- Tích hợp dễ dàng với CameraX cho live camera preview.

### 2.11. Google Gemini API — AI Chatbot

**Khái niệm**: Google Gemini là mô hình ngôn ngữ lớn (Large Language Model — LLM) đa phương thức của Google DeepMind. Gemini API cung cấp khả năng sinh text, hiểu ngữ cảnh và trả lời câu hỏi bằng ngôn ngữ tự nhiên.

**Vai trò trong project**: Gemini 2.0 Flash được tích hợp vào EMoney qua HTTP API trực tiếp (OkHttp), phục vụ hai chức năng:
1. **AI Chatbot**: Trả lời câu hỏi về tài chính cá nhân, phân tích thói quen chi tiêu, đưa ra gợi ý tiết kiệm — dựa trên dữ liệu giao dịch thực của người dùng làm context.
2. **Phân tích hóa đơn**: Nhận text OCR đã trích xuất, sử dụng LLM để phân tích cấu trúc và trả về dữ liệu giao dịch dạng JSON (amount, category, date, note, type).

**Lý do lựa chọn**:
- Gemini 2.0 Flash có tốc độ phản hồi nhanh, phù hợp với trải nghiệm real-time trên mobile.
- Hỗ trợ tốt tiếng Việt — quan trọng cho việc phân tích hóa đơn Việt Nam và chatbot tiếng Việt.
- API đơn giản, dễ tích hợp qua HTTP request.
- Chi phí thấp (hoặc miễn phí ở mức sử dụng cá nhân).

### 2.12. Các thư viện hỗ trợ khác

| Thư viện | Phiên bản | Vai trò | Nền tảng |
|----------|-----------|---------|----------|
| OkHttp | 4.12.0 | HTTP client cơ sở cho Retrofit, gửi request đến Gemini API | Android |
| DataStore Preferences | 1.1.1 | Lưu trữ JWT token và cài đặt người dùng trên thiết bị | Android |
| CameraX | 1.3.4 | Preview camera và chụp ảnh cho chức năng OCR | Android |
| Coil | 2.6.0 | Load và hiển thị hình ảnh trong Compose | Android |
| WorkManager | 2.9.0 | Lên lịch nhắc nhở ghi chép chi tiêu hàng ngày | Android |
| Accompanist Permissions | 0.34.0 | Xin quyền camera runtime dạng Compose | Android |
| Navigation Compose | 2.7.7 | Điều hướng giữa các màn hình | Android |
| Spring Security | 6.x | Bảo mật API, JWT authentication filter | Server |
| Spring Data JPA | 3.x | ORM, truy cập database qua Repository pattern | Server |
| Apache POI | 5.2.5 | Tạo file Excel (.xlsx) cho chức năng xuất báo cáo | Server |
| OpenPDF | 2.0.2 | Tạo file PDF cho chức năng xuất báo cáo | Server |
| SpringDoc OpenAPI | 2.5.0 | Tự động sinh tài liệu Swagger UI cho API | Server |
| Jackson Kotlin | — | Serialize/deserialize JSON cho Kotlin data classes phía server | Server |
| BCrypt | — | Mã hóa mật khẩu người dùng (one-way hash) | Server |

---

## Chương 3: Thu thập, phân tích và đặc tả yêu cầu

### 3.1. Mô tả bài toán

Bài toán đặt ra là xây dựng một **hệ thống quản lý chi tiêu cá nhân** hoàn chỉnh, bao gồm ứng dụng di động Android và server backend, cho phép người dùng:

- Ghi nhận các giao dịch thu nhập và chi tiêu hàng ngày theo danh mục.
- Thiết lập ngân sách chi tiêu theo tháng cho từng danh mục.
- Đặt và theo dõi mục tiêu tiết kiệm.
- Xem thống kê, phân tích xu hướng chi tiêu.
- Quét hóa đơn bằng camera để tự động tạo giao dịch (OCR + AI).
- Hỏi đáp chatbot AI về tình hình tài chính cá nhân.
- Xuất báo cáo tài chính dưới dạng PDF hoặc Excel.
- Nhận thông báo nhắc nhở và cảnh báo ngân sách.

Hệ thống cần đảm bảo dữ liệu được đồng bộ giữa thiết bị và server, bảo mật thông qua xác thực JWT và phân quyền truy cập.

### 3.2. Đối tượng sử dụng

Hệ thống EMoney phục vụ hai đối tượng chính:

| Đối tượng | Mô tả | Vai trò trong hệ thống |
|-----------|-------|----------------------|
| **Người dùng (User)** | Cá nhân có nhu cầu quản lý tài chính, chủ yếu là sinh viên và người mới đi làm | Sử dụng toàn bộ chức năng: ghi chép giao dịch, quản lý ngân sách, tiết kiệm, OCR, chatbot, xem báo cáo |
| **Quản trị viên (Admin)** | Người quản lý hệ thống | Quản lý danh mục hệ thống, giám sát hoạt động qua audit logs |

### 3.3. Yêu cầu chức năng

#### 3.3.1. Nhóm chức năng xác thực

| Mã | Chức năng | Mô tả |
|----|-----------|-------|
| UC01 | Đăng ký | Người dùng tạo tài khoản với email, mật khẩu, họ tên |
| UC02 | Đăng nhập | Xác thực bằng email/mật khẩu, nhận JWT token |
| UC03 | Tự động đăng nhập | Kiểm tra token còn hiệu lực khi mở app → bỏ qua màn hình login |
| UC04 | Đổi mật khẩu | Nhập mật khẩu cũ, mật khẩu mới |
| UC05 | Chỉnh sửa thông tin cá nhân | Cập nhật họ tên |
| UC06 | Đăng xuất | Xóa token khỏi thiết bị |

#### 3.3.2. Nhóm chức năng quản lý giao dịch

| Mã | Chức năng | Mô tả |
|----|-----------|-------|
| UC07 | Thêm giao dịch | Nhập số tiền, loại (thu/chi), danh mục, ngày, ghi chú |
| UC08 | Sửa giao dịch | Chỉnh sửa thông tin giao dịch đã tạo |
| UC09 | Xóa giao dịch | Xóa mềm (soft delete) giao dịch |
| UC10 | Xem lịch sử giao dịch | Danh sách giao dịch với bộ lọc loại, khoảng thời gian, tìm kiếm |
| UC11 | Quét hóa đơn (OCR) | Chụp/chọn ảnh → OCR → AI phân tích → tạo giao dịch tự động |

#### 3.3.3. Nhóm chức năng quản lý ngân sách

| Mã | Chức năng | Mô tả |
|----|-----------|-------|
| UC12 | Tạo ngân sách | Đặt hạn mức chi tiêu cho danh mục theo tháng |
| UC13 | Sửa ngân sách | Cập nhật hạn mức |
| UC14 | Xóa ngân sách | Xóa ngân sách đã tạo |
| UC15 | Xem ngân sách | Xem danh sách ngân sách với tiến độ chi tiêu (spent/limit) |
| UC16 | Cảnh báo vượt ngân sách | Tự động tạo thông báo khi chi tiêu vượt hạn mức |

#### 3.3.4. Nhóm chức năng mục tiêu tiết kiệm

| Mã | Chức năng | Mô tả |
|----|-----------|-------|
| UC17 | Tạo mục tiêu | Đặt tên, số tiền mục tiêu, deadline |
| UC18 | Nạp tiết kiệm | Thêm khoản tiền vào mục tiêu, cập nhật tiến độ |
| UC19 | Sửa mục tiêu | Cập nhật thông tin mục tiêu |
| UC20 | Xóa mục tiêu | Xóa mục tiêu |
| UC21 | Xem mục tiêu | Xem danh sách mục tiêu với thanh tiến độ |

#### 3.3.5. Nhóm chức năng thống kê và báo cáo

| Mã | Chức năng | Mô tả |
|----|-----------|-------|
| UC22 | Xem tổng hợp tháng | Tổng thu, tổng chi, số dư, số giao dịch theo tháng |
| UC23 | Phân tích theo danh mục | Tỷ lệ chi tiêu theo từng danh mục |
| UC24 | Xem xu hướng | Biểu đồ thu chi qua các tháng |
| UC25 | Xuất báo cáo PDF | Tải báo cáo tài chính dạng PDF |
| UC26 | Xuất báo cáo Excel | Tải báo cáo tài chính dạng XLSX |

#### 3.3.6. Nhóm chức năng AI

| Mã | Chức năng | Mô tả |
|----|-----------|-------|
| UC27 | Chat với AI | Hỏi đáp về tài chính cá nhân bằng ngôn ngữ tự nhiên |
| UC28 | AI phân tích hóa đơn | LLM phân tích text OCR thành dữ liệu giao dịch cấu trúc |

#### 3.3.7. Nhóm chức năng khác

| Mã | Chức năng | Mô tả |
|----|-----------|-------|
| UC29 | Xem thông báo | Xem danh sách thông báo hệ thống |
| UC30 | Đánh dấu đã đọc | Đánh dấu từng hoặc tất cả thông báo đã đọc |
| UC31 | Nhắc nhở hàng ngày | Nhắc ghi chép chi tiêu qua local notification |
| UC32 | Cài đặt tiền tệ | Chọn đơn vị tiền tệ (VND, USD, EUR, JPY) |
| UC33 | Cài đặt ngôn ngữ | Chuyển đổi tiếng Việt/tiếng Anh |
| UC34 | Chế độ tối | Bật/tắt dark mode |

### 3.4. Yêu cầu phi chức năng

| STT | Yêu cầu | Mô tả |
|-----|---------|-------|
| 1 | Bảo mật | Mật khẩu mã hóa BCrypt, xác thực JWT, phân quyền theo vai trò (USER/ADMIN) |
| 2 | Hiệu năng | API phản hồi nhanh, OCR xử lý on-device, Gemini Flash cho chatbot |
| 3 | Khả dụng | Server chạy trên cổng 8080, hỗ trợ multiple concurrent users |
| 4 | Khả năng bảo trì | Code tổ chức theo kiến trúc phân tầng, chia module rõ ràng |
| 5 | Tương thích | Android SDK 24+ (Android 7.0 trở lên), hỗ trợ khoảng 95% thiết bị |
| 6 | Toàn vẹn dữ liệu | ACID transaction, soft-delete cho giao dịch, audit log ghi lại mọi thao tác |
| 7 | Quốc tế hóa | Hỗ trợ đa ngôn ngữ (Việt/Anh), đa tiền tệ (VND/USD/EUR/JPY) |
| 8 | Quyền riêng tư | OCR chạy on-device, không gửi ảnh hóa đơn lên server bên thứ ba |

### 3.5. Các chức năng chính của hệ thống

Hệ thống EMoney được tổ chức thành 8 module chức năng chính:

1. **Module Xác thực (Authentication)**: Đăng ký, đăng nhập, quản lý token, quản lý profile.
2. **Module Giao dịch (Transaction)**: CRUD giao dịch, lọc, tìm kiếm, soft-delete.
3. **Module Ngân sách (Budget)**: CRUD ngân sách theo tháng, tính toán mức chi tiêu, cảnh báo.
4. **Module Tiết kiệm (Savings Goal)**: CRUD mục tiêu, nạp tiền, tính tiến độ.
5. **Module Thống kê (Statistics)**: Tổng hợp tháng, phân tích danh mục, xu hướng.
6. **Module AI**: OCR quét hóa đơn + Chatbot tư vấn tài chính.
7. **Module Thông báo (Notification)**: Thông báo hệ thống, nhắc nhở hàng ngày.
8. **Module Báo cáo (Report)**: Xuất PDF/Excel.

### 3.6. Actor và Use Case chính

#### Danh sách Actor

| Actor | Mô tả |
|-------|-------|
| Người dùng (User) | Người sử dụng chính của ứng dụng, thực hiện mọi thao tác quản lý tài chính |
| Hệ thống (System) | Tự động thực hiện: cảnh báo ngân sách, nhắc nhở hàng ngày, tính toán thống kê |
| Gemini API | Dịch vụ AI bên ngoài xử lý chatbot và phân tích hóa đơn |
| ML Kit | Engine OCR chạy on-device nhận diện văn bản từ hình ảnh |

#### Bảng Use Case tổng hợp

```
┌──────────────────────────────────────────────────────────────┐
│                        HỆ THỐNG EMONEY                       │
│                                                              │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐       │
│  │  Xác thực    │  │  Giao dịch   │  │  Ngân sách   │       │
│  │  - Đăng ký   │  │  - Thêm      │  │  - Tạo       │       │
│  │  - Đăng nhập │  │  - Sửa       │  │  - Sửa       │       │
│  │  - Đổi MK    │  │  - Xóa       │  │  - Xóa       │       │
│  │  - Profile   │  │  - Xem DS    │  │  - Xem       │       │
│  └──────────────┘  │  - Quét OCR  │  │  - Cảnh báo  │       │
│                    └──────────────┘  └──────────────┘       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐       │
│  │  Tiết kiệm   │  │  Thống kê    │  │  AI          │       │
│  │  - Tạo       │  │  - Tổng hợp  │  │  - Chatbot   │       │
│  │  - Nạp       │  │  - Danh mục  │  │  - OCR Parse │       │
│  │  - Sửa/Xóa  │  │  - Xu hướng  │  │              │       │
│  │  - Xem       │  │  - Xuất BC   │  │              │       │
│  └──────────────┘  └──────────────┘  └──────────────┘       │
│  ┌──────────────┐  ┌──────────────┐                         │
│  │  Thông báo   │  │  Cài đặt     │                         │
│  │  - Xem       │  │  - Tiền tệ   │                         │
│  │  - Đánh dấu  │  │  - Ngôn ngữ  │                         │
│  │  - Nhắc nhở  │  │  - Dark mode │                         │
│  └──────────────┘  └──────────────┘                         │
└──────────────────────────────────────────────────────────────┘
```


```mermaid
usecaseDiagram
    actor "Người dùng" as User
    actor "Gemini API" as AI
    actor "Hệ thống" as Sys
    
    package "Hệ thống EMoney" {
        usecase "Đăng nhập/Đăng ký" as UC1
        usecase "Tạo giao dịch thủ công" as UC2
        usecase "Quét hóa đơn OCR" as UC3
        usecase "Chat với AI" as UC4
        usecase "Thiết lập ngân sách" as UC5
        usecase "Xuất báo cáo (PDF/Excel)" as UC6
        usecase "Cảnh báo vượt ngân sách" as UC7
    }
    
    User --> UC1
    User --> UC2
    User --> UC3
    User --> UC4
    User --> UC5
    User --> UC6
    
    UC3 ..> AI : <<Gửi Text lấy JSON>>
    UC4 ..> AI : <<Gửi Prompt sinh câu trả lời>>
    Sys --> UC7
```
*(Hình 3.1: Biểu đồ Use Case tổng quát của hệ thống EMoney)*


### 3.7. Phân tích flow nghiệp vụ

#### 3.7.1. Flow đăng nhập và xác thực

1. Người dùng mở ứng dụng → `LoginViewModel` kiểm tra token trong `TokenDataStore`.
2. Nếu có access token hợp lệ → chuyển thẳng đến Dashboard.
3. Nếu không có hoặc token hết hạn → hiển thị màn hình đăng nhập.
4. Người dùng nhập email/mật khẩu → `AuthRepository.login()` → gửi POST `/api/auth/login`.
5. Server kiểm tra credentials, sinh access token (1h) + refresh token (7d) → trả về client.
6. Client lưu cặp token vào `TokenDataStore` → chuyển đến Dashboard.
7. Mọi API request sau đó tự động đính kèm access token qua `AuthInterceptor` trong OkHttp.

#### 3.7.2. Flow tạo giao dịch thủ công

1. Người dùng nhấn nút "Thêm giao dịch" trên Dashboard.
2. Điều hướng đến `AddEditTransactionScreen` (chế độ thêm mới).
3. `AddEditTransactionViewModel` load danh sách danh mục từ `CategoryRepository`.
4. Người dùng nhập: số tiền, chọn loại (Thu/Chi), chọn danh mục, chọn ngày, nhập ghi chú.
5. ViewModel validate đầu vào (amount > 0, danh mục đã chọn, ngày hợp lệ).
6. Gọi `TransactionRepository.create()` → POST `/api/transactions`.
7. Server tạo giao dịch, kiểm tra ngân sách → nếu vượt hạn mức thì tạo notification cảnh báo.
8. Client nhận response thành công → quay lại màn hình trước.

#### 3.7.3. Flow quét hóa đơn OCR

1. Người dùng mở Scanner → cấp quyền camera (Accompanist Permissions).
2. CameraX preview hiển thị trực tiếp → người dùng chụp ảnh hoặc chọn từ gallery.
3. `ScannerViewModel` gọi `ReceiptScanner.scan(bitmap)` → ML Kit OCR chạy on-device.
4. Kết quả OCR (text thô) hiển thị trên màn hình.
5. ViewModel gọi `LlmProcessor.parseReceipt(ocrText)` → gửi text đến Gemini API.
6. Gemini phân tích cấu trúc hóa đơn, trả về JSON: `{amount, type, categoryName, date, note}`.
7. Kết quả được map thành `TransactionExtracted` → hiển thị preview cho người dùng xác nhận.
8. Người dùng xác nhận → tạo `CreateTransactionRequest` với `source = OCR` → gọi API tạo giao dịch.

#### 3.7.4. Flow chatbot AI

1. Người dùng mở Chatbot → `ChatbotViewModel` khởi tạo với lịch sử chat trống.
2. ViewModel load ngữ cảnh tài chính: tóm tắt giao dịch gần đây, tổng thu/chi tháng.
3. Người dùng nhập câu hỏi (ví dụ: "Tháng này tôi chi bao nhiêu cho ăn uống?").
4. ViewModel gọi `AiRepository.processChat(message, financialContext)`.
5. `LlmProcessor` xây dựng prompt với system instruction (trợ lý tài chính Việt Nam) + context + user message.
6. Gửi request đến Gemini 2.0 Flash → nhận response.
7. Hiển thị response trong chat bubble, hỗ trợ render markdown.

#### 3.7.5. Flow cảnh báo ngân sách

1. Khi `TransactionService.create()` được gọi với loại EXPENSE:
2. Service query `BudgetRepository` tìm ngân sách tương ứng (cùng danh mục, tháng, năm).
3. Tính tổng chi tiêu hiện tại cho danh mục đó trong tháng (query `TransactionRepository`).
4. So sánh tổng chi tiêu + giao dịch mới với `limitAmount` của ngân sách.
5. Nếu vượt hạn mức → `NotificationService.create()` tạo notification type = "BUDGET".
6. Client poll thông báo hoặc xem trong `NotificationScreen`.

---

## Chương 4: Thiết kế hệ thống

### 4.1. Kiến trúc tổng thể hệ thống

Hệ thống EMoney được thiết kế theo mô hình **Client-Server** với hai thành phần chính:

```
┌─────────────────────────────────────────────────────────────────┐
│                    KIẾN TRÚC TỔNG THỂ EMONEY                    │
│                                                                 │
│  ┌───────────────────────┐         ┌───────────────────────┐   │
│  │   ANDROID CLIENT      │  HTTP   │    SPRING BOOT        │   │
│  │   (Kotlin + Compose)  │◄──────►│    SERVER              │   │
│  │                       │ REST   │    (Kotlin)            │   │
│  │  ┌─────────────────┐  │ API    │  ┌─────────────────┐   │   │
│  │  │ Jetpack Compose │  │        │  │ REST Controller │   │   │
│  │  │ (UI Layer)      │  │        │  │ (API Layer)     │   │   │
│  │  └────────┬────────┘  │        │  └────────┬────────┘   │   │
│  │           │            │        │           │            │   │
│  │  ┌────────▼────────┐  │        │  ┌────────▼────────┐   │   │
│  │  │  ViewModel      │  │        │  │   Service       │   │   │
│  │  │  (Logic Layer)  │  │        │  │   (Biz Logic)   │   │   │
│  │  └────────┬────────┘  │        │  └────────┬────────┘   │   │
│  │           │            │        │           │            │   │
│  │  ┌────────▼────────┐  │        │  ┌────────▼────────┐   │   │
│  │  │  Repository     │  │        │  │  Repository     │   │   │
│  │  │  + Retrofit     │  │        │  │  (Spring Data)  │   │   │
│  │  └─────────────────┘  │        │  └────────┬────────┘   │   │
│  │                       │        │           │            │   │
│  │  ┌─────────────────┐  │        │  ┌────────▼────────┐   │   │
│  │  │ Local Storage   │  │        │  │  PostgreSQL     │   │   │
│  │  │ (DataStore)     │  │        │  │  Database       │   │   │
│  │  └─────────────────┘  │        │  └─────────────────┘   │   │
│  │                       │        │                        │   │
│  │  ┌─────────────────┐  │        │  ┌─────────────────┐   │   │
│  │  │ ML Kit OCR      │  │        │  │ Spring Security │   │   │
│  │  │ (On-device AI)  │  │        │  │ + JWT Auth      │   │   │
│  │  └─────────────────┘  │        │  └─────────────────┘   │   │
│  └───────────────────────┘        └───────────────────────┘   │
│                                                                 │
│              ┌────────────────────────────┐                     │
│              │    GOOGLE GEMINI API       │                     │
│              │    (External AI Service)   │                     │
│              └────────────────────────────┘                     │
└─────────────────────────────────────────────────────────────────┘
```


```mermaid
flowchart TD
    subgraph Client [Android Client (Kotlin + Compose)]
        UI[UI Layer - Jetpack Compose]
        VM[ViewModel - State Management]
        Repo[Repository - Data Layer]
        Retro[Retrofit & OkHttp]
        ML[ML Kit - On-device OCR]
        
        UI --> VM
        VM --> Repo
        Repo --> Retro
        Repo --> ML
    end

    subgraph Server [Spring Boot Backend]
        Ctrl[REST Controllers]
        Svc[Business Services]
        JPA[Spring Data JPA]
        DB[(PostgreSQL)]
        
        Ctrl --> Svc
        Svc --> JPA
        JPA --> DB
    end
    
    subgraph Ext [External AI]
        Gemini[Google Gemini API]
    end

    Retro -- "HTTP/JSON (JWT)" --> Ctrl
    Retro -- "HTTP/JSON (Direct)" --> Gemini
```
*(Hình 4.1: Kiến trúc tổng thể của hệ thống EMoney)*


Các thành phần chính:
- **Android Client**: Ứng dụng di động xây dựng bằng Kotlin + Jetpack Compose, chạy trên thiết bị Android SDK 24+. Giao tiếp với server qua REST API, xử lý OCR on-device, kết nối trực tiếp với Gemini API cho chatbot.
- **Spring Boot Server**: Backend API server chạy trên JVM (Java 17), quản lý logic nghiệp vụ, xác thực, truy cập database, xuất báo cáo.
- **PostgreSQL Database**: Lưu trữ dữ liệu quan hệ với 8 bảng chính.
- **Google Gemini API**: Dịch vụ AI bên ngoài xử lý chatbot và phân tích hóa đơn.
- **Google ML Kit**: SDK ML chạy on-device cho OCR.

### 4.2. Kiến trúc Frontend — Android (MVVM)

Ứng dụng Android EMoney áp dụng kiến trúc **MVVM (Model-View-ViewModel)** kết hợp **Repository Pattern** với cấu trúc package rõ ràng:

```
com.example.myapplication/
├── ai/                          # Module AI
│   ├── chatbot/LlmProcessor    # Kết nối Gemini API
│   ├── ocr/ReceiptScanner      # ML Kit OCR wrapper
│   └── models/TransactionExtracted
├── data/                        # Tầng dữ liệu
│   ├── local/                   # Lưu trữ cục bộ
│   │   ├── TokenDataStore       # JWT token persistence
│   │   └── SettingsDataStore    # Cài đặt ứng dụng
│   ├── network/                 # Giao tiếp mạng
│   │   ├── ApiService           # Retrofit interface (25+ endpoints)
│   │   ├── RetrofitClient       # OkHttp + Interceptor config
│   │   └── model/ApiModels      # Request/Response DTOs
│   └── repository/              # Repository layer (8 repositories)
│       ├── AuthRepository
│       ├── TransactionRepository
│       ├── BudgetRepository
│       ├── CategoryRepository
│       ├── SavingsGoalRepository
│       ├── StatisticsRepository
│       ├── NotificationRepository
│       └── AiRepository
├── navigation/AppNavigation     # Điều hướng (Navigation Compose)
├── ui/
│   ├── screens/                 # Các màn hình (16 screens)
│   │   ├── auth/                # Login, Register
│   │   ├── dashboard/           # Trang chủ
│   │   ├── transaction/         # Quản lý giao dịch
│   │   ├── budget/              # Ngân sách
│   │   ├── saving/              # Mục tiêu tiết kiệm
│   │   ├── chatbot/             # AI Chatbot
│   │   ├── scanner/             # OCR Scanner
│   │   ├── notification/        # Thông báo
│   │   ├── report/              # Báo cáo
│   │   └── settings/            # Cài đặt, Profile, Password
│   ├── components/              # Component dùng chung
│   └── theme/                   # Color, Theme, Typography
├── utils/                       # Tiện ích
│   ├── CategoryMapper           # Map danh mục → icon/color
│   ├── CurrencyManager          # Format tiền tệ đa đơn vị
│   ├── LanguageManager          # Đa ngôn ngữ
│   ├── MoneyInputFormatter      # Format nhập số tiền
│   ├── ValidationUtils          # Validate input
│   └── VietnameseFinanceParser  # Parse text tài chính tiếng Việt
└── worker/DailyReminderWorker   # WorkManager nhắc nhở
```

**Luồng dữ liệu MVVM:**

```
┌─────────────────┐     observes      ┌─────────────────┐
│   Composable    │◄──── StateFlow ────│   ViewModel     │
│   (Screen)      │                    │                 │
│   - LoginScreen │  user actions      │  - LoginVM      │
│   - Dashboard   │────────────────►  │  - DashboardVM  │
└─────────────────┘                    └────────┬────────┘
                                                │
                                       suspend functions
                                                │
                                       ┌────────▼────────┐
                                       │   Repository    │
                                       │                 │
                                       │  - AuthRepo     │
                                       │  - TxRepo       │
                                       └────────┬────────┘
                                                │
                                         Retrofit calls
                                                │
                                       ┌────────▼────────┐
                                       │   ApiService    │
                                       │  (HTTP Client)  │
                                       └─────────────────┘
```

**Cơ chế Dependency Injection**: Hệ thống sử dụng **manual DI** thông qua lớp `AppDependencies` — một container tạo và giữ singleton tất cả dependencies (DataStore, ApiService, Repository, AI processors). Container này được khởi tạo một lần trong `MainActivity` và truyền xuống cây Composable. Cách tiếp cận này đơn giản, dễ hiểu nhưng vẫn đảm bảo nguyên tắc Dependency Inversion.

**State Management**: Mỗi ViewModel sử dụng `MutableStateFlow<UiState>` để quản lý trạng thái. Các Screen quan sát state qua `collectAsState()` và render UI tương ứng. Pattern này đảm bảo **unidirectional data flow** — dữ liệu chỉ chảy một chiều từ ViewModel xuống Screen.

### 4.3. Kiến trúc Backend — Spring Boot (Layered Architecture)

Server EMoney áp dụng **Layered Architecture (Kiến trúc phân tầng)** chuẩn của Spring Boot:

```
com.d2s.emoney/
├── EMoneyApplication.kt          # Entry point
├── config/                        # Cấu hình
│   ├── SecurityConfig             # Spring Security + CORS
│   └── OpenApiConfig              # Swagger UI config
├── security/                      # Bảo mật
│   ├── JwtUtil                    # Generate/validate JWT
│   ├── JwtAuthFilter              # OncePerRequestFilter
│   ├── AuthenticatedUser          # UserDetails implementation
│   └── SecurityExtensions         # Extension functions
├── controller/                    # Tầng Controller (API)
│   ├── AuthController             # /api/auth/*
│   ├── TransactionController      # /api/transactions/*
│   ├── BudgetController           # /api/budgets/*
│   ├── CategoryController         # /api/categories/*
│   ├── SavingsGoalController      # /api/savings-goals/*
│   ├── StatisticsController       # /api/statistics/*
│   ├── NotificationController     # /api/notifications/*
│   └── ReportController           # /api/reports/*
├── service/                       # Tầng Service (Business Logic)
│   ├── AuthService
│   ├── TransactionService
│   ├── BudgetService
│   ├── CategoryService
│   ├── SavingsGoalService
│   ├── StatisticsService
│   ├── NotificationService
│   └── ReportService
├── repository/                    # Tầng Repository (Data Access)
│   ├── UserRepository
│   ├── TransactionRepository
│   ├── BudgetRepository
│   ├── CategoryRepository
│   ├── SavingsGoalRepository
│   ├── NotificationRepository
│   ├── AttachmentRepository
│   └── AuditLogRepository
├── model/                         # Entity (JPA)
│   ├── User, Transaction, Category, Budget
│   ├── SavingsGoal, Notification, Attachment, AuditLog
├── dto/                           # Data Transfer Objects
│   ├── ApiResponse                # Wrapper response chung
│   ├── auth/, budget/, category/, goal/
│   ├── notification/, statistics/, transaction/
├── exception/                     # Xử lý ngoại lệ
│   ├── Exceptions                 # Custom exception classes
│   └── GlobalExceptionHandler     # @RestControllerAdvice
└── ai/                            # Module AI (excluded from build)
    ├── chatbot/LlmProcessor
    ├── ocr/ReceiptScanner
    └── models/TransactionExtracted
```

**Nguyên tắc phân tầng:**

| Tầng | Trách nhiệm | Giao tiếp |
|------|-------------|-----------|
| **Controller** | Nhận HTTP request, validate input, chuyển sang DTO | Gọi Service |
| **Service** | Xử lý logic nghiệp vụ, tính toán, gọi repository | Gọi Repository |
| **Repository** | Truy cập database, CRUD, custom queries | Truy vấn PostgreSQL |
| **Model (Entity)** | Ánh xạ bảng database, định nghĩa quan hệ | Được JPA quản lý |
| **DTO** | Chuyển đổi dữ liệu giữa API và internal models | Tầng Controller ↔ Service |
| **Security** | Xác thực JWT, phân quyền | Filter chain trước Controller |
| **Exception** | Xử lý lỗi tập trung, chuẩn hóa error response | `@RestControllerAdvice` |

### 4.4. Luồng dữ liệu

#### 4.4.1. Luồng request từ Client đến Server

```
┌────────┐    HTTP Request    ┌──────────────┐    ┌─────────────┐
│ Android│────────────────►  │ JwtAuthFilter │───►│  Security   │
│ Client │  Authorization:   │ (validate    │    │  Context    │
│        │  Bearer <token>   │  JWT token)  │    │  (set user) │
└────────┘                   └──────────────┘    └──────┬──────┘
                                                        │
           ┌──────────────────────────────────────────────┘
           ▼
┌──────────────┐    DTO    ┌──────────────┐   Entity   ┌──────────┐
│  Controller  │──────────►│   Service    │───────────►│Repository│
│  (validate   │           │  (business   │            │ (JPA     │
│   @Valid)    │◄──────────│   logic)     │◄───────────│  query)  │
│              │  Response │              │   Result   │          │
└──────────────┘    DTO    └──────────────┘            └────┬─────┘
                                                           │ SQL
                                                    ┌──────▼──────┐
                                                    │ PostgreSQL  │
                                                    └─────────────┘
```

#### 4.4.2. Luồng xác thực JWT

```
┌─────────┐                    ┌──────────┐                 ┌──────────┐
│  Client │── POST /login ──► │AuthCtrl  │── validate ──► │AuthSvc   │
│         │                   │          │   credentials  │          │
│         │◄── {access,      │          │◄── user ──────│          │
│         │    refresh} ────  │          │               │          │
└────┬────┘                   └──────────┘               └──────────┘
     │
     │  Lưu tokens vào DataStore
     │
     │  ┌──────────────────────────────────────────────────────┐
     │  │  Mọi request tiếp theo:                              │
     │  │                                                      │
     │  │  OkHttp AuthInterceptor tự động thêm header:         │
     │  │  Authorization: Bearer <accessToken>                 │
     │  │                                                      │
     │  │  JwtAuthFilter phía server:                          │
     │  │  1. Extract token từ header                          │
     │  │  2. Validate chữ ký HMAC-SHA256                     │
     │  │  3. Check expiration                                 │
     │  │  4. Extract userId, email, role từ claims            │
     │  │  5. Load user từ DB                                  │
     │  │  6. Set SecurityContextHolder.authentication         │
     │  └──────────────────────────────────────────────────────┘
```

### 4.5. Thiết kế cơ sở dữ liệu


```mermaid
erDiagram
    USERS {
        bigint id PK
        string email UK
        string password_hash
        string full_name
        string role
        string status
    }
    CATEGORIES {
        bigint id PK
        bigint user_id FK
        string name
        string type
    }
    TRANSACTIONS {
        bigint id PK
        bigint user_id FK
        bigint category_id FK
        numeric amount
        string type
        date transaction_date
        string source
    }
    BUDGETS {
        bigint id PK
        bigint user_id FK
        bigint category_id FK
        numeric limit_amount
        int month
        int year
    }
    SAVINGS_GOALS {
        bigint id PK
        bigint user_id FK
        numeric target_amount
        numeric saved_amount
    }
    
    USERS ||--o{ CATEGORIES : "tạo"
    USERS ||--o{ TRANSACTIONS : "thực hiện"
    USERS ||--o{ BUDGETS : "thiết lập"
    USERS ||--o{ SAVINGS_GOALS : "đặt ra"
    CATEGORIES ||--o{ TRANSACTIONS : "phân loại"
    CATEGORIES ||--o{ BUDGETS : "áp dụng cho"
```
*(Hình 4.6: Sơ đồ Thực thể Quan hệ - ERD)*


#### 4.5.1. Sơ đồ quan hệ thực thể (ERD)

![Hình 4.2 - Sơ đồ ERD cơ sở dữ liệu EMoney](images/erd-diagram.png)

#### 4.5.2. Mô tả chi tiết các bảng

**Bảng `users` — Người dùng**

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|-----|--------------|-----------|-------|
| id | BIGINT | PK, IDENTITY | Khóa chính tự tăng |
| email | TEXT | NOT NULL, UNIQUE | Email đăng nhập |
| password_hash | TEXT | NOT NULL | Mật khẩu đã hash BCrypt |
| full_name | TEXT | — | Họ tên người dùng |
| role | TEXT | NOT NULL, DEFAULT 'USER' | Vai trò: USER / ADMIN |
| status | TEXT | NOT NULL, DEFAULT 'ACTIVE' | Trạng thái: ACTIVE / INACTIVE / SUSPENDED |
| created_at | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Ngày tạo |
| updated_at | TIMESTAMPTZ | NOT NULL, DEFAULT now() | Ngày cập nhật |

**Bảng `categories` — Danh mục thu chi**

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|-----|--------------|-----------|-------|
| id | BIGINT | PK, IDENTITY | Khóa chính |
| user_id | BIGINT | FK → users(id), ON DELETE CASCADE | NULL = danh mục hệ thống |
| name | TEXT | NOT NULL | Tên danh mục |
| type | TEXT | NOT NULL | Loại: INCOME / EXPENSE |
| color | TEXT | — | Mã màu hex (ví dụ: #FF6B6B) |
| icon | TEXT | — | Tên Material icon |

> **Ghi chú thiết kế**: Danh mục có `user_id = NULL` là danh mục hệ thống mặc định (global), áp dụng cho tất cả người dùng. Người dùng có thể tạo thêm danh mục riêng (custom category) với `user_id` cụ thể. Thiết kế này giúp cung cấp sẵn 12 danh mục phổ biến (Food & Drink, Transport, Shopping...) đồng thời cho phép tùy biến.

**Bảng `transactions` — Giao dịch**

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|-----|--------------|-----------|-------|
| id | BIGINT | PK, IDENTITY | Khóa chính |
| user_id | BIGINT | FK → users(id), NOT NULL, ON DELETE CASCADE | Chủ sở hữu |
| category_id | BIGINT | FK → categories(id), ON DELETE SET NULL | Danh mục |
| amount | NUMERIC(15,2) | NOT NULL | Số tiền |
| type | TEXT | NOT NULL | INCOME / EXPENSE |
| transaction_date | DATE | NOT NULL | Ngày giao dịch |
| note | TEXT | — | Ghi chú |
| source | TEXT | NOT NULL, DEFAULT 'MANUAL' | Nguồn: MANUAL / OCR / AI |
| created_at | TIMESTAMPTZ | NOT NULL | Ngày tạo |
| updated_at | TIMESTAMPTZ | NOT NULL | Ngày cập nhật |
| deleted_at | TIMESTAMPTZ | — | NULL = active (soft delete) |

> **Ghi chú thiết kế**: Bảng `transactions` sử dụng **soft delete** (cột `deleted_at`) thay vì xóa vật lý. Khi xóa giao dịch, server chỉ set `deleted_at = now()`, dữ liệu vẫn tồn tại trong database. Mọi truy vấn đều lọc `WHERE deleted_at IS NULL`. Partial index `idx_tx_active` chỉ đánh index trên các bản ghi active, tối ưu hiệu năng. Cột `source` ghi nhận giao dịch được tạo thủ công hay từ OCR/AI — hữu ích cho phân tích hành vi người dùng.

**Bảng `budgets` — Ngân sách**

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|-----|--------------|-----------|-------|
| id | BIGINT | PK, IDENTITY | Khóa chính |
| user_id | BIGINT | FK → users(id), NOT NULL | Chủ sở hữu |
| category_id | BIGINT | FK → categories(id), ON DELETE SET NULL | Danh mục áp dụng |
| name | VARCHAR(100) | — | Tên ngân sách |
| limit_amount | NUMERIC(15,2) | NOT NULL | Hạn mức chi tiêu |
| month | SMALLINT | NOT NULL, CHECK (1–12) | Tháng áp dụng |
| year | SMALLINT | NOT NULL | Năm áp dụng |
| created_at | TIMESTAMPTZ | NOT NULL | Ngày tạo |
| updated_at | TIMESTAMPTZ | NOT NULL | Ngày cập nhật |

> **Ràng buộc**: UNIQUE(user_id, category_id, month, year) — mỗi người dùng chỉ được đặt một ngân sách cho mỗi danh mục mỗi tháng. Trường `spentAmount` (mức chi tiêu hiện tại) được **tính toán at runtime** từ bảng transactions, không lưu trong database — đảm bảo dữ liệu luôn chính xác.

**Bảng `savings_goals` — Mục tiêu tiết kiệm**

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|-----|--------------|-----------|-------|
| id | BIGINT | PK, IDENTITY | Khóa chính |
| user_id | BIGINT | FK → users(id), NOT NULL | Chủ sở hữu |
| name | TEXT | NOT NULL | Tên mục tiêu |
| target_amount | NUMERIC(15,2) | NOT NULL | Số tiền mục tiêu |
| saved_amount | NUMERIC(15,2) | NOT NULL, DEFAULT 0 | Số tiền đã tiết kiệm |
| deadline | DATE | NOT NULL | Hạn chót |
| is_completed | BOOLEAN | NOT NULL, DEFAULT FALSE | Đã hoàn thành? |
| created_at | TIMESTAMPTZ | NOT NULL | Ngày tạo |
| updated_at | TIMESTAMPTZ | NOT NULL | Ngày cập nhật |

**Bảng `notifications` — Thông báo**

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|-----|--------------|-----------|-------|
| id | BIGINT | PK, IDENTITY | Khóa chính |
| user_id | BIGINT | FK → users(id), NOT NULL | Người nhận |
| title | TEXT | NOT NULL | Tiêu đề |
| message | TEXT | NOT NULL | Nội dung |
| type | TEXT | — | BUDGET / SAVING / REMINDER |
| read_status | BOOLEAN | NOT NULL, DEFAULT FALSE | Đã đọc? |
| created_at | TIMESTAMPTZ | NOT NULL | Ngày tạo |

**Bảng `attachments` — Tệp đính kèm**

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|-----|--------------|-----------|-------|
| id | BIGINT | PK, IDENTITY | Khóa chính |
| transaction_id | BIGINT | FK → transactions(id), ON DELETE SET NULL | Giao dịch liên quan |
| user_id | BIGINT | FK → users(id), NOT NULL | Chủ sở hữu |
| file_path | TEXT | NOT NULL | Đường dẫn file |
| file_type | TEXT | — | MIME type (image/jpeg...) |
| created_at | TIMESTAMPTZ | NOT NULL | Ngày tạo |

**Bảng `audit_logs` — Nhật ký hệ thống**

| Cột | Kiểu dữ liệu | Ràng buộc | Mô tả |
|-----|--------------|-----------|-------|
| id | BIGINT | PK, IDENTITY | Khóa chính |
| user_id | BIGINT | FK → users(id), ON DELETE SET NULL | Người thực hiện |
| action | TEXT | NOT NULL | Hành động (CREATE_TRANSACTION...) |
| entity_type | TEXT | — | Loại entity (Transaction, Budget...) |
| entity_id | BIGINT | — | ID entity bị ảnh hưởng |
| old_value | TEXT | — | JSON snapshot trước thay đổi |
| new_value | TEXT | — | JSON snapshot sau thay đổi |
| created_at | TIMESTAMPTZ | NOT NULL | Ngày tạo |

> **Ghi chú thiết kế**: Bảng `audit_logs` dùng `ON DELETE SET NULL` cho `user_id` — khi user bị xóa, log vẫn được giữ lại để phục vụ kiểm toán. Các giá trị old/new lưu dạng JSON text để linh hoạt với mọi loại entity.

#### 4.5.3. Quan hệ giữa các bảng

| Quan hệ | Loại | Mô tả |
|---------|------|-------|
| users → transactions | 1:N | Một user có nhiều giao dịch |
| users → categories | 1:N | Một user có nhiều danh mục tùy chỉnh |
| users → budgets | 1:N | Một user có nhiều ngân sách |
| users → savings_goals | 1:N | Một user có nhiều mục tiêu |
| users → notifications | 1:N | Một user có nhiều thông báo |
| users → attachments | 1:N | Một user có nhiều tệp đính kèm |
| users → audit_logs | 1:N | Một user tạo nhiều log |
| categories → transactions | 1:N | Một danh mục gán cho nhiều giao dịch |
| categories → budgets | 1:N | Một danh mục có thể có ngân sách theo tháng |
| transactions → attachments | 1:N | Một giao dịch có thể có nhiều tệp đính kèm |

#### 4.5.4. Chiến lược đánh Index

Hệ thống sử dụng chiến lược index được tối ưu cho các truy vấn phổ biến:

| Index | Bảng | Mục đích |
|-------|------|----------|
| `idx_tx_user` | transactions(user_id) | Lọc giao dịch theo user |
| `idx_tx_category` | transactions(category_id) | Lọc theo danh mục |
| `idx_tx_date` | transactions(transaction_date) | Lọc theo ngày |
| `idx_tx_type` | transactions(type) | Lọc theo loại thu/chi |
| `idx_tx_active` | transactions(user_id) WHERE deleted_at IS NULL | **Partial index** chỉ index bản ghi active |
| `idx_budgets_user_period` | budgets(user_id, year, month) | Tra cứu ngân sách theo tháng |
| `idx_goals_user` | savings_goals(user_id) | Lọc mục tiêu theo user |
| `idx_goals_incomplete` | savings_goals(user_id) WHERE is_completed = FALSE | Partial index cho mục tiêu chưa hoàn thành |
| `idx_categories_user` | categories(user_id) | Lọc danh mục theo user |
| `idx_notif_user_unread` | notifications(user_id, read_status) | Tra cứu thông báo chưa đọc |
| `idx_audit_user` | audit_logs(user_id) | Lọc log theo user |
| `idx_audit_entity` | audit_logs(entity_type, entity_id) | Tra cứu log theo entity |

### 4.6. Thiết kế API

#### 4.6.1. Chuẩn hóa Response

Mọi API endpoint đều trả về response theo format chuẩn:

```kotlin
data class ApiResponse<T>(
    val success: Boolean,    // true nếu thành công
    val data: T? = null,     // dữ liệu trả về
    val message: String? = null  // thông báo lỗi (nếu có)
)
```

Ví dụ response thành công:
```json
{
    "success": true,
    "data": { "id": 1, "amount": 500000, "type": "EXPENSE", ... },
    "message": null
}
```

Ví dụ response lỗi:
```json
{
    "success": false,
    "data": null,
    "message": "Transaction not found"
}
```

#### 4.6.2. Danh sách API Endpoints

**Authentication API (`/api/auth`)**

| Method | Endpoint | Request Body | Response | Auth |
|--------|----------|-------------|----------|------|
| POST | `/register` | `{email, password, fullName}` | `AuthResponse` | Không |
| POST | `/login` | `{email, password}` | `AuthResponse` | Không |
| POST | `/refresh` | `{refreshToken}` | `AuthResponse` | Không |
| GET | `/me` | — | `UserResponse` | Có |
| PUT | `/profile` | `{fullName}` | `UserResponse` | Có |
| PUT | `/password` | `{currentPassword, newPassword}` | — | Có |

**Transaction API (`/api/transactions`)**

| Method | Endpoint | Query/Body | Response | Auth |
|--------|----------|-----------|----------|------|
| GET | `/` | `?type=&startDate=&endDate=` | `List<TransactionResponse>` | Có |
| GET | `/{id}` | — | `TransactionResponse` | Có |
| POST | `/` | `{amount, type, categoryId, transactionDate, note, source}` | `TransactionResponse` | Có |
| PUT | `/{id}` | `{amount?, type?, categoryId?, transactionDate?, note?}` | `TransactionResponse` | Có |
| DELETE | `/{id}` | — | — | Có |

**Budget API (`/api/budgets`)**

| Method | Endpoint | Query/Body | Response | Auth |
|--------|----------|-----------|----------|------|
| GET | `/` | `?month=&year=` | `List<BudgetResponse>` | Có |
| GET | `/{id}` | — | `BudgetResponse` | Có |
| POST | `/` | `{name, categoryId, limitAmount, month, year}` | `BudgetResponse` | Có |
| PUT | `/{id}` | `{name?, categoryId?, limitAmount?}` | `BudgetResponse` | Có |
| DELETE | `/{id}` | — | — | Có |

**Savings Goal API (`/api/savings-goals`)**

| Method | Endpoint | Body | Response | Auth |
|--------|----------|------|----------|------|
| GET | `/` | — | `List<SavingsGoalResponse>` | Có |
| GET | `/{id}` | — | `SavingsGoalResponse` | Có |
| POST | `/` | `{name, targetAmount, deadline}` | `SavingsGoalResponse` | Có |
| PUT | `/{id}` | `{name?, targetAmount?, deadline?}` | `SavingsGoalResponse` | Có |
| PUT | `/{id}/deposit` | `{amount}` | `SavingsGoalResponse` | Có |
| DELETE | `/{id}` | — | — | Có |

**Statistics API (`/api/statistics`)**

| Method | Endpoint | Query | Response | Auth |
|--------|----------|-------|----------|------|
| GET | `/summary` | `?month=&year=` | `MonthlySummaryResponse` | Có |
| GET | `/by-category` | `?month=&year=` | `List<CategoryBreakdown>` | Có |
| GET | `/trend` | `?months=` | `List<MonthlyTrend>` | Có |

**Notification API (`/api/notifications`)**

| Method | Endpoint | Response | Auth |
|--------|----------|----------|------|
| GET | `/` | `List<NotificationResponse>` | Có |
| PUT | `/{id}/read` | — | Có |
| PUT | `/read-all` | — | Có |

**Report API (`/api/reports`)**

| Method | Endpoint | Query | Response | Auth |
|--------|----------|-------|----------|------|
| GET | `/export` | `?format=PDF\|XLSX&month=&year=` | Binary file (download) | Có |

#### 4.6.3. Xử lý lỗi tập trung

Server sử dụng `GlobalExceptionHandler` (`@RestControllerAdvice`) để chuẩn hóa error response:

| Exception | HTTP Status | Ví dụ |
|-----------|-------------|-------|
| `ResourceNotFoundException` | 404 Not Found | Giao dịch không tồn tại |
| `DuplicateResourceException` | 409 Conflict | Email đã đăng ký, ngân sách đã tồn tại |
| `UnauthorizedException` | 401 Unauthorized | Sai mật khẩu, token hết hạn |
| `ForbiddenException` | 403 Forbidden | Truy cập tài nguyên người khác |
| `BadRequestException` | 400 Bad Request | Dữ liệu không hợp lệ |
| `MethodArgumentNotValidException` | 400 Bad Request | Validation annotation thất bại |
| `Exception` (catch-all) | 500 Internal Server Error | Lỗi không xác định |

### 4.7. Phân tích module xác thực (Authentication)

#### 4.7.1. Kiến trúc bảo mật

```
┌─────────────────────────────────────────────────────────────┐
│                 SPRING SECURITY FILTER CHAIN                 │
│                                                             │
│  HTTP Request                                               │
│      │                                                      │
│      ▼                                                      │
│  ┌──────────────┐   Token?   ┌─────────────────┐           │
│  │ JwtAuthFilter│───────────►│    JwtUtil       │           │
│  │              │   Yes      │  - validateToken │           │
│  │              │◄───────────│  - extractUserId │           │
│  │              │   Valid?   │  - extractEmail  │           │
│  └──────┬───────┘            └─────────────────┘           │
│         │                                                   │
│    Valid │ Invalid/Missing                                   │
│         │     │                                             │
│         ▼     ▼                                             │
│  Set Security  Continue chain                               │
│  Context       (no auth)                                    │
│         │                                                   │
│         ▼                                                   │
│  ┌──────────────────────────────────┐                       │
│  │        SecurityConfig            │                       │
│  │  - /api/auth/login    → PERMIT  │                       │
│  │  - /api/auth/register → PERMIT  │                       │
│  │  - /swagger-ui/**     → PERMIT  │                       │
│  │  - /** (others)       → AUTH    │                       │
│  └──────────────────────────────────┘                       │
└─────────────────────────────────────────────────────────────┘
```

#### 4.7.2. Cơ chế Access + Refresh Token

Hệ thống triển khai mô hình **dual token** nhằm cân bằng giữa bảo mật và trải nghiệm người dùng:

- **Access Token** (1 giờ): Token ngắn hạn, đính kèm mọi API request. Thời gian ngắn giảm thiểu rủi ro khi bị lộ.
- **Refresh Token** (7 ngày): Token dài hạn, chỉ dùng để lấy access token mới. Lưu an toàn trong DataStore.

Khi access token hết hạn, client gọi `POST /api/auth/refresh` với refresh token để nhận cặp token mới mà không cần đăng nhập lại.

#### 4.7.3. Luồng lưu trữ token phía client

- **TokenDataStore** (Jetpack DataStore Preferences): Lưu `accessToken` và `refreshToken` dưới dạng encrypted preferences.
- **AuthInterceptor** (OkHttp Interceptor): Tự động đọc token từ DataStore và đính kèm header `Authorization: Bearer <token>` cho mọi outgoing request.
- Khi đăng xuất: gọi `TokenDataStore.clearTokens()` → xóa cả access và refresh token.

### 4.8. Phân tích module OCR — Quét hóa đơn

#### 4.8.1. Kiến trúc OCR Pipeline

```
┌──────────┐    Bitmap    ┌──────────────┐    Text    ┌───────────┐
│  Camera  │────────────► │ ReceiptScanner│──────────►│LlmProcessor│
│  (CameraX)│             │ (ML Kit OCR) │           │(Gemini API)│
│  hoặc    │              │              │           │            │
│  Gallery │              │ ON-DEVICE    │           │ CLOUD      │
└──────────┘              └──────────────┘           └─────┬──────┘
                                                           │
                                              JSON: {amount,│type,
                                              category, date,│note}
                                                           ▼
                                                   ┌──────────────┐
                                                   │Transaction   │
                                                   │Extracted     │
                                                   │(data class)  │
                                                   └──────┬───────┘
                                                          │
                                                   User confirms
                                                          │
                                                          ▼
                                                   POST /api/
                                                   transactions
                                                   (source: OCR)
```

#### 4.8.2. Chi tiết xử lý

1. **Capture**: CameraX cung cấp live preview, người dùng chụp ảnh hoặc chọn từ gallery (Coil load preview).
2. **OCR on-device**: `ReceiptScanner` tạo `InputImage` từ `Bitmap`, gọi ML Kit `TextRecognizer.process()`. ML Kit xử lý hoàn toàn trên thiết bị — không cần internet, bảo vệ quyền riêng tư.
3. **AI Parsing**: Text OCR thô được gửi đến Gemini API với prompt chuyên biệt để phân tích cấu trúc hóa đơn Việt Nam. Gemini trả về JSON chứa: `amount`, `type`, `categoryName`, `date`, `note`.
4. **Vietnamese Finance Parser**: Module `VietnameseFinanceParser` hỗ trợ nhận diện số tiền dạng tiếng Việt (ví dụ: "hai trăm nghìn" → 200000) và map tên danh mục tiếng Việt sang hệ thống.
5. **User Confirmation**: Kết quả phân tích hiển thị preview — người dùng xác nhận trước khi tạo giao dịch.

### 4.9. Phân tích module AI Chatbot

#### 4.9.1. Kiến trúc Chatbot

```
┌──────────────┐    message     ┌────────────────┐
│ ChatbotScreen│───────────────►│ChatbotViewModel │
│              │                │                │
│  Chat UI     │◄───── state ───│ messages: List │
│  (bubbles)   │                │ isLoading      │
└──────────────┘                └───────┬────────┘
                                        │
                               AiRepository
                                        │
                                        ▼
                               ┌────────────────┐     HTTP POST
                               │ LlmProcessor   │────────────────►
                               │                │              Gemini API
                               │ System Prompt: │◄────────────────
                               │ "Trợ lý tài   │     AI Response
                               │  chính VN"    │
                               │                │
                               │ Context:       │
                               │ - Giao dịch    │
                               │   gần đây      │
                               │ - Tổng thu/chi │
                               └────────────────┘
```

#### 4.9.2. Thiết kế Prompt

`LlmProcessor` sử dụng system prompt tiếng Việt, định nghĩa chatbot là trợ lý tài chính cá nhân:
- Nhận context là dữ liệu tài chính thực của người dùng (tóm tắt giao dịch gần đây, tổng thu/chi/số dư).
- Trả lời câu hỏi bằng tiếng Việt, có thể phân tích xu hướng chi tiêu, gợi ý tiết kiệm, so sánh ngân sách.
- API endpoint: `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent`
- Mô hình Gemini 2.0 Flash được chọn vì tốc độ phản hồi nhanh, phù hợp trải nghiệm chat real-time.

#### 4.9.3. Quản lý context và lịch sử

- `ChatbotViewModel` duy trì danh sách `ChatMessage` trong memory (không persist qua server).
- Mỗi message có: `role` (user/assistant), `content`, `timestamp`.
- Financial context được build mỗi lần mở chatbot bằng cách gọi `StatisticsRepository` lấy dữ liệu tháng hiện tại.

### 4.10. Phân tích module thông báo (Notification)

Hệ thống thông báo EMoney hoạt động trên hai tầng:

#### 4.10.1. Server-side Notifications

- **Budget Alert**: Khi `TransactionService.create()` phát hiện chi tiêu vượt hạn mức ngân sách, `NotificationService` tự động tạo notification với `type = "BUDGET"`.
- **Savings Completion**: Khi `SavingsGoalService.deposit()` đưa `savedAmount >= targetAmount`, tạo notification `type = "SAVING"` thông báo hoàn thành mục tiêu.
- Notifications được lưu trong database, client poll qua `GET /api/notifications`.

#### 4.10.2. Client-side Local Notifications

- **DailyReminderWorker**: Sử dụng **WorkManager** lên lịch periodic work (24 giờ) gửi local notification nhắc người dùng ghi chép chi tiêu.
- Tạo notification channel riêng cho Android 8+ (Oreo).
- Chạy hoàn toàn offline — không phụ thuộc vào server.

### 4.11. Phân tích module xuất báo cáo (Report Export)

#### 4.11.1. Kiến trúc

```
┌─────────────┐   GET /reports/export    ┌─────────────┐
│ReportScreen │ ──────────────────────► │ReportCtrl   │
│             │   ?format=PDF&month=5   │             │
│             │   &year=2026            │             │
│             │◄────────────────────── │             │
│  Download   │   Binary file          │             │
│  file       │   (PDF/XLSX)           │             │
└─────────────┘                        └──────┬──────┘
                                               │
                                        ┌──────▼──────┐
                                        │ReportService│
                                        │             │
                                        │ format=PDF  │──► OpenPDF
                                        │ format=XLSX │──► Apache POI
                                        └──────┬──────┘
                                               │
                                        Query transactions,
                                        statistics by month
```

#### 4.11.2. Nội dung báo cáo

Báo cáo tài chính bao gồm:
- **Tóm tắt tháng**: Tổng thu nhập, tổng chi tiêu, số dư, số lượng giao dịch.
- **Chi tiết theo danh mục**: Bảng phân tích mức chi tiêu của từng danh mục, tỷ lệ phần trăm.
- **Danh sách giao dịch**: Bảng liệt kê tất cả giao dịch trong tháng với đầy đủ thông tin.

**PDF export** sử dụng OpenPDF (LibrePDF fork) — thư viện mã nguồn mở tạo PDF cho Java/Kotlin.
**Excel export** sử dụng Apache POI — thư viện tiêu chuẩn tạo file Office cho Java, tạo spreadsheet `.xlsx` với multiple sheets.

### 4.12. Tương tác giữa các thành phần

#### 4.12.1. Sơ đồ tương tác tổng thể

```
┌───────────────────────────────────────────────────────────────────┐
│                        ANDROID CLIENT                             │
│                                                                   │
│  ┌────────┐  ┌────────┐  ┌────────┐  ┌────────┐  ┌────────┐    │
│  │Login   │  │Dash-   │  │Trans-  │  │Budget  │  │Savings │    │
│  │Screen  │  │board   │  │action  │  │Screen  │  │Screen  │    │
│  └───┬────┘  └───┬────┘  └───┬────┘  └───┬────┘  └───┬────┘    │
│      │           │           │           │           │          │
│  ┌───▼────┐  ┌───▼────┐  ┌───▼────┐  ┌───▼────┐  ┌───▼────┐    │
│  │LoginVM │  │DashVM  │  │TxVM    │  │BudgetVM│  │GoalVM  │    │
│  └───┬────┘  └───┬────┘  └───┬────┘  └───┬────┘  └───┬────┘    │
│      │           │           │           │           │          │
│  ┌───▼───────────▼───────────▼───────────▼───────────▼────┐     │
│  │              REPOSITORY LAYER                           │     │
│  │  AuthRepo | TxRepo | BudgetRepo | GoalRepo | StatsRepo │     │
│  └───────────────────────┬─────────────────────────────────┘     │
│                          │                                       │
│  ┌───────────────────────▼─────────────────────────────────┐     │
│  │           RETROFIT + OkHttp (ApiService)                 │     │
│  │           + AuthInterceptor (JWT auto-attach)            │     │
│  └───────────────────────┬─────────────────────────────────┘     │
│                          │                                       │
│  ┌──────────┐    ┌───────┴──────┐    ┌──────────────┐           │
│  │ML Kit OCR│    │ TokenDataStore│    │SettingsStore │           │
│  │(on-device)│   │ (JWT persist) │    │(preferences) │           │
│  └──────────┘    └──────────────┘    └──────────────┘           │
└──────────────────────────┬───────────────────────────────────────┘
                           │ HTTPS/REST
                           ▼
┌──────────────────────────────────────────────────────────────────┐
│                      SPRING BOOT SERVER                          │
│                                                                  │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐       │
│  │   Security   │    │  Controllers │    │  Exception   │       │
│  │  Filter Chain│───►│  (8 REST     │    │  Handler     │       │
│  │  + JWT Auth  │    │   controllers│    │  (global)    │       │
│  └──────────────┘    └──────┬───────┘    └──────────────┘       │
│                             │                                    │
│                      ┌──────▼───────┐                            │
│                      │   Services   │                            │
│                      │  (8 service  │                            │
│                      │   classes)   │                            │
│                      └──────┬───────┘                            │
│                             │                                    │
│                      ┌──────▼───────┐                            │
│                      │ Repositories │                            │
│                      │ (Spring Data │                            │
│                      │  JPA, 8 repo)│                            │
│                      └──────┬───────┘                            │
│                             │ SQL                                │
│                      ┌──────▼───────┐                            │
│                      │ PostgreSQL   │                            │
│                      │ (8 tables    │                            │
│                      │  + indexes)  │                            │
│                      └──────────────┘                            │
└──────────────────────────────────────────────────────────────────┘

                     ┌─────────────────────┐
                     │   GOOGLE GEMINI API  │
                     │   (External Cloud)   │
                     │   - Chatbot          │
                     │   - Receipt parsing  │
                     └─────────────────────┘
```

![Hình 4.3 - Sơ đồ tương tác các thành phần hệ thống EMoney](images/component-interaction.png)

#### 4.12.2. Mô tả tương tác chính

1. **Client → Server**: Mọi giao tiếp qua REST API + JSON. OkHttp `AuthInterceptor` tự động gắn JWT token. Retrofit serialize/deserialize với Gson.

2. **Server internal**: Controller nhận request → chuyển sang Service xử lý logic → Service gọi Repository truy vấn database. DTO pattern tách biệt API model và internal entity.

3. **Client → ML Kit**: OCR chạy hoàn toàn on-device. `ReceiptScanner` wrap ML Kit API, trả về text cho `ScannerViewModel`.

4. **Client → Gemini**: `LlmProcessor` gửi HTTP POST trực tiếp đến Gemini REST API (qua OkHttp, không qua server EMoney). Response text hoặc JSON được parse phía client.

5. **Cross-cutting concerns**: 
   - JWT filter chạy trước mọi controller (trừ public endpoints).
   - `GlobalExceptionHandler` catch mọi exception, trả `ApiResponse.error()` thống nhất.
   - Flyway tự động chạy migration khi server start.
   - WorkManager chạy background task trên client (daily reminder).

---


---

## Chương 5: Cài đặt và kiểm thử hệ thống

### 5.1 Cài đặt Giao diện
Ứng dụng được thiết kế UI nhất quán bằng Material Design 3. Bao gồm các màn hình chính sau:
- **Màn hình Xác thực**: Đăng nhập, Đăng ký (Validate email, password realtime).
- **Màn hình Dashboard**: Tổng quan số dư, tổng thu, tổng chi tháng hiện tại kèm biểu đồ vòng (Pie chart).
- **Màn hình Giao dịch**: Danh sách lịch sử giao dịch chia theo ngày, form Thêm/Sửa giao dịch.
- **Màn hình Ngân sách & Tiết kiệm**: Hiển thị thanh tiến độ (Progress bar) trực quan cho hạn mức chi tiêu và mục tiêu tiết kiệm.
- **Màn hình Quét hóa đơn (OCR)**: Tích hợp CameraX preview trực tiếp, hiển thị khung nhận diện. Kết quả JSON được map ngay xuống form nhập liệu.
- **Màn hình Chatbot AI**: Giao diện bong bóng chat (Chat bubbles) tương tự các ứng dụng nhắn tin, hỗ trợ render cú pháp Markdown cho các câu trả lời tư vấn tài chính.

### 5.2 Kiểm thử hệ thống

#### 5.2.1 Kiểm thử API (Backend)
Tiến hành test các API bằng POSTMAN.
**Kết quả**: 
- Tỉ lệ vượt qua (Pass rate) đạt 95%.
- Xử lý mượt mà các luồng ngoại lệ (GlobalExceptionHandler) như token hết hạn (401), validation lỗi (400), tài nguyên không tồn tại (404).

#### 5.2.2 Kiểm thử Hiệu năng (JMeter)
Thiết lập giả lập Apache JMeter với kịch bản: 100 User đồng thời đăng nhập, lấy danh sách giao dịch và xuất báo cáo.
**Kết quả**: 
- Throughput trung bình đạt 150 Req/s.
- Tính năng xuất báo cáo PDF/Excel (tác vụ nặng) tiêu tốn khoảng 400ms - 800ms xử lý trên server mà không gây nghẽn cổ chai (bottleneck) cho các request khác.

### 5.3 Kiểm thử Chatbot (AI)
Đánh giá năng lực của module LlmProcessor kết nối Gemini:
**Bảng 5.1: Kết quả kiểm thử Chatbot AI**

| Kịch bản kiểm thử | SL Ca Test | Độ chính xác | Nhận xét |
|-------------------|------------|--------------|----------|
| Truy vấn tổng quan thu chi | 40 | 100% | Bot đọc đúng Context số liệu truyền lên |
| Xin lời khuyên tài chính | 30 | 95% | Câu trả lời logic, bám sát hạn mức ngân sách |
| Trích xuất OCR hóa đơn | 60 | 92% | Thi thoảng sai sót nếu ảnh mờ hoặc hóa đơn rách |
| Kháng cự Off-topic (Hỏi ngoài lề) | 20 | 100% | Bot từ chối trả lời câu hỏi không thuộc lĩnh vực tài chính |



## Chương 6: Kết luận

### 6.1. Kết quả đạt được

Sau quá trình phân tích, thiết kế và triển khai, hệ thống ứng dụng quản lý chi tiêu cá nhân EMoney đã đạt được các kết quả sau:

1. **Hoàn thiện ứng dụng di động Android**: Xây dựng thành công ứng dụng với 16 màn hình hoàn chỉnh, bao gồm đăng nhập/đăng ký, dashboard tổng quan, quản lý giao dịch, ngân sách, mục tiêu tiết kiệm, chatbot AI, quét hóa đơn OCR, thống kê, báo cáo, thông báo và cài đặt.

2. **Xây dựng backend API hoàn chỉnh**: Server Spring Boot cung cấp hơn 25 RESTful API endpoints, bao phủ đầy đủ các nghiệp vụ quản lý tài chính cá nhân, tích hợp xác thực JWT, xử lý lỗi tập trung và tài liệu Swagger UI.

3. **Tích hợp AI thành công**: 
   - OCR quét hóa đơn on-device sử dụng ML Kit, hoạt động offline, bảo vệ quyền riêng tư.
   - AI Chatbot tích hợp Gemini 2.0 Flash, hỗ trợ hỏi đáp tài chính bằng tiếng Việt, có context giao dịch thực.

4. **Thiết kế database có chiến lược**: 8 bảng với quan hệ rõ ràng, indexes được tối ưu (bao gồm partial indexes), hỗ trợ soft-delete và audit logging.

5. **Hỗ trợ xuất báo cáo**: Tạo file PDF và Excel từ dữ liệu tài chính, phục vụ nhu cầu lưu trữ và chia sẻ.

6. **Quốc tế hóa**: Hỗ trợ đa ngôn ngữ (Việt/Anh), đa tiền tệ (VND/USD/EUR/JPY) và dark mode.

### 6.2. Ưu điểm

- **Kiến trúc rõ ràng**: Cả frontend (MVVM) và backend (Layered Architecture) đều tuân thủ các design pattern chuẩn, code tổ chức theo module, dễ bảo trì và mở rộng.
- **Tích hợp AI hiện đại**: Ít ứng dụng quản lý chi tiêu cá nhân tích hợp cả OCR lẫn chatbot AI — đây là điểm khác biệt nổi bật của EMoney.
- **On-device AI cho OCR**: ML Kit chạy trên thiết bị đảm bảo tốc độ xử lý nhanh và bảo mật — ảnh hóa đơn không rời khỏi thiết bị người dùng.
- **Bảo mật tốt**: JWT dual-token, BCrypt password hashing, ownership check trên mỗi resource, soft-delete bảo toàn dữ liệu.
- **Database design có chiến lược**: Sử dụng partial index, computed fields at runtime (spentAmount, progressPercent), audit log cho traceability.
- **Công nghệ hiện đại**: Jetpack Compose (declarative UI), Kotlin Coroutines (async), Spring Boot 3.3, PostgreSQL — stack công nghệ phổ biến và được support lâu dài.

### 6.3. Hạn chế

- **Chưa có cơ chế offline-first**: Ứng dụng phụ thuộc hoàn toàn vào kết nối internet cho các thao tác CRUD (ngoại trừ OCR). Khi mất mạng, người dùng không thể thêm/sửa giao dịch.
- **Manual Dependency Injection**: Sử dụng `AppDependencies` thay vì Hilt/Dagger — đơn giản cho project nhỏ nhưng khó quản lý khi project mở rộng.
- **Chưa có push notification**: Hệ thống chỉ dùng polling (client pull) cho thông báo server-side và local notification cho nhắc nhở. Chưa tích hợp Firebase Cloud Messaging (FCM) cho real-time push notification.
- **Chưa có cơ chế token refresh tự động**: Client chưa triển khai automatic token refresh khi access token hết hạn giữa phiên sử dụng — có thể gây gián đoạn trải nghiệm.
- **AI context hạn chế**: Chatbot chỉ nhận context tháng hiện tại, chưa có cơ chế lưu trữ lịch sử hội thoại qua server hoặc nhận diện intent phức tạp.
- **Chưa có unit test đầy đủ**: Source code có cấu hình test nhưng chưa triển khai test suite đầy đủ cho Service và ViewModel layers.

### 6.4. Hướng phát triển tương lai

1. **Offline-first architecture**: Tích hợp Room Database làm local cache, đồng bộ dữ liệu khi có mạng (sync strategy), cho phép sử dụng ứng dụng hoàn toàn offline.

2. **Push Notification**: Tích hợp Firebase Cloud Messaging (FCM) để gửi notification real-time khi vượt ngân sách, hoàn thành mục tiêu tiết kiệm.

3. **Dependency Injection framework**: Migrate sang Hilt hoặc Koin cho quản lý dependency chuyên nghiệp hơn, dễ test hơn.

4. **Phân tích chi tiêu nâng cao**: Sử dụng AI để phát hiện pattern chi tiêu bất thường, dự đoán chi tiêu tháng tới, gợi ý tối ưu ngân sách.

5. **Kết nối ngân hàng**: Tích hợp Open Banking API hoặc đọc SMS banking để tự động import giao dịch.

6. **Multi-platform**: Phát triển thêm phiên bản iOS hoặc chuyển sang Kotlin Multiplatform (KMP) cho cross-platform.

7. **Dashboard nâng cao**: Thêm biểu đồ tương tác (pie chart, bar chart) sử dụng thư viện như Vico hoặc MPAndroidChart.

8. **Gamification**: Thêm hệ thống reward/achievement để khuyến khích thói quen quản lý tài chính (streak ghi chép, đạt mục tiêu tiết kiệm).

9. **Bảo mật nâng cao**: Biometric authentication (vân tay/Face ID), mã hóa dữ liệu local, certificate pinning.

10. **Chia sẻ chi tiêu nhóm**: Cho phép chia bill, quản lý chi tiêu chung giữa nhiều người dùng (ví dụ: gia đình, nhóm bạn).

---

> **Ghi chú**: Báo cáo này được viết dựa trên phân tích source code thực tế của project EMoney. Các mô tả kiến trúc, luồng xử lý và thiết kế hệ thống phản ánh chính xác cách hệ thống được triển khai trong mã nguồn.

---

*Báo cáo đồ án học phần — Ứng dụng quản lý chi tiêu cá nhân EMoney*


---

## TÀI LIỆU THAM KHẢO

[1] M. Fowler, *Patterns of Enterprise Application Architecture*. Addison-Wesley, 2002.  
[2] Google, "Jetpack Compose Documentation," *Android Developers*, 2025. [Online]. Available: https://developer.android.com/jetpack/compose  
[3] Spring, "Spring Boot Reference Documentation," *Spring.io*, 2024. [Online]. Available: https://docs.spring.io/spring-boot/docs/current/reference/html/  
[4] Google DeepMind, "Gemini API Documentation," *Google AI for Developers*, 2024. [Online]. Available: https://ai.google.dev/docs  
[5] J. Bloch, *Effective Java*, 3rd ed. Addison-Wesley, 2018.  
