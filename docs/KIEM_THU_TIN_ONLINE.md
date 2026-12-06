# Kiểm thử luồng tin online

Bản giản lược dùng Volley để lấy JSON từ RSS2JSON, đọc danh sách bằng `NewsParser` và dùng Picasso để tải ảnh từ `thumbnail` hoặc `enclosure.link`. Tin không có URL ảnh dùng ảnh mặc định. Mô tả HTML vẫn được chuyển sang chữ để đọc được trong danh sách.

## Kiểm tra với nguồn tin thật

| Thao tác | Kết quả mong đợi |
| --- | --- |
| Đăng nhập bằng tài khoản mẫu rồi lần lượt chọn Tin mới nhất, Công nghệ, Kinh doanh, Thể thao và Giáo dục | Danh sách đổi theo chuyên mục đang chọn |
| Đổi nhanh vài chuyên mục trong lúc đang tải | Phản hồi cũ không ghi đè danh sách hoặc trạng thái của lựa chọn cuối |
| Xem tin có ảnh và tin không có ảnh | Dòng tin hiện đúng ảnh từ JSON hoặc ảnh mặc định |
| Ngắt mạng, bấm Làm mới, bật mạng rồi bấm Thử lại | Có thông báo khi tải lỗi và có thể tải lại |
| Rời ứng dụng trong lúc tải rồi quay lại | Tab tin online tiếp tục tải khi yêu cầu cũ đã bị hủy |
| Chọn chuyên mục hoặc tab khác rồi xoay màn hình | Giữ chuyên mục, trang và mục đang chọn trên thanh điều hướng |
| Chạm vào một bài và quay lại | WebView mở URL của tin đã chọn. Nếu xoay trong màn hình chi tiết, WebView tải lại bài gốc |

RSS2JSON có thể giới hạn lượt truy cập. Kiểm tra cùng nguồn tin thật trước khi trình bày. Chia sẻ, lưu bài và kiểm tra bookmark sau khi lưu thuộc luồng tích hợp của nhóm.

## Chạy các test còn trong project

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

Lệnh thứ hai cần thiết bị hoặc máy giả lập đang mở khóa. Các test kiểm tra đăng nhập, đổi tab khi vuốt và xoay, xử lý JSON, model dùng chung và SQLite. Các báo cáo nằm trong `app/build/reports`.

Bộ `HomeNewsFlowTest` với phản hồi mạng mô phỏng được lưu cùng mã nguồn và cấu hình ban đầu trên nhánh local `codex/han-network-tests`. Kết quả chạy bộ đó trên bản cũ không thay thế kiểm tra bản giản lược.
