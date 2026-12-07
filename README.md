# FitHome – Ứng dụng thể dục tại nhà

Gồm 2 phần:

```
FitHome/
├── backend/   Node.js + Express + MongoDB (REST API, luật cá nhân hóa)
└── android/   App Android viết bằng Kotlin + Jetpack Compose
```

## 1. Cài đặt một lần

| Phần mềm | Ghi chú |
|---|---|
| Node.js 18 trở lên | https://nodejs.org (bản LTS) |
| MongoDB | **Cách A:** MongoDB Community Server cho Windows (https://www.mongodb.com/try/download/community), lúc cài chọn "Install as a Service" để MongoDB tự chạy.<br>**Cách B:** MongoDB Atlas (miễn phí, trên mạng). Tạo cluster rồi lấy connection string. |
| Android Studio | Bản mới nhất. Lần mở đầu tiên Android Studio sẽ tự tải SDK. |

## 2. Chạy backend

Mở **Command Prompt** hoặc **PowerShell**:

```bat
cd D:\FitHome\backend
npm install
copy .env.example .env
npm run seed
npm run dev
```

- `npm run seed` nạp 67 bài tập và tạo tài khoản **bb1ad3** (`bb1ad3@fithome.vn` / `123456`) có sẵn 2 tuần lịch sử tập.
- `npm run update-videos` cập nhật lại bài tập và video mà không xóa tài khoản.
- Dùng MongoDB Atlas thì mở file `.env` và sửa dòng `MONGODB_URI` trước khi chạy seed.
- Khi thấy dòng `FitHome API đang chạy tại http://localhost:3000` là xong. Kiểm tra nhanh: mở trình duyệt vào http://localhost:3000/api/health, thấy `{"ok":true}` là được.
- Chạy test của luật cá nhân hóa: `npm test`.

## 3. Chạy app Android trên máy ảo

1. Android Studio → **Open** → chọn thư mục `D:\FitHome\android`.
2. Chờ Gradle sync xong (lần đầu mất vài phút vì phải tải thư viện).
   Nếu Android Studio đề nghị nâng cấp Android Gradle Plugin thì có thể đồng ý.
3. **Device Manager** → tạo máy ảo (ví dụ Pixel 7, Android 14 hoặc 15).
4. Bấm **Run ▶**.

App gọi backend qua `http://10.0.2.2:3000/api/`. Đây là địa chỉ mà máy ảo dùng để trỏ về máy tính của bạn, nên **backend phải đang chạy**.

> Chạy trên điện thoại thật: sửa `API_BASE_URL` trong `android/app/build.gradle.kts` thành IP máy tính (ví dụ `http://192.168.1.5:3000/api/`), cho điện thoại và máy tính dùng chung Wi-Fi.

## 4. Kịch bản trình bày trên lớp

1. Đăng nhập `bb1ad3@fithome.vn` / `123456`.
2. **Trang chủ**: buổi tập tiếp theo, streak, tiến độ tuần, lời giải thích lần điều chỉnh gần nhất.
3. **Bài tập**: tìm kiếm (gõ có dấu hay không dấu đều được), lọc theo nhóm cơ, trình độ, dụng cụ. Mở một bài để xem ảnh động tác, hướng dẫn và video.
4. **Bắt đầu tập**: đếm ngược chuẩn bị, tập theo số lần hoặc thời gian, nghỉ giữa hiệp, bỏ qua bài. Kết thúc thì chọn Dễ / Vừa sức / Khó.
5. **Tiến độ**: biểu đồ tuần, 4 tuần, lịch sử các lần điều chỉnh (có mã luật) và lịch sử buổi tập.
6. **Hồ sơ**: đổi tên, sửa mục tiêu (chương trình được tạo lại ngay).

Luật điều chỉnh tự chạy mỗi 7 ngày. API `POST /api/debug/simulate-week` vẫn còn trong backend (không hiện trong app) nếu cần thử luật nhanh bằng Postman.

Muốn làm lại dữ liệu từ đầu thì chạy lại `npm run seed`.

## 5. Cá nhân hóa hoạt động thế nào

**Sinh chương trình** (`backend/src/services/programGenerator.js`, `backend/src/data/templates.js`)

1. Mục tiêu quyết định kiểu buổi trong tuần. Ví dụ Giảm cân: Toàn thân → Cardio → Thân dưới → Toàn thân.
2. Số buổi/tuần quyết định ngày tập. Ví dụ 4 buổi: Thứ 2, 4, 6, Chủ nhật.
3. Mỗi kiểu buổi gồm các "slot" (khởi động, chân, đẩy, kéo, bụng, cardio, giãn cơ). Mỗi slot được lấp bằng bài tập đúng trình độ, đúng dụng cụ người dùng có, ưu tiên nhóm cơ muốn tập trung.
4. Số hiệp và số bài được co giãn cho vừa thời gian mỗi buổi.

**Luật điều chỉnh** (`backend/src/data/rules.json`, `backend/src/services/rulesEngine.js`)

Cứ sau 7 ngày, hệ thống tính các chỉ số của tuần: số buổi đã tập so với kế hoạch, tỷ lệ hoàn thành bài, tỷ lệ buổi thấy Dễ hoặc Khó. Sau đó xét luật theo thứ tự ưu tiên và áp dụng luật đầu tiên thỏa mãn:

| Luật | Điều kiện | Hành động |
|---|---|---|
| R1 Lên trình độ | Tập đủ buổi, hoàn thành ≥ 90%, không thấy khó, đã ở bậc cường độ ≥ 2 | Trình độ +1, đặt lại cường độ |
| R2 Quá khó | ≥ 2 buổi và ≥ 50% số buổi thấy Khó | Giảm 10% số lần lặp, nghỉ thêm 10 giây |
| R3 Bỏ nhiều buổi | Tập < 50% số buổi kế hoạch | Rút ngắn buổi tập 10 phút |
| R4 Hoàn thành ít | Hoàn thành trung bình < 60% | Giảm 15% số lần lặp |
| R5 Tiến bộ | Tập ≥ 75% số buổi, hoàn thành ≥ 90%, không thấy khó | Tăng 10% số lần lặp, giảm 5 giây nghỉ, bậc +1 |
| R6 Giữ nguyên | Các trường hợp còn lại | Không đổi |

Luật nằm trong file JSON nên có thể sửa ngưỡng mà không cần sửa code. Mỗi lần điều chỉnh đều được lưu lại kèm lời giải thích để hiển thị trong app.

## 6. API

| Method | Đường dẫn | Mô tả |
|---|---|---|
| POST | `/api/auth/register` | Đăng ký |
| POST | `/api/auth/login` | Đăng nhập, trả về JWT |
| GET | `/api/me` | Thông tin người dùng |
| PUT | `/api/me/profile` | Lưu onboarding / sửa mục tiêu (tạo lại chương trình nếu cần) |
| GET | `/api/exercises?q=&muscle=&level=&equipment=` | Danh sách bài tập |
| GET | `/api/exercises/:code` | Chi tiết bài tập |
| GET | `/api/programs/current` | Chương trình hiện tại, buổi tiếp theo |
| GET | `/api/programs/adjustments` | Lịch sử điều chỉnh |
| POST | `/api/sessions` | Lưu buổi tập (có thể kích hoạt điều chỉnh) |
| GET | `/api/sessions` | Lịch sử buổi tập |
| GET | `/api/progress/summary` | Thống kê tuần, tháng, streak, biểu đồ |
| POST | `/api/debug/simulate-week` | Mô phỏng 1 tuần để thử luật (`good`, `ok`, `hard`, `skip`), không dùng trong app |

Mọi API trừ `auth` đều cần header `Authorization: Bearer <token>`.

## 7. Cấu trúc app Android

```
app/src/main/java/vn/fithome/app/
├── data/          Model, Retrofit API, lưu token, Repository
└── ui/
    ├── theme/       Màu xanh nước biển / xanh da trời
    ├── auth/        Đăng nhập, đăng ký
    ├── onboarding/  5 bước thu thập thông tin
    ├── home/        Trang chủ
    ├── library/     Thư viện + chi tiết bài tập
    ├── program/     Lịch tập theo tuần
    ├── workout/     Màn hình đang tập (ViewModel quản lý đồng hồ, hiệp, nghỉ)
    ├── progress/    Thống kê, biểu đồ, lịch sử
    └── profile/     Hồ sơ, đổi tên, sửa mục tiêu
```

Toàn bộ chữ trên giao diện nằm trong `res/values/strings.xml`.

## 8. Nguồn dữ liệu

Bài tập và ảnh minh họa lấy từ [free-exercise-db](https://github.com/yuhonas/free-exercise-db) (public domain). Ảnh được tải trực tiếp từ GitHub nên máy ảo cần có mạng. Tên tiếng Việt và hướng dẫn tiếng Việt do nhóm biên soạn. Nút video mở YouTube; muốn gắn video cố định cho một bài thì điền `youtubeId` trong `backend/src/data/exercises.json` rồi chạy lại seed.

## 9. Lỗi thường gặp

| Lỗi | Cách xử lý |
|---|---|
| App báo "Không kết nối được máy chủ" | Backend chưa chạy, hoặc bị tường lửa Windows chặn cổng 3000 (cho phép Node.js khi Windows hỏi). |
| `npm run seed` báo không kết nối được MongoDB | MongoDB chưa chạy (mở Services → MongoDB → Start), hoặc sai `MONGODB_URI`. |
| Ảnh bài tập không hiện | Máy ảo chưa có Internet, thử khởi động lại máy ảo. |
| Gradle sync lỗi phiên bản | Chụp lại lỗi, gửi để sửa. |
