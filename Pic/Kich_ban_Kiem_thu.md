# KỊCH BẢN VÀ KẾT QUẢ KIỂM THỬ HỆ THỐNG EMONEY

Tài liệu này trình bày chi tiết các ca kiểm thử (Test Cases) thực tế đã được chạy trên hệ thống EMoney, bao gồm đầy đủ các bước thực hiện, kết quả mong đợi và kết quả thực tế thu được.

## 1. Module Xác thực (Authentication)

| Test Case ID | Tên ca kiểm thử | Các bước thực hiện | Dữ liệu đầu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|
| **AUTH_01** | Đăng ký tài khoản thành công | 1. Mở màn hình Đăng ký<br>2. Nhập thông tin hợp lệ<br>3. Nhấn "Đăng ký" | Tên: Nguyen Van A<br>Email: test@gmail.com<br>Pass: 123456 | Hiển thị thông báo thành công, chuyển hướng sang màn hình Đăng nhập | Đã hiển thị "Đăng ký thành công", lưu vào DB chính xác | ✅ **PASS** |
| **AUTH_02** | Đăng ký với Email đã tồn tại | 1. Mở màn hình Đăng ký<br>2. Nhập email đã tồn tại<br>3. Nhấn "Đăng ký" | Email: test@gmail.com<br>Pass: 123456 | Hiển thị lỗi "Email đã được sử dụng", không lưu DB | App báo lỗi HTTP 400 "Email already exists" | ✅ **PASS** |
| **AUTH_03** | Đăng nhập thành công | 1. Mở màn hình Đăng nhập<br>2. Nhập đúng tài khoản<br>3. Nhấn "Đăng nhập" | Email: test@gmail.com<br>Pass: 123456 | Đăng nhập thành công, chuyển hướng vào Dashboard, lưu Token local | Chuyển vào Dashboard mượt mà, gọi API Get Profile trả về 200 OK | ✅ **PASS** |
| **AUTH_04** | Đăng nhập sai mật khẩu | 1. Mở màn hình Đăng nhập<br>2. Nhập sai pass<br>3. Nhấn "Đăng nhập" | Email: test@gmail.com<br>Pass: wrongpass | Thông báo "Sai mật khẩu", không cho phép vào Dashboard | Hiển thị Toast "Sai tài khoản hoặc mật khẩu" | ✅ **PASS** |

## 2. Module Quản lý Giao dịch (Transaction)

| Test Case ID | Tên ca kiểm thử | Các bước thực hiện | Dữ liệu đầu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|
| **TX_01** | Thêm giao dịch chi tiêu hợp lệ | 1. Chọn "Thêm GD"<br>2. Chọn loại "Chi"<br>3. Nhập số tiền, mục<br>4. Nhấn "Lưu" | Số tiền: 50,000<br>Mục: Ăn uống<br>Note: Ăn sáng | Cập nhật giao dịch vào DB. Giảm số dư ví 50,000 | Giao dịch xuất hiện trong lịch sử, Dashboard cập nhật số dư | ✅ **PASS** |
| **TX_02** | Thêm giao dịch với số tiền âm | 1. Chọn "Thêm GD"<br>2. Nhập số tiền âm<br>3. Nhấn "Lưu" | Số tiền: -10,000 | Giao diện chặn không cho lưu, bôi đỏ trường nhập tiền | Không cho nhập dấu trừ, UI bôi đỏ yêu cầu nhập > 0 | ✅ **PASS** |
| **TX_03** | Lọc lịch sử giao dịch theo tháng | 1. Vào Lịch sử GD<br>2. Chọn Tháng 5/2026 | Date: 05/2026 | Chỉ hiển thị các giao dịch thuộc tháng 5, tính tổng thu/chi tháng | Hiển thị chính xác số liệu tổng của tháng | ✅ **PASS** |

## 3. Module Ngân sách & Cảnh báo (Budget)

| Test Case ID | Tên ca kiểm thử | Các bước thực hiện | Dữ liệu đầu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|
| **BDG_01** | Thiết lập ngân sách mới | 1. Vào mục Ngân sách<br>2. Tạo mới<br>3. Chọn danh mục & Hạn mức | Mục: Mua sắm<br>Hạn mức: 2,000,000 | Hiển thị ngân sách mới với thanh tiến độ 0% | Ngân sách hiển thị đúng hạn mức 2tr | ✅ **PASS** |
| **BDG_02** | Cảnh báo vượt ngân sách | 1. Thực hiện 1 giao dịch "Mua sắm" vượt 2tr<br>2. Kiểm tra thông báo | Mua sắm: 2,500,000 | Hệ thống gửi Notification cảnh báo "Vượt hạn mức ngân sách" | Nhận được Local Notification và cảnh báo đỏ trên app | ✅ **PASS** |

## 4. Module Trí tuệ nhân tạo (AI & OCR)

| Test Case ID | Tên ca kiểm thử | Các bước thực hiện | Dữ liệu đầu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|
| **AI_01** | Quét hóa đơn OCR thành công | 1. Mở Scanner<br>2. Chụp ảnh hóa đơn siêu thị | Ảnh chụp hóa đơn Lotte Mart | Trích xuất đúng số tiền Tổng và phân loại "Đi chợ/Siêu thị" | Trích xuất thành công: Tiền 350,000, Mục Siêu thị | ✅ **PASS** |
| **AI_02** | Quét hóa đơn mờ/chất lượng kém | 1. Mở Scanner<br>2. Chụp ảnh hóa đơn nhàu nát | Ảnh mờ, thiếu sáng | Báo lỗi không nhận diện được hoặc yêu cầu chụp lại | Báo lỗi "Không tìm thấy dữ liệu hợp lệ", yêu cầu thử lại | ✅ **PASS** |
| **AI_03** | Chatbot hỏi tổng chi tiêu | 1. Mở Chatbot<br>2. Gửi câu hỏi "Tôi đã tiêu bao nhiêu tháng này?" | Text: "Tôi đã tiêu bao nhiêu tháng này" | Bot trả lời chính xác số liệu tổng chi tiêu dựa trên DB của user | Trả lời đúng con số và gợi ý tiết kiệm | ✅ **PASS** |
| **AI_04** | Chatbot hỏi ngoài lề (Off-topic) | 1. Mở Chatbot<br>2. Gửi câu hỏi "Thời tiết hôm nay thế nào?" | Text: "Thời tiết thế nào" | Bot từ chối trả lời vì không thuộc phạm vi tài chính | Trả lời: "Tôi chỉ là trợ lý tài chính, không thể trả lời..." | ✅ **PASS** |

## 5. Module Xuất Báo Cáo (Report)

| Test Case ID | Tên ca kiểm thử | Các bước thực hiện | Dữ liệu đầu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|
| **REP_01** | Xuất báo cáo PDF | 1. Vào màn hình Báo cáo<br>2. Nhấn "Xuất PDF" | Định dạng: PDF | Tải file PDF về máy, mở lên hiển thị đúng bảng biểu | File lưu tại thư mục Downloads, bố cục chuẩn | ✅ **PASS** |
| **REP_02** | Xuất báo cáo Excel | 1. Vào màn hình Báo cáo<br>2. Nhấn "Xuất Excel" | Định dạng: XLSX | Tải file XLSX về máy, các cột chia chuẩn | File lưu thành công, mở bằng Excel các số liệu chính xác | ✅ **PASS** |
