<h1 align="center">FitHome</h1>

<p align="center">
  <b>Ứng dụng Android tập thể dục tại nhà, tự sinh chương trình tập riêng cho từng người và tự điều chỉnh độ khó mỗi tuần.</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Node.js-Express-339933?logo=nodedotjs&logoColor=white" alt="Node.js Express">
  <img src="https://img.shields.io/badge/MongoDB-Atlas-47A248?logo=mongodb&logoColor=white" alt="MongoDB Atlas">
  <img src="https://img.shields.io/badge/Deploy-Render-46E3B7?logo=render&logoColor=black" alt="Render">
</p>

---

## Mục lục

- [Giới thiệu](#giới-thiệu)
- [Ảnh chụp màn hình](#ảnh-chụp-màn-hình)
- [Thông tin nhóm](#thông-tin-nhóm)
- [Tính năng chính](#tính-năng-chính)
- [Điểm kỹ thuật nổi bật](#điểm-kỹ-thuật-nổi-bật)
- [Kiến trúc hệ thống](#kiến-trúc-hệ-thống)
- [Công nghệ sử dụng](#công-nghệ-sử-dụng)
- [Cấu trúc thư mục](#cấu-trúc-thư-mục)
- [Chạy thử](#chạy-thử)
- [API chính](#api-chính)
- [Hướng phát triển](#hướng-phát-triển)
- [Nguồn dữ liệu](#nguồn-dữ-liệu)

## Giới thiệu

Người mới tập ở nhà thường không biết nên tập bài gì, tập bao nhiêu, và khi nào thì tăng độ khó. Phần lớn app hiện có đưa ra các giáo án cố định, không thay đổi theo kết quả tập thực tế.

**FitHome** giải quyết việc này theo hai bước:

1. **Cá nhân hóa ban đầu.** Người dùng chọn mục tiêu, trình độ, thời gian mỗi buổi, số buổi mỗi tuần, dụng cụ và nhóm cơ muốn tập trung. Từ đó app sinh ra lịch tập tuần vừa đúng thời lượng.
2. **Tự điều chỉnh mỗi tuần.** Sau mỗi buổi, người dùng chọn cảm nhận Dễ, Vừa hay Khó. Cuối tuần, bộ luật xem xét số buổi đã tập, tỉ lệ hoàn thành và cảm nhận, rồi tăng hoặc giảm cường độ, lên trình độ hoặc rút ngắn buổi tập. Mỗi lần điều chỉnh đều có lời giải thích cho người dùng.

## Ảnh chụp màn hình

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/login.jpg" width="220" alt="Đăng nhập"><br><sub>Đăng nhập</sub></td>
    <td align="center"><img src="docs/screenshots/home.jpg" width="220" alt="Trang chủ"><br><sub>Trang chủ</sub></td>
    <td align="center"><img src="docs/screenshots/library.jpg" width="220" alt="Thư viện bài tập"><br><sub>Thư viện bài tập</sub></td>
    <td align="center"><img src="docs/screenshots/exercise_detail.jpg" width="220" alt="Chi tiết bài tập"><br><sub>Chi tiết bài tập</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/workout.jpg" width="220" alt="Đang tập"><br><sub>Đang tập</sub></td>
    <td align="center"><img src="docs/screenshots/progress.jpg" width="220" alt="Tiến độ"><br><sub>Tiến độ</sub></td>
    <td align="center"><img src="docs/screenshots/history.jpg" width="220" alt="Điều chỉnh và lịch sử"><br><sub>Điều chỉnh và lịch sử</sub></td>
    <td align="center"><img src="docs/screenshots/profile.jpg" width="220" alt="Hồ sơ"><br><sub>Hồ sơ</sub></td>
  </tr>
</table>

## Thông tin nhóm

| | |
|---|---|
| **Môn học** | Phát triển ứng dụng cho các thiết bị di động |
| **Giảng viên** | Đào Ngọc Phong |

| Thành viên | MSSV | Phần việc chính | Đóng góp |
|---|---|---|---|
| **Đặng Gia Bảo** | B23DCCN069 | Sinh chương trình tập, luật điều chỉnh hằng tuần, luồng thực hiện buổi tập, theo dõi tuần và streak, kiến trúc hệ thống, cơ sở dữ liệu, deploy backend | 60% |
| **Vũ Thế Anh** | B23DCDT021 | Đăng ký, đăng nhập và hồ sơ, thư viện bài tập và video, tập lẻ, màn Tiến độ, thiết kế giao diện, dữ liệu bài tập | 40% |

## Tính năng chính

- **Đăng ký, đăng nhập** bằng email và mật khẩu (JWT, mật khẩu mã hóa bcrypt).
- **Thiết lập hồ sơ 5 bước:** mục tiêu (giảm cân, tăng cơ, sức bền, duy trì), trình độ, thời gian, số buổi/tuần, dụng cụ, nhóm cơ, chỉ số cơ thể.
- **Chương trình tập cá nhân hóa:** lịch tuần với kiểu buổi theo mục tiêu, hình cơ thể tô vùng cơ của từng buổi.
- **Tập theo hướng dẫn:** đếm ngược chuẩn bị, tập theo số lần hoặc theo giây, nghỉ giữa hiệp, bỏ qua hiệp, tạm dừng, lưu phần đã tập.
- **Tự điều chỉnh hằng tuần** bằng bộ luật R1–R7, có lời giải thích từng lần.
- **Theo dõi tuần:** buổi tiếp theo, buổi bỏ lỡ có nút **Tập bù**, tập trước, streak chỉ tính khi tập đúng lịch.
- **Thư viện 67 bài tập:** tìm kiếm có dấu hoặc không dấu, lọc theo nhóm cơ, trình độ, dụng cụ. Có ảnh hoặc GIF, hướng dẫn tiếng Việt và tiếng Anh, **video YouTube phát ngay trong app**.
- **Tập lẻ một bài** từ thư viện, lưu vào lịch sử riêng.
- **Thống kê tiến độ:** số buổi, phút, calo theo tuần và tháng, biểu đồ, lịch sử buổi tập và lịch sử điều chỉnh.
- **Hồ sơ:** BMI, thông số tập luyện, sửa mục tiêu (lịch được sinh lại ngay).

## Điểm kỹ thuật nổi bật

**1. Sinh chương trình có trọng số và tự khớp thời lượng**

Mỗi kiểu buổi gồm các ô bài (khởi động, chân, đẩy, kéo, bụng, cardio, giãn cơ). Mỗi ô được lấp bằng một bài hợp lệ (đúng loại, đúng dụng cụ, không vượt trình độ), chọn ngẫu nhiên có trọng số: đúng trình độ +2, dùng dụng cụ +1,5, đúng nhóm cơ tập trung +3. Sau đó thuật toán thêm hoặc bớt hiệp và bài để buổi tập nằm trong khoảng ±10% số phút người dùng chọn.

**2. Bộ luật điều chỉnh lưu trong JSON**

| Luật | Khi nào | Kết quả |
|---|---|---|
| R1 Lên trình độ | Tập đủ buổi, hoàn thành ≥ 90%, ít thấy khó, đã tăng ≥ 2 bậc | Lên trình độ, sinh lại bài |
| R2 Quá khó | ≥ 50% buổi thấy Khó, 2 tuần liên tiếp | Giảm 10% số lần, nghỉ thêm 10 giây |
| R3 Ít tập | Tập dưới 50% số buổi | Rút ngắn buổi 10 phút |
| R4 Hoàn thành thấp | Hoàn thành < 60%, 2 tuần liên tiếp | Giảm 15% số lần |
| R5 Tăng cường độ | Tập ≥ 75% buổi, hoàn thành ≥ 90%, ít thấy khó | Tăng 10% số lần, bớt 5 giây nghỉ |
| R6 Theo dõi | Tuần chưa tốt đầu tiên | Giữ nguyên, theo dõi thêm 1 tuần |
| R7 Giữ nguyên | Còn lại | Không đổi |

Luật chỉ giảm độ khó khi **2 tuần liên tiếp** chưa tốt, tránh phản ứng quá nhanh với một tuần bất thường. Đổi ngưỡng chỉ cần sửa `rules.json`, không sửa code.

**3. Logic tuần: tập trước, tập bù, tập thêm**

Mỗi buổi được phân loại theo ngày tập thật so với lịch. Mỗi buổi trong lịch chỉ tính một lần (lần tốt nhất), nên tập lặp không làm sai số liệu. Streak chỉ tăng khi tập **đúng ngày**. Đổi mục tiêu giữa tuần vẫn giữ các buổi đã tập.

**4. Tỉ lệ hoàn thành tính theo hiệp**

Hoàn thành = số hiệp đã làm / tổng số hiệp. Bài tính theo giây chỉ được tính khi hết giờ, bỏ qua hoặc dừng sớm thì hiệp không được tính.

**5. Nhúng video YouTube**

Thư viện `android-youtube-player` bị YouTube chặn (lỗi 152/153). Nhóm tự viết thành phần WebView gửi kèm header `Referer`, tự dừng video khi rời màn hình, có nút dự phòng **Mở trên YouTube**.

**6. Kiểm thử tự động**

25 test (Jest) cho bộ sinh chương trình, bộ luật và logic tuần, streak.

## Kiến trúc hệ thống

```mermaid
flowchart LR
    A["App Android<br/>Kotlin + Jetpack Compose<br/>(MVVM)"] -- "HTTPS / JSON<br/>JWT" --> B["REST API<br/>Node.js + Express<br/>(Render)"]
    B -- "Mongoose" --> C[("MongoDB Atlas<br/>users · exercises<br/>userprograms · sessions")]
    A -. "nhúng video" .-> D["YouTube"]
    B --- E["Bộ sinh chương trình<br/>Bộ luật điều chỉnh (rules.json)<br/>Logic tuần và streak"]
```

- **App** chỉ hiển thị và gửi dữ liệu. Toàn bộ logic nghiệp vụ nằm ở backend nên dễ kiểm thử và sửa.
- **App không kết nối thẳng database.** Mật khẩu Atlas chỉ nằm ở backend.
- Streak, buổi bỏ lỡ, "Tuần này" không lưu sẵn mà tính lại từ lịch sử buổi tập mỗi lần gọi API.

## Công nghệ sử dụng

| Phần | Công nghệ |
|---|---|
| App Android | Kotlin 2.0, Jetpack Compose (Material 3), Navigation Compose, ViewModel + StateFlow, Retrofit + OkHttp, Kotlinx Serialization, DataStore, Coil (ảnh, GIF), WebView |
| Backend | Node.js 22, Express, Mongoose, JSON Web Token, bcryptjs, Jest |
| Cơ sở dữ liệu | MongoDB Atlas |
| Triển khai | Render (backend), GitHub |

## Cấu trúc thư mục

```
FitHome/
├── android/                    App Android
│   └── app/src/main/java/vn/fithome/app/
│       ├── data/               Model, Retrofit API, Repository, lưu token
│       └── ui/                 auth, onboarding, home, program, library,
│                               workout, progress, profile, common, theme
├── backend/                    REST API
│   ├── src/
│   │   ├── data/               exercises.json, rules.json, templates.js
│   │   ├── models/             User, Exercise, UserProgram, Session
│   │   ├── routes/             auth, me, exercises, programs, sessions, progress
│   │   └── services/           programGenerator, rulesEngine, weekService, ...
│   └── test/                   Test Jest
├── docs/
│   ├── HUONG_DAN.md            Hướng dẫn chạy, deploy, xử lý lỗi
│   └── screenshots/
└── render.yaml                 Cấu hình deploy Render
```

## Chạy thử

### Cách nhanh: cài APK

1. Tải file `app-debug.apk` ở mục [**Releases**](https://github.com/brokenb1ad3/FitHome/releases) về điện thoại Android (8.0 trở lên).
2. Cho phép cài từ nguồn không xác định rồi cài.
3. Đăng nhập tài khoản demo:

   | Email | Mật khẩu |
   |---|---|
   | `bb1ad3@fithome.vn` | `123456` |

   Hoặc tự đăng ký tài khoản mới để thử luồng thiết lập hồ sơ.

> Backend chạy trên gói miễn phí của Render. Lần mở đầu tiên sau một thời gian không dùng có thể mất **30–50 giây** để server khởi động.

### Tự build

Yêu cầu: Node.js 20+, Android Studio, tài khoản MongoDB Atlas.

```bash
# Backend
cd backend
npm install
cp .env.example .env      # điền MONGODB_URI và JWT_SECRET
npm run seed              # nạp 67 bài tập và tài khoản demo
npm run dev               # http://localhost:3000/api/health
npm test                  # chạy 25 test
```

App: mở thư mục `android` bằng Android Studio. Địa chỉ backend đặt trong `android/gradle.properties` (`FITHOME_API_URL`). Bỏ trống thì app trên máy ảo gọi backend ở máy tính qua `10.0.2.2:3000`.

Hướng dẫn đầy đủ (deploy Render, lệnh dữ liệu, xử lý lỗi): [docs/HUONG_DAN.md](docs/HUONG_DAN.md).

## API chính

Mọi API trừ đăng ký, đăng nhập cần header `Authorization: Bearer <token>`.

| Method | Đường dẫn | Mô tả |
|---|---|---|
| POST | `/api/auth/register`, `/api/auth/login` | Đăng ký, đăng nhập |
| GET, PUT | `/api/me`, `/api/me/profile` | Thông tin và hồ sơ người dùng |
| GET | `/api/exercises`, `/api/exercises/:code` | Thư viện và chi tiết bài tập |
| GET | `/api/programs/current` | Chương trình, buổi tiếp theo, buổi bỏ lỡ |
| GET | `/api/programs/adjustments` | Lịch sử điều chỉnh |
| POST | `/api/sessions`, `/api/sessions/single` | Lưu buổi tập, buổi tập lẻ |
| GET | `/api/sessions` | Lịch sử buổi tập |
| GET | `/api/progress/summary` | Thống kê, streak, biểu đồ |

Danh sách đầy đủ: [docs/HUONG_DAN.md](docs/HUONG_DAN.md#7-api).

## Hướng phát triển

- Tự đổi sang **biến thể khó hơn** của bài tập khi người dùng đã thành thạo.
- Cơ chế **"chào mừng quay lại"** sau thời gian dài không tập: bắt đầu nhẹ rồi tăng dần.
- **Thông báo nhắc tập** theo lịch.
- Đồng bộ với **Health Connect** và thiết bị đeo (nhịp tim, bước chân).
- Dùng **học máy** để điều chỉnh khi đã có đủ dữ liệu người dùng.
- Chế độ tối, hỗ trợ tiếng Anh cho toàn bộ giao diện.

## Nguồn dữ liệu

- Bài tập, ảnh minh họa và hướng dẫn tiếng Anh: [free-exercise-db](https://github.com/yuhonas/free-exercise-db) (public domain).
- Ảnh động một số bài: ExerciseDB.
- Video hướng dẫn: YouTube (nhúng qua trình phát chính thức).
- Tên và hướng dẫn tiếng Việt do nhóm biên soạn.

Dự án phục vụ mục đích học tập trong môn *Phát triển ứng dụng cho các thiết bị di động*.
