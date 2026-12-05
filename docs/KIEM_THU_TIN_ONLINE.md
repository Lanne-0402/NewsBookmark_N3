# Kiểm thử luồng tin online

Bộ kiểm thử của Hân kiểm tra danh sách tin, trạng thái tải và dữ liệu chuyển sang màn hình chi tiết. Dữ liệu tự động được mô phỏng ở lớp truyền HTTP để kết quả không phụ thuộc mạng hoặc hạn mức của RSS2JSON.

## Cách kiểm thử tự động

`HomeNewsFlowTest` dùng FragmentScenario và Espresso để thao tác trên `HomeNewsFragment` thật. Volley vẫn chạy hàng đợi, đọc HTTP response, phân tích JSON và gọi callback như ứng dụng bình thường. `ScriptedHttpStack` chỉ thay đường truyền bằng phản hồi được chuẩn bị cho từng nguồn RSS.

Mã ứng dụng chỉ tách hàm `createRequestQueue(Context)` để lớp kiểm thử có thể thay HTTP stack. Khi chạy bình thường, hàm này vẫn gọi `Volley.newRequestQueue(context)`. Không có nguồn tin giả hay công tắc kiểm thử trong giao diện sản phẩm.

Kiểm thử mở Spinner và chọn trực tiếp trên cửa sổ dropdown, sau đó kiểm tra listener, yêu cầu mạng và kết quả hiển thị thật. Host kiểm thử có padding thanh hệ thống tương tự MainActivity để nút chọn không bị thanh trạng thái che trên Android mới.

| Tình huống tự động | Điều cần xác nhận |
| --- | --- |
| Chọn đủ năm chuyên mục | URL chứa đúng RSS, bài hiển thị đúng tiêu đề, mô tả và ngày đăng |
| Danh sách rỗng | Hiện thông báo rỗng và nút thử lại |
| API báo lỗi hoặc JSON sai cú pháp | Hiện thông báo dữ liệu lỗi; thử lại có thể phục hồi |
| Mất kết nối và HTTP 429 | Phân biệt lỗi mạng với giới hạn truy cập; thử lại hiển thị tin mới |
| Phản hồi thành công cũ về chậm | Không ghi đè danh sách của chuyên mục mới |
| Phản hồi lỗi cũ về chậm | Không che danh sách của chuyên mục mới |
| Rời màn hình trong lúc tải rồi quay lại | Yêu cầu cũ bị hủy, màn hình tải lại và không bị callback cũ làm hỏng |
| Khởi tạo lại màn hình | Giữ chuyên mục đã chọn và tải đúng nguồn |
| Chạm bài báo | Gửi Intent đúng DetailArticleActivity và đủ dữ liệu BaiBao bằng khóa chung |

Hai trường hợp danh sách rỗng và JSON lỗi nằm trong cùng một bài kiểm thử; mất kết nối và HTTP 429 cũng nằm trong cùng một bài. `HomeNewsFlowTest` có 8 bài kiểm thử.

Kiểm thử chạm bài dùng Espresso Intents để bắt và kiểm tra Intent. Nó không tải website bên ngoài, không xác nhận nội dung toàn văn của WebView. Phần WebView, chia sẻ và lưu bài cần được kiểm tra cùng phần của Lan khi ghép.

Các lớp kiểm thử khác:

- `NewsParserTest`: tóm tắt HTML, ảnh trong description/enclosure, bài thiếu trường và URL không hợp lệ.
- `LoginNavigationTest`: nhập sai, ghi nhớ hoặc không ghi nhớ, đăng xuất, đồng bộ tab và xoay màn hình không tạo trùng Fragment.
- `DbHelperTest`: kiểm tra schema trên SQLite trong bộ nhớ, không sửa kho bài báo của người dùng; có chống trùng link, khóa ngoại, đổi danh mục và ngày lưu mặc định.
- `BaiBaoTest`: bảo toàn dữ liệu khi Serializable và tương thích constructor/getter ghi chú của phần bookmark.

## Chạy và đọc kết quả

```powershell
.\gradlew.bat :app:assembleDebug :app:lintDebug :app:testDebugUnitTest :app:connectedDebugAndroidTest --continue
```

Để chỉ chạy kiểm thử online:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.ptithcm.newsbookmark_n3.HomeNewsFlowTest"
```

Thiết bị kiểm thử cần được mở khóa. Nếu máy giả lập có hộp thoại System UI không phản hồi, xử lý hoặc khởi động lại máy giả lập trước khi chạy, tránh hiểu nhầm lỗi tiêu điểm cửa sổ là lỗi ứng dụng.

Mở báo cáo HTML trong `app/build/reports/androidTests/connected/debug/index.html` và `app/build/reports/tests/testDebugUnitTest/index.html`. Nhật ký từng kiểm thử nằm trong `app/build/outputs/androidTest-results/connected`.

## Kiểm tra thủ công với nguồn tin thật

| Bước | Kết quả mong đợi |
| --- | --- |
| Đăng nhập `admin` / `123456` | Mở tab Tin mới |
| Chọn lần lượt Tin mới nhất, Công nghệ, Kinh doanh, Thể thao, Giáo dục | Có tin từ nguồn tương ứng; không giữ danh sách của chuyên mục trước |
| Đổi liên tiếp các chuyên mục khi đang tải | Kết quả cuối khớp lựa chọn cuối |
| Kiểm tra bài có ảnh và bài không có ảnh | Ảnh đúng bài; bài không ảnh dùng ảnh mặc định, không nhận ảnh từ dòng cũ |
| Ngắt mạng, bấm Làm mới, kết nối lại rồi Thử lại | Có thông báo và phục hồi được danh sách |
| Rời ứng dụng lúc đang tải rồi quay lại | Không văng ứng dụng, không mắc kẹt ở vòng tải |
| Xoay màn hình ở chuyên mục khác mặc định | Giữ chuyên mục; menu đáy và trang khớp nhau |
| Chạm một bài rồi quay lại | Mở đúng URL và tiêu đề; quay về được danh sách |

RSS2JSON có thể giới hạn truy cập và nguồn báo có thể thay đổi. Chỉ ghi nhận nguồn tin thật đạt sau khi thực hiện các bước trên; kết quả tự động với phản hồi mô phỏng không thay thế xác nhận dịch vụ bên ngoài.

## Kết quả bàn giao

Kiểm tra ngày 03/12/2026 trên package `com.ptithcm.newsbookmark_n3`, máy giả lập Pixel 9 chạy Android 17:

| Kiểm tra | Kết quả |
| --- | --- |
| Assemble debug | Thành công |
| Lint debug | 0 lỗi, 27 cảnh báo |
| Kiểm thử trên máy tính | 3 đạt, 0 lỗi |
| Kiểm thử trên Android | 19 đạt, 0 lỗi, 0 bỏ qua |
| Riêng HomeNewsFlowTest | 8 đạt |
| Kiểm tra HTTP với năm nguồn RSS thật | Cả năm trả `status=ok`, mỗi nguồn 10 bài |

Tổng cộng 22 kiểm thử đạt. Các cảnh báo lint gồm gợi ý phiên bản thư viện, JavaScript trong WebView và các tài nguyên/layout bookmark đang được hoàn thiện khi ghép nhóm. Không tắt toàn bộ lint để bỏ qua chúng. `app/lint.xml` chỉ bỏ cảnh báo quyền thông báo từ nhánh NotificationAction không được sử dụng của Picasso.

Kiểm tra HTTP thật xác nhận dịch vụ trả dữ liệu, chưa xác nhận toàn bộ nội dung website trong WebView. Kiểm tra thủ công WebView, ảnh trên nguồn thật và toàn luồng lưu bài vẫn thực hiện theo bảng ở trên khi ghép với Lan, Toàn.
