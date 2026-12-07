# FitHome – Hướng dẫn chạy, deploy và vận hành

> Tài liệu chi tiết cho nhóm phát triển. Giới thiệu dự án xem [README](../README.md).

App Android tập thể dục tại nhà. App sinh chương trình tập riêng theo hồ sơ người dùng, rồi tự điều chỉnh độ khó mỗi tuần dựa trên kết quả tập.

```
FitHome/
├── backend/      Node.js + Express + MongoDB (REST API, sinh chương trình, luật điều chỉnh)
├── android/      App Android viết bằng Kotlin + Jetpack Compose
├── render.yaml   Cấu hình deploy backend lên Render
└── chay-backend.bat   Chạy backend trên máy tính (khi phát triển)
```

**Hệ thống hiện tại**

```
App Android (điện thoại thật / máy ảo)
      │  HTTPS + JSON
      ▼
Backend trên Render: https://fithome-api.onrender.com/api/
      │  Mongoose
      ▼
MongoDB Atlas (database fithome)
```

Tài khoản có sẵn dữ liệu: **`bb1ad3@fithome.vn` / `123456`**.

## 1. Dùng app hằng ngày (điện thoại thật)

Backend chạy trên Render nên **không cần bật máy tính**. Cài app lên điện thoại một lần, sau đó chỉ cần mở app (có wifi hoặc 4G) là dùng được.

- Server miễn phí trên Render **ngủ sau 15 phút không ai dùng**. Lần mở đầu tiên sau đó app có thể **chờ 30–50 giây** để server thức dậy, các lần sau nhanh bình thường.
- Trước khi demo, mở app hoặc vào https://fithome-api.onrender.com/api/health trước 1–2 phút. Thấy `{"ok":true}` là server đã sẵn sàng.

### Cài app lên điện thoại

**Cách 1: tạo file APK rồi gửi sang điện thoại**

1. Android Studio → **☰ → Build → Generate App Bundles or APKs → Generate APKs** (bản cũ: **Build → Build APK(s)**).
2. Lấy file `android\app\build\outputs\apk\debug\app-debug.apk`, gửi sang điện thoại (Zalo, Drive, cáp...).
3. Mở file trên điện thoại, cho phép cài từ nguồn không xác định. Nếu Play Protect cảnh báo thì chọn **Vẫn cài đặt**.

**Cách 2: chạy thẳng từ Android Studio**

1. Điện thoại: **Cài đặt → Thông tin điện thoại**, bấm **Số hiệu bản tạo** 7 lần để mở Tùy chọn nhà phát triển, rồi bật **Gỡ lỗi USB**.
2. Cắm cáp, bấm **Cho phép** trên điện thoại.
3. Android Studio: chọn tên điện thoại ở ô thiết bị, bấm **Run ▶**.

Sửa code app thì build lại APK và cài đè. Tài khoản và dữ liệu không mất vì nằm trên Atlas.

## 2. Cài đặt môi trường phát triển (một lần)

| Phần mềm | Ghi chú |
|---|---|
| Node.js 20 trở lên | https://nodejs.org (bản LTS) |
| Android Studio | Bản mới nhất, lần mở đầu tự tải SDK |
| Git | Để đẩy code lên GitHub (Render lấy code từ đây) |
| Tài khoản MongoDB Atlas | Database dùng chung cho máy tính và Render |

Tạo file `backend/.env` từ `backend/.env.example`:

```
PORT=3000
MONGODB_URI=mongodb+srv://<user>:<password>@<cluster>/fithome?retryWrites=true&w=majority
JWT_SECRET=<chuoi-bi-mat>
```

> **Không đưa `.env` lên GitHub.** File `.gitignore` đã chặn sẵn. Trên Atlas, mục **Network Access** cần có `0.0.0.0/0` để cả máy tính lẫn Render kết nối được.

## 3. Backend

### 3.1. Backend trên Render (đang dùng)

- Địa chỉ: `https://fithome-api.onrender.com`, gói Free, máy chủ Singapore.
- Cấu hình nằm trong `render.yaml`: thư mục `backend`, build `npm ci --omit=dev`, chạy `npm start`, kiểm tra sức khỏe qua `/api/health`.
- Biến môi trường `MONGODB_URI` và `JWT_SECRET` nhập trên trang Render (**fithome-api → Environment**), giống giá trị trong `backend/.env`.
- Render tự deploy lại mỗi khi có code mới trên nhánh `main` của GitHub.

**Cập nhật backend sau khi sửa code:**

```bat
cd /d D:\FitHome
git add .
git commit -m "mo ta thay doi"
git push
```

Vài phút sau, xem trạng thái **Live** ở tab **Events/Logs** của fithome-api trên Render.

**Deploy lại từ đầu** (khi tạo tài khoản Render mới): Render → **New → Blueprint** → chọn repo `FitHome` → nhập `MONGODB_URI`, `JWT_SECRET` → **Deploy**.

### 3.2. Chạy backend trên máy tính (khi phát triển)

```bat
cd /d D:\FitHome\backend
npm install
npm run dev
```

Hoặc bấm đúp `chay-backend.bat`. Kiểm tra: http://localhost:3000/api/health.

Muốn app (máy ảo) gọi backend trên máy tính thay vì Render: thêm `#` vào đầu dòng `FITHOME_API_URL` trong `android/gradle.properties`, rồi **Sync** lại. Khi đó app gọi `http://10.0.2.2:3000/api/` (địa chỉ máy ảo dùng để trỏ về máy tính). Điện thoại thật không dùng được cách này.

### 3.3. Lệnh dữ liệu

Các lệnh này chạy trên máy tính nhưng ghi thẳng vào Atlas, nên **app trên điện thoại thấy ngay** (không cần deploy lại).

| Lệnh | Tác dụng |
|---|---|
| `npm run seed` | Nạp lại 67 bài tập và tạo lại tài khoản **bb1ad3** với dữ liệu mẫu: 2 tuần trước tập tốt (2 lần điều chỉnh R5), tuần này mới tập buổi Thứ 2. Chạy lại trước khi demo để dữ liệu khớp ngày hiện tại. |
| `npm run update-videos` | Cập nhật thư viện bài tập (tên, hướng dẫn, ảnh, video) từ `exercises.json` mà **không** xóa tài khoản hay lịch sử. Sau đó khởi động lại backend (trên Render: **Manual Deploy → Restart service**) vì backend lưu tạm danh sách bài. |
| `npm test` | Chạy 25 test cho sinh chương trình, luật điều chỉnh, logic tuần và streak. |

Khi khởi động, backend tự chuyển các buổi tập cũ (lưu trước khi tính hoàn thành theo hiệp) sang cách tính mới (`src/migrations.js`). Chạy lại nhiều lần không sao.

## 4. App Android trên máy ảo

1. Android Studio → **Open** → chọn `D:\FitHome\android`, chờ Gradle sync.
2. **Device Manager** → tạo máy ảo (ví dụ Pixel 6, Android 14/15).
3. Bấm **Run ▶**.

**Địa chỉ backend** đặt trong `android/gradle.properties`:

```
FITHOME_API_URL=https://fithome-api.onrender.com/api/
```

Đổi địa chỉ thì bấm **Sync Now** rồi build lại. Bỏ trống (hoặc thêm `#` ở đầu dòng) thì app dùng `http://10.0.2.2:3000/api/`. App chờ tối đa 60 giây mỗi yêu cầu để kịp lúc server Render thức dậy.

## 5. Logic chính

### 5.1. Sinh chương trình
File: `backend/src/data/templates.js`, `backend/src/services/programGenerator.js`

1. **Số buổi/tuần → ngày tập.** Ví dụ 3 buổi: T2, T4, T6. 6 buổi: T2 → T7.
2. **Mục tiêu → kiểu buổi.** Ví dụ Tăng cơ: Thân trên, Thân dưới, Toàn thân, Thân trên, Thân dưới, Bụng.
3. **Kiểu buổi → các ô bài** (khởi động, chân, đẩy, kéo, bụng, cardio, mông, giãn cơ). Mỗi ô chọn 1 bài: đúng loại ô, trình độ không vượt người dùng, có dụng cụ, không trùng trong buổi. Chọn ngẫu nhiên có trọng số: đúng trình độ +2, dùng dụng cụ +1,5, nhóm cơ tập trung +3. Có seed theo người dùng nên cùng hồ sơ ra cùng lịch.
4. **Trình độ → số hiệp và số lần**, **mục tiêu → thời gian nghỉ.**
5. **Khớp thời lượng.** Thêm hoặc bớt hiệp và bài để buổi tập nằm trong khoảng ±10% số phút đã chọn.
6. **Áp cường độ hiện tại:** hệ số số lần và thời gian nghỉ do luật điều chỉnh quyết định.

Đổi **mục tiêu hoặc trình độ** thì tạo chương trình mới, cường độ về mức chuẩn. Đổi **dụng cụ, nhóm cơ, thời gian hoặc số buổi** thì tạo lịch mới nhưng **giữ nguyên cường độ** đã đạt được.

### 5.2. Ghi nhận buổi tập
File: `backend/src/services/programService.js`, `android/.../ui/workout/WorkoutViewModel.kt`

- **Hoàn thành tính theo hiệp:** số hiệp đã làm / tổng số hiệp của buổi. Một bài chỉ tính "xong" khi làm đủ mọi hiệp.
- Bài theo số lần: bấm **Xong** để tính hiệp. Bài theo giây: hiệp chỉ được tính khi **hết giờ**.
- Nút **⏭** và **Kết thúc sớm**: bỏ hiệp đang tập, hiệp đó không được tính.
- Nút **X**: tạm dừng đồng hồ và hỏi **Lưu phần đã tập / Thoát không lưu / Tập tiếp**.
- Cuối buổi chọn cảm nhận **Dễ / Vừa sức / Khó**. Calo = MET trung bình × cân nặng × số giờ.
- **Tập lẻ:** tập 1 bài từ thư viện. Lưu vào lịch sử nhưng không tính vào chương trình tuần và luật điều chỉnh.

### 5.3. Theo dõi tuần và streak
File: `backend/src/services/weekService.js`

| Loại buổi | Ví dụ | Tính vào "Tuần này" | Tính streak |
|---|---|---|---|
| Đúng ngày | Tập buổi Thứ 3 vào Thứ 3 | ✓ | ✓ |
| Tập trước | Tập buổi Thứ 6 vào Thứ 5 | ✓ | ✗ |
| Tập bù | Tập buổi Thứ 3 vào Thứ 5 (cùng tuần) | ✓ | ✗ |
| Tập thêm | Tập lại buổi đã tập | ✗ (hiện "+x buổi tập thêm") | ✗ |

- Mỗi buổi trong lịch chỉ tính 1 lần (lần hoàn thành tốt nhất).
- **Buổi tiếp theo:** buổi hôm nay nếu chưa tập, không thì buổi gần nhất chưa tập, hết tuần thì buổi đầu tuần sau.
- **Buổi bỏ lỡ:** các ngày đã qua trong tuần mà chưa tập, có nút **Tập bù**. Sang tuần mới thì danh sách tự xóa.
- **Streak:** số ngày tập đúng lịch liên tiếp. Ngày nghỉ theo lịch không làm mất streak, hôm nay chưa tập cũng chưa mất. Streak tính liên tục qua các lần đổi chương trình.
- Đổi mục tiêu giữa tuần thì các buổi của chương trình cũ vẫn được ✓ theo thứ đã tập.

### 5.4. Luật điều chỉnh hằng tuần
File: `backend/src/data/rules.json`, `backend/src/services/rulesEngine.js`

Đủ 7 ngày kể từ lần điều chỉnh trước, backend tính chỉ số của khoảng thời gian đó:

- **Tuân thủ** = số buổi đã tập / số buổi kế hoạch.
- **Hoàn thành** = trung bình tỉ lệ hiệp đã làm.
- **Tỉ lệ Khó** = số buổi chọn Khó / số buổi đã tập.
- **Tuần chưa tốt:** ≥ 50% buổi thấy Khó (tối thiểu 2 buổi) hoặc hoàn thành < 60%. Biến `badWeeks` đếm số tuần chưa tốt liên tiếp.

Xét luật theo thứ tự, áp dụng **luật đầu tiên** thỏa mãn:

| Luật | Điều kiện | Kết quả |
|---|---|---|
| R1 Lên trình độ | Tuân thủ 100%, hoàn thành ≥ 90%, Khó < 50%, bậc ≥ 2, chưa Nâng cao | Trình độ +1, cường độ về chuẩn, sinh lại bài |
| R2 Quá khó | Khó ≥ 50% (≥ 2 buổi), 2 tuần chưa tốt liên tiếp | Số lần −10%, nghỉ +10 giây, bậc −1 |
| R3 Ít tập | Tuân thủ < 50%, buổi dài hơn 15 phút | Mỗi buổi ngắn đi 10 phút |
| R4 Hoàn thành thấp | Hoàn thành < 60%, 2 tuần chưa tốt liên tiếp | Số lần −15%, bậc −1 |
| R5 Tăng cường độ | Tuân thủ ≥ 75%, hoàn thành ≥ 90%, Khó < 50% | Số lần +10%, nghỉ −5 giây, bậc +1 |
| R6 Theo dõi | Tuần chưa tốt đầu tiên | Giữ nguyên, báo sẽ giảm nhẹ nếu tuần sau vẫn vậy |
| R7 Giữ nguyên | Còn lại | Không đổi |

Giới hạn: hệ số số lần 0,6–1,6, nghỉ 10–90 giây, bậc 0–3. Mỗi lần điều chỉnh lưu kèm mã luật, chỉ số và lời giải thích để hiện trong app. Luật nằm trong JSON nên đổi ngưỡng không cần sửa code.

Người dùng vắng lâu (ví dụ 2 tuần) thì luật chỉ chạy **1 lần** cho cả khoảng đó, với số buổi kế hoạch nhân theo số tuần.

## 6. Cơ sở dữ liệu (MongoDB Atlas, database `fithome`)

| Collection | Nội dung |
|---|---|
| `exercises` | 67 bài tập: tên Anh/Việt, nhóm cơ, ô bài, trình độ, dụng cụ, theo lần/giây, MET, link ảnh, hướng dẫn VI/EN, mã video YouTube |
| `users` | Tài khoản (mật khẩu mã hóa bcrypt), hồ sơ tập luyện, chỉ số cơ thể |
| `userprograms` | Chương trình của từng người: tham số và cường độ, lịch tuần, lịch sử điều chỉnh. Chương trình cũ được giữ lại |
| `sessions` | Các buổi đã tập: loại (chương trình/tập lẻ), ngày, thời lượng, số hiệp đã làm/tổng, tỉ lệ hoàn thành, cảm nhận, calo, chi tiết từng bài |

Streak, buổi bỏ lỡ, "Tuần này" không lưu sẵn mà tính lại từ `sessions` mỗi lần gọi API. Trên điện thoại chỉ lưu token đăng nhập (DataStore).

## 7. API

Mọi API trừ `auth` và `health` cần header `Authorization: Bearer <token>`.

| Method | Đường dẫn | Mô tả |
|---|---|---|
| GET | `/api/health` | Kiểm tra server |
| POST | `/api/auth/register` | Đăng ký |
| POST | `/api/auth/login` | Đăng nhập, trả về JWT (hạn 30 ngày) |
| GET | `/api/me` | Thông tin người dùng |
| PUT | `/api/me/profile` | Lưu hồ sơ, sửa mục tiêu, đổi tên (tạo lại chương trình nếu cần) |
| GET | `/api/exercises?q=&muscle=&level=&equipment=` | Danh sách bài tập (tìm kiếm có dấu/không dấu) |
| GET | `/api/exercises/:code` | Chi tiết bài tập |
| GET | `/api/programs/current` | Chương trình hiện tại, buổi tiếp theo, buổi bỏ lỡ (có thể kích hoạt điều chỉnh) |
| GET | `/api/programs/adjustments` | Lịch sử điều chỉnh |
| POST | `/api/programs/regenerate` | Sinh lại lịch với tham số hiện tại |
| POST | `/api/sessions` | Lưu buổi tập theo chương trình (có thể kích hoạt điều chỉnh) |
| POST | `/api/sessions/single` | Lưu buổi tập lẻ |
| GET | `/api/sessions` | Lịch sử buổi tập |
| GET | `/api/progress/summary` | Thống kê tuần, tháng, streak, biểu đồ |
| POST | `/api/debug/simulate-week` | Mô phỏng 1 tuần để thử luật (`good`, `ok`, `hard`, `skip`), không dùng trong app |

## 8. Cấu trúc app Android

```
app/src/main/java/vn/fithome/app/
├── FitHomeApp.kt    Khởi tạo Retrofit/OkHttp (gắn token, chờ 60 giây), Coil hiển thị GIF
├── data/            Model, ApiService (Retrofit), TokenStore (DataStore), Repository
└── ui/
    ├── theme/         Màu xanh nước biển #1565C0, xanh da trời #4FC3F7, cam cho streak
    ├── common/        Thành phần dùng chung: thẻ, vòng tiến độ, ô nhập, hình cơ thể,
    │                  pháo giấy, video YouTube nhúng (YouTubeVideo.kt)
    ├── navigation/    Điều hướng, thanh tab dưới, màn chờ, hiệu ứng chuyển màn hình
    ├── auth/          Đăng nhập, đăng ký (thanh độ mạnh mật khẩu)
    ├── onboarding/    5 bước thiết lập hồ sơ / sửa mục tiêu
    ├── home/          Trang chủ: buổi tiếp theo, vòng tiến độ tuần, buổi bỏ lỡ, streak
    ├── program/       Lịch tuần, hình cơ thể tô vùng cơ của từng buổi
    ├── library/       Thư viện, chi tiết bài tập, video, tập lẻ
    ├── workout/       Màn đang tập (ViewModel quản lý đồng hồ, hiệp, nghỉ), cảm nhận, kết thúc
    ├── progress/      Thống kê, biểu đồ, lịch sử
    └── profile/       Hồ sơ, BMI, thông số tập luyện, đổi tên, đăng xuất
```

Toàn bộ chữ trên giao diện nằm trong `res/values/strings.xml`.

**Video hướng dẫn:** mỗi bài có `youtubeId`. App nhúng bằng WebView tự viết, gửi kèm header `Referer` (thư viện `android-youtube-player` bị YouTube chặn với lỗi 152/153). Video lỗi thì hiện nút **Mở trên YouTube**. Nút **Tìm video khác trên YouTube** mở trang tìm kiếm.

## 9. Nguồn dữ liệu

- Bài tập, ảnh và hướng dẫn tiếng Anh: [free-exercise-db](https://github.com/yuhonas/free-exercise-db) (public domain).
- GIF của Burpee, Jumping Jack, High Knees: ExerciseDB. Hướng dẫn tiếng Anh của 4 bài tự thêm (Burpee, Jumping Jack, High Knees, Side Bridge) do nhóm viết.
- Tên và hướng dẫn tiếng Việt do nhóm biên soạn.
- Video: YouTube (đã kiểm tra cả 67 video nhúng được).

Muốn sửa bài tập hoặc video: sửa `backend/src/data/exercises.json` → `npm run update-videos` → khởi động lại backend.

## 10. Lỗi thường gặp

| Lỗi | Cách xử lý |
|---|---|
| App quay lâu khi mở lần đầu | Server Render đang thức dậy, chờ 30–50 giây. |
| App báo không kết nối được máy chủ | Kiểm tra mạng điện thoại. Mở https://fithome-api.onrender.com/api/health xem có `{"ok":true}` không. Nếu không, xem **Logs** của fithome-api trên Render. |
| Render deploy lỗi `mongodb+srv URI cannot have port number` | Giá trị `MONGODB_URI` trên Render bị sai. Copy lại đúng phần sau `MONGODB_URI=` trong `backend/.env`. |
| Không kết nối được Atlas (`IP isn't whitelisted`) | Atlas → **Network Access** → thêm `0.0.0.0/0`. |
| `querySrv ECONNREFUSED` khi chạy trên máy tính | Lỗi DNS nhà mạng. `config.js` đã đặt DNS công cộng; nếu vẫn lỗi thì đổi mạng hoặc phát 4G. |
| Đổi địa chỉ backend mà app vẫn gọi địa chỉ cũ | Sau khi sửa `gradle.properties` phải **Sync** rồi build lại và cài lại app. |
| Cài APK bị chặn | Cho phép cài từ nguồn không xác định; Play Protect cảnh báo thì chọn **Vẫn cài đặt**. |
| Dữ liệu demo bị lệch ngày (Trang chủ trống, streak 0, buổi bị rút ngắn) | Tài khoản lâu không mở nên luật R3 đã chạy. Chạy `npm run seed` trên máy tính. |
| Ảnh bài tập không hiện | Thiết bị chưa có mạng (ảnh tải trực tiếp từ GitHub/ExerciseDB). |
