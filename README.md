# NewsBookmark N3

Ứng dụng Android đọc tin VnExpress và quản lý bài viết đã lưu, viết bằng Java và XML theo các project thực hành của môn học.

Nhánh `han/login-navigation-online` bàn giao phần của Hân: đăng nhập, ghi nhớ đăng nhập, điều hướng ba tab, danh sách tin online và dữ liệu SQLite dùng chung. Nhánh này dựa trên bản `master` đã có model, giao diện và adapter bookmark của Toàn.

## Chạy project

1. Mở thư mục gốc chứa `settings.gradle` trong Android Studio.
2. Trong SDK Manager, cài Android SDK Platform 37 và bộ công cụ mà Gradle yêu cầu.
3. Dùng JDK 25 cho Gradle. Project khai báo toolchain 25; mã Java của ứng dụng dùng mức tương thích Java 11.
4. Chờ Gradle Sync thành công, chọn cấu hình `app` và thiết bị Android API 27 trở lên, rồi bấm Run.
5. Đăng nhập bằng tài khoản minh họa `admin`, mật khẩu `123456`.

Gradle Wrapper đi kèm dùng phiên bản 9.5.0. Mỗi máy tự cấu hình đường dẫn SDK trong `local.properties`; tệp này không đưa lên GitHub.

## Chức năng hiện tại

| Phần | Trạng thái |
| --- | --- |
| Đăng nhập, ghi nhớ và đăng xuất | Đã thực hiện |
| ViewPager và BottomNavigationView | Ba tab, có khôi phục khi xoay màn hình |
| Tin online | Năm chuyên mục, Volley lấy JSON, Picasso tải ảnh |
| Trạng thái tải và lỗi | Báo danh sách rỗng, lỗi dữ liệu hoặc lỗi tải, có nút thử lại |
| Mở bài đã chọn | Truyền model sang WebView cơ bản |
| Model và DbHelper | Hai bảng, khóa ngoại, chống trùng link |
| Bookmark | Giữ giao diện, model tương thích và adapter đã có trên `master`; phần DAO và xử lý đầy đủ tiếp tục ở nhánh của Toàn |
| Danh mục, chia sẻ, lưu bài từ chi tiết | Lan bổ sung vào các màn hình đã có |

Kho SQLite hiện lưu thông tin bài và ghi chú. Đọc toàn văn khi mất mạng cần cơ chế lưu nội dung bổ sung; WebView tải URL gốc cần mạng.

## Tài liệu cho nhóm

- [Bàn giao phần Hân và quy ước dùng chung](docs/BAN_GIAO_HAN.md)
- [Kiểm thử luồng tin online](docs/KIEM_THU_TIN_ONLINE.md)

Package và application ID chung là **`com.ptithcm.newsbookmark_n3`**, theo package đã được cập nhật trên GitHub của nhóm.

## Kiểm tra trước khi ghép

Trên Windows, chạy từ thư mục gốc:

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

Lệnh thứ hai cần một thiết bị hoặc máy giả lập đang mở và không bị màn hình khóa hay hộp thoại hệ thống che. Kết quả tạo tại:

- `app/build/reports/tests/testDebugUnitTest/index.html`
- `app/build/reports/androidTests/connected/debug/index.html`
- `app/build/reports/lint-results-debug.html`
- APK debug: `app/build/outputs/apk/debug/app-debug.apk`

Nhánh này giữ các test đăng nhập, điều hướng, đọc JSON và SQLite. Bộ test mô phỏng mạng cùng cấu hình chạy của bản cũ nằm ở nhánh local `codex/han-network-tests`. Dùng checklist trong tài liệu kiểm thử để kiểm tra Volley và WebView với nguồn tin thật.
