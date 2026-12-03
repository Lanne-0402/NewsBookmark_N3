# Bàn giao phần Hân

Phần Hân cung cấp khung ứng dụng và luồng tin online để Lan, Toàn phát triển trên cùng package, model và cơ sở dữ liệu. Các màn hình dùng Java, XML, `findViewById`, `BaseAdapter`, `ViewPager` và DAO SQLite theo bài mẫu.

## Phạm vi và project tham khảo

| Chức năng | Tệp chính | Mẫu tham khảo |
| --- | --- | --- |
| Đăng nhập và ghi nhớ | `activity/LoginActivity.java`, `activity_login.xml` | `LoginShareReference` |
| Điều hướng ba tab | `activity/MainActivity.java`, `adapter/ViewPagerAdapter.java`, `menu_bottom_nav.xml` | `DemoViewPagerNNavigation` |
| Tải và hiển thị tin | `fragment/HomeNewsFragment.java`, `adapter/NewsOnlineAdapter.java` | `NetworkingAndroid`, `ListViewEnhance` |
| Bóc tách JSON và mô tả HTML | `helper/NewsParser.java` | JSONObject và JSONArray trong bài mạng |
| Truyền bài sang màn hình đọc | `BaiBao.EXTRA_BAI_BAO`, `activity/DetailArticleActivity.java` | `GridViewEnhance`, `DemoWebView` |
| Model và cấu trúc SQLite | `model/BaiBao.java`, `model/DanhMuc.java`, `sqlite/DbHelper.java` | `QuanLySinhVien` |
| Nền nút và ô nhập | Các tệp `bg_*.xml` trong `res/drawable` | `DrawbleShape` |

Đường dẫn Java bắt đầu tại `app/src/main/java/com/ptithcm/newsbookmark_n3`. Giao diện nằm trong `app/src/main/res/layout`.

## Quy ước chung

| Nội dung | Giá trị |
| --- | --- |
| Package và application ID | `com.ptithcm.newsbookmark_n3` |
| Activity khởi động | `.activity.LoginActivity` |
| Các package con | `activity`, `fragment`, `adapter`, `model`, `sqlite`, `helper` |
| Thứ tự tab | 0 Home, 1 Bookmark, 2 Category |
| Khóa truyền bài báo | `BaiBao.EXTRA_BAI_BAO`, giá trị `bai_bao` |
| SharedPreferences | `LoginActivity.PREFS_NAME`, giá trị `login_check` |
| Cờ ghi nhớ | `LoginActivity.KEY_REMEMBER_LOGIN`, giá trị `remember_login`, kiểu boolean |
| Tài khoản minh họa | `admin` / `123456` |

Tên `com.example.newsbookmark_n3` đã được chuyển theo package chung trên GitHub. APK cũ có application ID đó là một ứng dụng khác, dữ liệu riêng của APK cũ không tự chuyển sang package mới.

Khi ghép, dùng tiếp class đã có trong các package trên. Không tạo thêm một `MainActivity`, `BaiBao` hay `BookmarkFragment` ở package khác.

## Model bài báo

`BaiBao` triển khai `Serializable` để truyền qua Explicit Intent.

| Thuộc tính Java | Kiểu | Cột SQLite | Quy ước |
| --- | --- | --- | --- |
| `id` | int | `id` | Bài online chưa lưu có ID 0; SQLite tự cấp ID khi lưu |
| `tieuDe` | String | `tieu_de` | Tiêu đề không rỗng |
| `moTa` | String | `mo_ta` | Tóm tắt đã bỏ thẻ HTML |
| `ngayDang` | String | `ngay_dang` | Ngày đăng từ API, khác với ngày lưu |
| `linkAnh` | String | `link_anh` | Có thể rỗng, adapter có ảnh mặc định |
| `linkBaiViet` | String | `link_bai_viet` | URL gốc, dùng kiểm tra lưu trùng |
| `ngayLuu` | String | `ngay_luu` | Định dạng `yyyy-MM-dd HH:mm:ss` |
| `ghiChu` | String | `ghi_chu_ca_nhan` | Ghi chú cá nhân |
| `danhMucId` | int | `danh_muc_id` | Bài online có giá trị 0; phải chọn ID danh mục tồn tại trước khi lưu |

Model có constructor rỗng, constructor 5 chuỗi cho tin online và constructor 6 tham số của phần bookmark trên GitHub. Giữ cả `getGhiChu` / `setGhiChu` và `getGhiChuCaNhan` / `setGhiChuCaNhan` để tương thích với nhánh `toan/bookmark`; cả hai cặp hàm cùng đọc và ghi một trường, không lưu hai bản ghi chú khác nhau.

`DanhMuc` gồm `int id` và `String tenDanhMuc`. `toString()` trả tên danh mục để dùng với Spinner.

## Cơ sở dữ liệu

`DbHelper` quản lý **NewsDatabase.db**, phiên bản **1**. Dùng các hằng `TABLE_*` và `COL_*` trong class này khi viết DAO.

### Bảng danh mục

```sql
CREATE TABLE danh_muc (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    ten_danh_muc TEXT NOT NULL CHECK(length(trim(ten_danh_muc)) > 0)
);
```

### Bảng tin đã lưu

```sql
CREATE TABLE tin_da_luu (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    tieu_de TEXT NOT NULL CHECK(length(trim(tieu_de)) > 0),
    mo_ta TEXT,
    ngay_dang TEXT,
    link_anh TEXT,
    link_bai_viet TEXT NOT NULL UNIQUE CHECK(length(trim(link_bai_viet)) > 0),
    ngay_luu TEXT NOT NULL DEFAULT (datetime('now', 'localtime')),
    ghi_chu_ca_nhan TEXT,
    danh_muc_id INTEGER NOT NULL,
    FOREIGN KEY (danh_muc_id) REFERENCES danh_muc(id) ON DELETE RESTRICT
);
CREATE INDEX idx_tin_da_luu_danh_muc ON tin_da_luu(danh_muc_id);
```

Khóa ngoại được bật trong `onConfigure()`. Danh mục còn bài báo sẽ không xóa được. SQLite kiểm tra trùng `link_bai_viet` ngay cả khi màn hình đã kiểm tra trước đó.

Khi insert, DAO có thể **bỏ cột `ngay_luu`** để SQLite tự gán thời gian, hoặc tự gán chuỗi hợp lệ theo `DbHelper.NGAY_LUU_FORMAT`. Không ghi `BaiBao.getNgayLuu()` nếu giá trị vẫn là chuỗi rỗng của model online. Cần lưu và đọc thêm `mo_ta`, `ngay_luu` để giao diện bookmark có đủ dữ liệu.

Không tăng `DB_VERSION` tùy ý. `onUpgrade()` hiện báo lỗi nếu gặp phiên bản chưa có migration; khi đổi schema cần thêm chuyển đổi dữ liệu bằng `ALTER TABLE` hoặc migration phù hợp trước khi tăng phiên bản. Không xóa bảng để xử lý lỗi ghép vì có thể mất bài đã lưu.

## Các điểm ghép với Lan

Lan hoàn thiện `CategoryFragment`, `DanhMucAdapter`, `DanhMucDAO` và `DetailArticleActivity`. Trong màn hình chi tiết đã có phần nhận Intent, WebView và nút quay lại; cần bổ sung chia sẻ và hộp thoại lưu bài.

Luồng lưu bài:

1. Nhận `BaiBao` từ khóa `BaiBao.EXTRA_BAI_BAO`.
2. Đọc danh mục bằng `DanhMucDAO.getAll()`; nếu chưa có danh mục, hướng dẫn người dùng tạo trước.
3. Cho chọn danh mục và nhập ghi chú; gán `danhMucId`, `ghiChu` vào model.
4. Gọi `BaiBaoDAO.checkTonTai(linkBaiViet)`, sau đó gọi `insert()` và kiểm tra kết quả.
5. Chỉ báo lưu thành công khi DAO trả ID hợp lệ; xử lý trường hợp -1 hoặc vi phạm ràng buộc.

Hợp đồng dự kiến cho `DanhMucDAO`: `insert()` trả long ID hoặc -1; `update()` và `delete()` trả int số dòng; `getAll()` trả `List<DanhMuc>`. Đây là các hàm Lan cần bổ sung, chưa có triển khai trong nhánh Hân.

Nút đăng xuất hiện xóa SharedPreferences nêu trên và mở Login bằng `NEW_TASK | CLEAR_TASK`, để nút Back không quay lại phiên vừa đăng xuất. Giữ quy ước này khi bổ sung giao diện danh mục.

## Các điểm ghép với Toàn

Các tệp bookmark đã có trên `master` được giữ lại: `BookmarkFragment`, `BookmarkAdapter`, `fragment_bookmark.xml`, `item_bookmark.xml`, `dialog_sua_ghi_chu.xml`. Chúng là phần đang phát triển; giao diện và adapter này chưa nối CRUD trong bản nền.

Nhánh `toan/bookmark` có các hàm `BaiBaoDAO` sau, tương thích với tên bảng và ghi chú trong model chung:

| Hàm | Kết quả |
| --- | --- |
| `insert(BaiBao)` | long ID mới hoặc -1 |
| `checkTonTai(String)` | boolean |
| `updateGhiChu(int, String, int)` | int số dòng cập nhật |
| `delete(int)` | int số dòng xóa |
| `getAll()` | List bài báo |
| `getByDanhMuc(int)` | List bài báo theo danh mục |
| `searchByKeyword(String)` | List bài có tiêu đề hoặc ghi chú khớp từ khóa |

Toàn cần giữ cả `moTa` và `ngayLuu` khi đọc/ghi. Nếu tìm kiếm trong một danh mục đang chọn, kết hợp điều kiện danh mục với `(tieu_de LIKE ? OR ghi_chu_ca_nhan LIKE ?)`, dùng tham số truy vấn.

`ViewPagerAdapter` dùng `BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT`. Bookmark nên tải lại danh mục và bài báo trong `onResume()` để cập nhật khi quay về từ màn hình chi tiết hoặc đổi tab. Đọc lại từ SQLite, không truyền danh sách tĩnh từ Home sang Bookmark.

## Nhánh Git và ghép code

Nhánh bàn giao: `han/login-navigation-online`. Hân đưa code lên nhánh này để nhóm kiểm tra trước khi nhập vào `master`.

Với Toàn đang làm ở nhánh `toan/bookmark`, lưu hoặc commit công việc trước, lấy cập nhật từ GitHub rồi ghép nhánh Hân vào nhánh của mình. Nếu có xung đột ở `BaiBao`, giữ model đầy đủ với cả hai tên getter ghi chú. Giữ triển khai BookmarkFragment và BaiBaoDAO của Toàn; không thay chúng bằng bản khung.

Lan bắt đầu từ nhánh bàn giao hoặc từ `master` sau khi nhóm đã ghép nhánh Hân. Không chép nguyên project cũ đè lên thư mục chung.

Trước khi ghép, chạy các kiểm tra trong README và kiểm tra toàn luồng: đăng nhập, chọn tin, mở chi tiết, tạo danh mục, lưu bài, xem bookmark, sửa ghi chú/chuyển danh mục, tìm kiếm/lọc và xóa. Chỉ đánh dấu hoàn thành toàn ứng dụng khi luồng này chạy được trên bản ghép.
