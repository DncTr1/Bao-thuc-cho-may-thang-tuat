# Dậy Đi

Báo thức Android: đúng giờ thì bật full-screen đè lên màn khóa, chuông to dần, rung,
đọc to một câu của cổ nhân, và chỉ tắt được khi giải đúng 3 phép tính liên tiếp.

## Cách 1: không cần máy tính (GitHub Actions)
1. Tạo repo mới trên GitHub, upload toàn bộ thư mục này (nhớ cả thư mục .github).
2. Vào tab Actions, chờ workflow "Build APK" chạy xong (khoảng 3-5 phút).
3. Mở lần chạy đó, tải artifact "DayDi-apk", giải nén ra file app-debug.apk.
4. Chép vào điện thoại, mở file để cài (cho phép cài từ nguồn không rõ).

## Cách 2: Android Studio
Mở thư mục này, để Studio sync. Nếu nó đòi Gradle wrapper, chạy `gradle wrapper --gradle-version 8.7`
một lần trong thư mục gốc. Cắm điện thoại, bấm Run.

## Sau khi cài
- Mở app, chọn giờ, bấm "Lưu và bật báo thức", cấp quyền thông báo và quyền full-screen khi được hỏi.
- Bấm "Thử bị mắng ngay" để thử.
- Máy hay giết app nền (Xiaomi, Oppo, Samsung...): vào Cài đặt, Pin, cho app "Dậy Đi" chạy không hạn chế.
