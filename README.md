# MocTam_android
úng dụng đọc truyện offline android 

## 1. Tên dự án

- **Tên ứng dụng:** Mộc tầm (Mộc Tầm)
- **Tên tiếng Anh:** Moc Tam
- **Package name:** `com.moctam.reader`
- **Repository gợi ý:** `MocTam-Android`
- **Phiên bản:** `1.0`

## 2. Giới thiệu ý tưởng

**Mộc tầm** hướng đến việc xây dựng một không gian đọc sách và truyện ngắn tối giản trên Android. Màu sắc chủ đạo là xanh pastel dịu mắt kết hợp nền trắng sạch sẽ, loại bỏ hoàn toàn quảng cáo, mạng xã hội hay kết nối Internet rườm rà để người đọc tập trung vào từng trang chữ.

## 3. Mục tiêu ứng dụng

- Cung cấp trải nghiệm đọc truyện hoàn toàn **offline**, không cần quyền truy cập Internet.
- Lưu trữ cài đặt giao diện đọc, danh sách yêu thích và tiến độ đọc bằng `SharedPreferences`.
- Cho phép người dùng mở rộng thư viện bằng cách nhập tệp văn bản `.txt` mã hóa UTF-8 thông qua **Android Storage Access Framework (SAF)** mà không cần xin quyền truy cập toàn bộ bộ nhớ.
- Kết hợp rõ ràng và dễ hiểu giữa **Java**, **Kotlin** và **XML Layout** trong cấu trúc dự án Android Studio chuẩn.

## 4. Các chức năng chính

1. **Màn hình thư viện (`LibraryActivity.kt`):**
   - Hiển thị 6 truyện mẫu nguyên bản (mỗi truyện 3 chương) kèm ảnh bìa minh họa.
   - Tìm kiếm truyện theo tên truyện hoặc tác giả.
   - Chuyển đổi bộ lọc giữa **Tất cả** và **Yêu thích**.
   - Nút **Thêm TXT** nhập truyện tiếng Việt UTF-8 từ thiết bị qua SAF.
   - Nút chuyển đến trang **Giới thiệu**.
2. **Màn hình chi tiết truyện (`StoryDetailActivity.kt`):**
   - Hiển thị bìa, tên truyện, tác giả, thể loại, mô tả và danh sách chương.
   - Thêm/xóa truyện khỏi danh sách yêu thích.
   - Nút **Tiếp tục đọc** mở đúng chương và vị trí đọc gần nhất.
   - Hỗ trợ xóa các truyện do người dùng nhập từ tệp TXT.
3. **Màn hình đọc truyện (`ReaderActivity.kt`):**
   - Hiển thị nội dung truyện mượt mà, cuộn toàn bộ chương.
   - Điều hướng **Chương trước** / **Chương sau** và nút quay lại.
   - Tự động lưu chương và vị trí cuộn (`scrollY`) khi rời màn hình hoặc chuyển chương.
   - **Tùy chỉnh giao diện đọc** (Bottom Sheet):
     - Chế độ nền: **Sáng**, **Giấy cổ (Sepia)**, **Tối**.
     - Cỡ chữ: Nút tăng/giảm (`A-` / `A+`) và 3 mức chọn nhanh (**Nhỏ**, **Vừa**, **Lớn**).
     - Khoảng cách dòng: **Gọn** (1.35x), **Vừa** (1.6x), **Thoáng** (1.9x).
     - Kiểu chữ: **Mặc định**, **Serif**, **Sans-serif**.
     - Tự động lưu và áp dụng lại ngay khi mở ứng dụng lần sau.
4. **Trang giới thiệu (`AboutActivity.kt`):**
   - Hiển thị đầy đủ thông tin ứng dụng, phiên bản, tác giả, MSSV, lớp, học phần, mã học phần, công nghệ, công cụ hỗ trợ và đường dẫn GitHub.

## 5. Công nghệ sử dụng

- **Ngôn ngữ:** Java + Kotlin (tương thích JDK 17)
- **Giao diện:** XML Layout (`app/src/main/res/layout`)
- **Nền tảng:** Android SDK (`minSdk = 23`, `compileSdk = 35`, `targetSdk = 35`)
- **Thư viện:** AndroidX (`core-ktx`, `appcompat`, `recyclerview`, `cardview`, `constraintlayout`), Material Components
- **Build system:** Gradle Kotlin DSL (`build.gradle.kts`, `settings.gradle.kts`)
- **Lưu trữ offline:** `SharedPreferences`, thư mục `assets/stories.json` và bộ nhớ riêng của ứng dụng (`filesDir/imported_stories/`)
- **Không sử dụng:** Firebase, máy chủ backend, API Key, quảng cáo, Internet permission.

## 6. Cấu trúc thư mục

```text
MocTam-Android/
├── .github/workflows/
│   └── android-build.yml          # Tự động build Debug APK trên GitHub Actions
├── .gitignore
├── README.md
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── gradle/wrapper/
│   └── gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── assets/
        │   └── stories.json       # 6 truyện mẫu nguyên bản (mỗi truyện 3 chương)
        ├── java/com/moctam/reader/
        │   ├── adapter/
        │   │   ├── ChapterAdapter.java
        │   │   └── StoryAdapter.java
        │   ├── data/
        │   │   ├── PreferencesManager.java
        │   │   └── StoryRepository.java
        │   ├── model/
        │   │   ├── Chapter.java
        │   │   └── Story.java
        │   └── util/
        │       └── TxtImportHelper.java
        ├── kotlin/com/moctam/reader/ui/
        │   ├── AboutActivity.kt
        │   ├── LibraryActivity.kt
        │   ├── ReaderActivity.kt
        │   └── StoryDetailActivity.kt
        └── res/
            ├── drawable/          # Biểu tượng vector, hình nền bo tròn và 6 ảnh bìa
            ├── layout/            # 7 file XML giao diện
            ├── mipmap-anydpi-v26/ # Adaptive icon ứng dụng
            ├── values/            # colors.xml, strings.xml, themes.xml
            └── xml/               # backup_rules.xml, data_extraction_rules.xml
```

## 7. Hướng dẫn mở dự án bằng Android Studio

1. Giải nén tệp `MocTam-Android.zip` (hoặc `git clone` từ GitHub).
2. Mở **Android Studio** (khuyến nghị bản Ladybug 2024.2 trở lên).
3. Chọn **File → Open** và trỏ tới thư mục `MocTam-Android`.
4. Kiểm tra **JDK 17** tại **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**.
5. Chờ Android Studio tự động đồng bộ Gradle (**Sync Project with Gradle Files**).

## 8. Hướng dẫn build APK

### Cách 1: Build bằng giao diện Android Studio
1. Chọn **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
2. Khi build thành công, nhấn **locate** ở góc dưới màn hình để lấy tệp `app/build/outputs/apk/debug/app-debug.apk`.

### Cách 2: Build bằng dòng lệnh Terminal
```bash
# Nếu chưa có gradle-wrapper.jar, chạy lệnh sau một lần (cần cài Gradle trên máy):
gradle wrapper --gradle-version 8.9

# Build Debug APK:
./gradlew assembleDebug
```
Trên Windows sử dụng `gradlew.bat assembleDebug`.

## 9. Hướng dẫn chạy trên thiết bị thật hoặc máy ảo

- **Máy ảo (Emulator):** Mở **Device Manager**, tạo một máy ảo Android API 23–35, sau đó nhấn nút **Run** (tam giác xanh) trên thanh công cụ Android Studio.
- **Thiết bị thật:**
  1. Bật **Tùy chọn nhà phát triển** và **Gỡ lỗi USB (USB Debugging)** trên điện thoại Android.
  2. Kết nối điện thoại với máy tính bằng cáp USB và nhấn **Cho phép gỡ lỗi**.
  3. Chọn tên thiết bị trên thanh công cụ Android Studio và nhấn **Run**.

## 10. Thông tin tác giả

- **Tác giả:** Nguyễn Thị Như Ý
- **Mã sinh viên:** K235480106081
- **Lớp:** 59KMT (K59KMT)
- **Học phần:** Phát triển ứng dụng trên thiết bị di động
- **Mã học phần:** TEE0419
- **Công cụ hỗ trợ:** Google AI Studio

## 11. Hướng phát triển trong tương lai

- Hỗ trợ đánh dấu (bookmark) nhiều vị trí trích dẫn yêu thích trong cùng một chương.
- Hỗ trợ nhập thêm định dạng sách điện tử `.epub`.
- Bổ sung bộ lọc theo thể loại truyện và thống kê thời gian đọc trong tuần.
- Cho phép sao lưu và khôi phục thủ công toàn bộ thư viện cá nhân qua tệp nén cục bộ.
