# CẨM NANG MASTER DESIGN TOKENS & QUY TRẮC REFACTOR UI
## Dự án: Ứng dụng Tài chính EMoney (Kotlin / Jetpack Compose / Material 3)


---

## PHẦN 1: HỆ THỐNG GLOBAL DESIGN TOKENS (DÙNG CHUNG)

### 1. Bảng Màu Hệ Thống (`ui/theme/Color.kt`)
Định nghĩa chuẩn mã màu Hex dưới dạng `Color(0xFF......)` để gán vào `ColorScheme` của Material 3. Không sử dụng mã màu cứng tại các file giao diện.

| Token Name | Giá trị Hex | Khu vực áp dụng thực tế |
| :--- | :--- | :--- |
| `Primary` | `#8B7FE8` | Màu tím chủ đạo: Nút bấm chính, viền ô nhập khi Focus, Vòng tròn bước hiện tại. |
| `Secondary / Success` | `#4ECDC4` | Màu xanh ngọc: Icon Check bảo mật, dải màu Gradient, Vòng tròn bước hoàn thành. |
| `Surface Card` | `#F9F8FF` | Màu tím siêu nhạt làm nền cho khung Checklist mật khẩu (Step 3). |
| `Card Border` | `#EDE9FD` | Màu đường viền mỏng bao quanh khung Checklist mật khẩu. |
| `Text Primary` | `#111827` | Màu chữ chính: Tiêu đề lớn, nội dung người dùng nhập, tên mục cài đặt. |
| `Text Secondary` | `#6B7280` | Màu chữ phụ: Mô tả phụ (Subtitle), nhãn hướng dẫn dưới các bước. |
| `Placeholder` | `#9CA3AF` / `#D1D5DB` | Chữ gợi ý mờ nằm trong các ô nhập liệu khi chưa có dữ liệu. |
| `Border Default` | `#E5E7EB` | Màu đường viền xám mặc định của tất cả ô nhập liệu và nút bấm phụ. |
| `Divider` | `#E5E7EB` hoặc vạch mờ | Đường kẻ phân cách mảnh giữa các hàng danh sách trong màn hình Cài đặt. |

> **Hiệu ứng Gradient thương hiệu:** Phối hợp chuyển màu tuyến tính (Linear Gradient) từ `#8B7FE8` sang `#4ECDC4` theo góc nghiêng 135 độ (Áp dụng cho Logo Login và nền Avatar/Header của Settings).
> **Đổ bóng Nút bấm (Elevation Shadow):** Đổ bóng mờ màu `rgba(139, 127, 232, 0.35)` với bán kính `16px` và độ lệch trục dọc (Y-offset) là `4px`.

### 2. Thang Đo Typography (`ui/theme/Type.kt`)
Áp dụng cấu hình font chữ hệ thống không răng cưa, quy đổi đồng bộ sang đơn vị `.sp`:
* **Tiêu đề cực đại (Login Welcome Text):** Size `32.sp`, Line Height: `1.2`, `FontWeight.Bold`, LetterSpacing: `-0.5.sp`.
* **Tiêu đề lớn (Register & Settings Headers):** Size `25.sp`, `FontWeight.Bold`, LetterSpacing: `-0.4.sp`.
* **Tiêu đề phụ / Tên thương hiệu (Logo Text):** Size `20.sp`, `FontWeight.Bold`, LetterSpacing: `-0.3.sp`.
* **Nhãn ô nhập liệu (Field Labels / Menu Title):** Size `14.sp`, `FontWeight.SemiBold`.
* **Nội dung nhập / Text phụ:** Size `14.sp`, `FontWeight.Normal` (Chữ phụ dùng màu `Text Secondary`).

### 3. Quy Chuẩn Kích Thước Thành Phần (Dimensions)
* **Chiều cao tiêu chuẩn (Component Height):** Cố định `52.dp` cho toàn bộ các ô nhập liệu (`OutlinedTextField`) và nút bấm chính (`Button`).
* **Diện tích tương tác tối thiểu (Touch Targets):** Mọi icon button, nút chuyển đổi phải đảm bảo vùng bấm tối thiểu `48.dp x 48.dp`.
* **Độ bo góc đồng bộ (Corner Radius):** Cố định `12.dp` (`RoundedCornerShape(12.dp)`) cho ô nhập, nút bấm, khung thông báo và nút Back.
* **Độ dày đường viền (Border Stroke Width):** Cố định `1.5.dp`.
* **Khoảng cách lề biên an toàn (Screen Margins):** Toàn bộ các màn hình phải ép lề trái/phải cố định là `24.dp` (`padding(horizontal = 24.dp)`).

---

## PHẦN 2: THÀNH PHẦN GIAO DIỆN CHI TIẾT TỪNG MÀN HÌNH

### MÀN HÌNH 1: ĐĂNG NHẬP (LOGIN)
* **Bố cục:** `Column` tổng thể có `Modifier.fillMaxSize().padding(horizontal = 24.dp).verticalScroll(rememberScrollState())` để chống lỗi vỡ giao diện khi mở bàn phím ảo.
* **Cụm Header thương hiệu:**
  * Hộp Logo kích thước `44.dp x 44.dp` bo góc `12.dp`, tô màu nền Gradient Tím - Xanh ngọc. Chứa một biểu tượng ví điện tử SVG màu trắng kích thước `22.dp x 22.dp` đặt ở trung tâm.
  * Chữ `"EMoney"` nằm ngang hàng (`Row`) với Logo, cách Logo một khoảng `12.dp`.
  * Khoảng cách từ lề trên màn hình đến cụm Logo là `64.dp`. Khoảng cách từ cụm Logo xuống tiêu đề chào mừng phía dưới là `40.dp`.
* **Các ô nhập liệu (Form Fields):** Xếp dọc cách nhau một khoảng `20.dp`.
  * *Ô Email:* Nhãn chữ `14.sp` nằm ngay phía trên ô nhập. Icon đầu ô (`Leading Icon`): `Mail` (Màu xám mặc định).
  * *Ô Mật khẩu:* Nhãn chữ nằm phía trên. Icon đầu ô: `Lock`. Icon cuối ô (`Trailing Icon`): Nút tương tác `IconButton` chứa icon `Eye` / `EyeOff` để ẩn hoặc hiện chuỗi ký tự mật khẩu.
* **Xử lý trạng thái Focus:** Khi người dùng click chọn ô nhập, đường viền `1.5.dp` phải đổi mượt mà từ màu xám `#E5E7EB` sang màu tím `#8B7FE8`.

---

### MÀN HÌNH 2: ĐĂNG KÝ ĐA BƯỚC (REGISTER STEPPER)
Màn hình được quản lý tập trung bằng một máy trạng thái `currentStep` chạy từ bước 1 đến bước 3.

#### 1. Thanh Tiến Trình Đỉnh Màn Hình (Step Indicator Bar)
* Nằm ngang trên cùng gồm một Nút Back hình vuông kích thước `40.dp x 40.dp`, bo góc `12.dp`, viền xám mỏng `1.5.dp`, chứa icon `ArrowLeft`.
* Bên cạnh nút Back là cụm 3 vòng tròn tiến trình kết nối bằng các đường gạch ngang dày `2.dp`. Quy tắc đổi màu theo trạng thái thực tế:
  * *Bước đã xong:* Vòng tròn nền Xanh ngọc (`#4ECDC4`), chứa icon `Check` trắng. Thanh gạch nối kế tiếp đổi sang màu Xanh ngọc.
  * *Bước hiện tại:* Vòng tròn nền Tím (`#8B7FE8`), chứa số trắng đậm (`1`, `2`, `3`).
  * *Bước chưa đến:* Vòng tròn nền xám nhạt `#F3F4F6`, viền `#E5E7EB`, chữ số bên trong màu xám nhạt `#9CA3AF`. Thanh gạch nối giữ nguyên màu xám mặc định.

#### 2. Chi tiết cấu trúc dữ liệu các bước con (Sub-Steps)
* **Bước 1: Thông tin cá nhân**
  * *Họ và Tên:* Tách thành 2 ô nhập liệu nằm song song trên một hàng ngang (`Row`). Sử dụng `Modifier.weight(1f)` cho mỗi ô để chia đều tỉ lệ 50-50, khoảng cách giữa 2 ô là `12.dp`. Cả hai dùng chung icon đầu ô là `User`.
  * *Ngày sinh:* Dùng icon đầu ô là `Calendar`. Khóa tính năng nhập văn bản tự do, chuyển sang kiểu nhập số (`KeyboardType.Number`) giới hạn `10 ký tự`. Viết hàm logic tự động chèn ký tự `/` theo định dạng ngày tháng `dd/mm/yyyy` khi người dùng gõ số liên tục.
  * *Nghề nghiệp:* Dùng icon đầu ô là `Briefcase`, chuỗi gợi ý placeholder: `"Sinh viên, nhân viên văn phòng…"`.
* **Bước 2: Thông tin liên hệ**
  * *Email:* Icon đầu ô là `Mail`, cấu hình bàn phím: `KeyboardType.Email`. Gợi ý: `"example@gmail.com"`.
  * *Số điện thoại:* Icon đầu ô là `Phone`, cấu hình bàn phím: `KeyboardType.Phone`. Gợi ý: `"0912 345 678"`.
* **Bước 3: Bảo mật tài khoản**
  * Gồm 2 ô độc lập: Mật khẩu và Xác nhận mật khẩu. Đều dùng icon `Lock` và nút ẩn/hiện mật khẩu ở cuối ô.
  * Khung Checklist bảo mật đặt ở phía dưới, bo góc `12.dp`, nền tím nhạt `#F9F8FF`, viền `#EDE9FD`. Chứa 4 dòng điều kiện kiểm tra thời gian thực (Real-time Validation):
    1. Ít nhất 8 ký tự (`password.length >= 8`)
    2. Có ít nhất 1 chữ hoa (`Regex: /[A-Z]/`)
    3. Có ít nhất 1 ký tự đặc biệt (`Regex: /[^a-zA-Z0-9]/`)
    4. Có ít nhất 1 chữ số (`Regex: /[0-9]/`)
  * *Quy tắc UI Checklist:* Mỗi dòng có một vòng tròn check nhỏ `20.dp x 20.dp`. Điều kiện nào thỏa mãn, vòng tròn lập tức đổi sang nền Xanh ngọc `#4ECDC4` và hiển thị dấu `Check` trắng. Điều kiện nào sai, vòng tròn hiển thị viền xám rỗng `#D1D5DB`.

---



---

## PHẦN 3: KIẾN TRÚC MÃ NGUỒN SẠCH & CHECKLIST THỰC THI

- [ ] **2. Khai báo Design Tokens tập trung:** Định nghĩa đầy đủ bảng màu Hex bên trên vào file `Color.kt` và cấu hình Typography độ lớn chữ vào `Type.kt`. Tuyệt đối không hardcode kích thước dạng số lẻ hoặc chuỗi màu trực tiếp tại màn hình view.

- [ ] **4. Tối ưu hóa layout đa cột hàng ngang:** Tại màn hình Đăng ký bước 1, gom hai ô nhập Họ và Tên vào bên trong cấu trúc một `Row`. Sử dụng thuộc tính trọng số `Modifier.weight(1f)` cho mỗi ô nhập để chúng xếp song song cân đối tỷ lệ 50-50 thay vì hiển thị dạng danh sách dọc xếp chồng đè lên nhau.
- [ ] **5. Nhúng hàm định dạng chuỗi Ngày sinh tự động:** Viết hàm lắng nghe sự kiện thay đổi dữ liệu của ô nhập Ngày sinh, tự động kiểm tra chiều dài chuỗi số và tự động chèn các ký tự dấu gạch chéo `/` ngăn cách đúng định dạng ngày tháng năm `dd/mm/yyyy`. Ép kiểu hiển thị bàn phím số bằng lệnh `keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)`.

- [ ] **7. Chuẩn hóa kiến trúc điều khiển danh sách Cài đặt (Settings List Layout):** Sử dụng cấu trúc cuộn `LazyColumn` để dựng danh sách các mục cài đặt nhằm tối ưu hiệu năng render của hệ điều hành Android. Viết một hàm `@Composable` dùng chung đại diện cho một hàng danh sách (`SettingRow`) nhận các tham số đầu vào linh hoạt bao gồm: Icon hiển thị phía bên trái, tiêu đề chính ở giữa, và khối thành phần tùy biến phía bên phải (Text hiển thị giá trị, biểu tượng mũi tên dẫn trang, hoặc nút gạt Switch hệ thống).
