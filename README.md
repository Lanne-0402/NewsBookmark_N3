# NewsBookmark_N3

Ứng dụng Android đọc tin tức từ nguồn RSS VnExpress, lưu bài viết kèm ghi chú cá nhân và đọc lại ngoại tuyến bằng cơ sở dữ liệu SQLite cục bộ. Sản phẩm được thực hiện cho đồ án học phần **Phát triển ứng dụng cho các thiết bị di động** (PTIT Cơ sở tại TP. Hồ Chí Minh, Lớp `D23CQPTUD01-N`, Nhóm 3).

## Tính năng chính

- **Đăng nhập, đăng ký và ghi nhớ phiên**: hỗ trợ đăng ký tài khoản cục bộ, ghi nhớ phiên đăng nhập bằng `SharedPreferences` (`login_check` tách riêng khỏi `user_account`).
- **Đọc tin trực tuyến**: tải và hiển thị danh sách bài viết theo 5 chuyên mục RSS VnExpress (*Tin mới nhất*, *Công nghệ / Số hóa*, *Kinh doanh*, *Thể thao*, *Giáo dục*) qua `Volley` + `RSS2JSON` và tải ảnh bằng `Picasso`.
- **Đọc chi tiết và lưu ngoại tuyến**: xem bài báo trong `WebView`, phóng to/thu nhỏ cỡ chữ (`A-` / `A+`), chia sẻ liên kết hoặc mở trình duyệt ngoài, lưu toàn văn trang web dạng `.mht` (`WebView.saveWebArchive`) để đọc lại khi mất mạng.
- **Kho tin đã lưu**: lọc theo danh mục, tìm kiếm theo tiêu đề hoặc ghi chú, chỉnh sửa ghi chú và chuyển danh mục trên màn hình riêng (`SuaGhiChuActivity`), xóa bài kèm dọn tệp `.mht`.
- **Quản lý tủ danh mục**: xem số lượng bài theo từng danh mục, thêm/sửa/xóa danh mục và đăng xuất khỏi ứng dụng.

## Giao diện sản phẩm

| Đăng nhập | Tin mới trực tuyến | Đọc chi tiết bài báo |
| :---: | :---: | :---: |
| <img src="screenshots/login.png" alt="Màn hình đăng nhập" width="220" /> | <img src="screenshots/home_news.png" alt="Màn hình tin mới" width="220" /> | <img src="screenshots/detail_article.png" alt="Màn hình đọc chi tiết" width="220" /> |

| Kho tin đã lưu | Sửa ghi chú & đổi danh mục | Quản lý danh mục |
| :---: | :---: | :---: |
| <img src="screenshots/bookmark.png" alt="Màn hình kho tin đã lưu" width="220" /> | <img src="screenshots/edit_note.png" alt="Màn hình sửa ghi chú" width="220" /> | <img src="screenshots/category.png" alt="Màn hình quản lý danh mục" width="220" /> |

## Cấu trúc dự án

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/ptithcm/newsbookmark_n3/
│   ├── activity/
│   │   ├── LoginActivity.java
│   │   ├── RegisterActivity.java
│   │   ├── MainActivity.java
│   │   ├── DetailArticleActivity.java
│   │   └── SuaGhiChuActivity.java
│   ├── adapter/
│   │   ├── ViewPagerAdapter.java
│   │   ├── NewsOnlineAdapter.java
│   │   ├── BookmarkAdapter.java
│   │   └── DanhMucAdapter.java
│   ├── fragment/
│   │   ├── HomeNewsFragment.java
│   │   ├── BookmarkFragment.java
│   │   └── CategoryFragment.java
│   ├── helper/
│   │   └── NewsParser.java
│   ├── model/
│   │   ├── BaiBao.java
│   │   └── DanhMuc.java
│   └── sqlite/
│       ├── DbHelper.java
│       ├── BaiBaoDAO.java
│       └── DanhMucDAO.java
└── res/
    ├── drawable/
    ├── layout/
    ├── menu/
    ├── mipmap-anydpi/
    └── values/
```

## Công nghệ sử dụng

- **Ngôn ngữ & Giao diện**: Java 11, XML (Material 3)
- **Android SDK & Build**: `minSdk 27` (Android 8.1), `compileSdk / targetSdk 37`, Gradle Wrapper `9.5.0`, AGP `9.3.3`
- **Thư viện chính**: `Volley 1.2.1`, `Picasso 2.8`, `AndroidX AppCompat / Fragment / ViewPager / Material`
- **Lưu trữ cục bộ**: `SQLite` (`NewsDatabase.db`), `SharedPreferences`, Internal Storage (`.mht`)

## Hướng dẫn chạy

1. Mở thư mục gốc dự án trong **Android Studio** và chờ Gradle Sync hoàn tất.
2. Chọn thiết bị thật hoặc máy ảo Android (API 27 trở lên), sau đó bấm **Run (`app`)**.
3. Đăng nhập nhanh bằng tài khoản minh họa `admin` / `123456` hoặc tạo tài khoản mới tại màn hình **Đăng ký**.

## Thành viên thực hiện (Nhóm 3)

| Họ và tên | MSSV | Vai trò |
| --- | --- | --- |
| Lâm Quốc Toàn | N23DCPT108 | Nhóm trưởng |
| Nông Thị Hồng Lan | N23DCPT029 | Thành viên |
| Nguyễn Ngọc Gia Hân | N23DCPT019 | Thành viên |
