# Phần mềm Quản lý sinh viên (Java Swing + SQL Server)

Đồ án môn học – Trường Đại học Kinh doanh và Công nghệ Hà Nội

- Sinh viên thực hiện: **Hoàng Văn Thắng** – MSSV **3025105161** – Lớp TH30.08
- Công nghệ: Java 11+ (phát triển trên JDK 21), Java Swing, JDBC, Microsoft SQL Server

## Chức năng

| Màn hình | Chức năng |
|---|---|
| Đăng nhập | Xác thực bằng mật khẩu băm SHA-256, khóa chương trình sau 5 lần nhập sai |
| Trang chủ | Thống kê nhanh số khoa, lớp, sinh viên, học phần, lượt nhập điểm |
| Khoa | Thêm, sửa, xóa, tìm kiếm khoa (chỉ Quản trị) |
| Lớp | Thêm, sửa, xóa, tìm kiếm lớp; hiển thị sĩ số |
| Sinh viên | Thêm, sửa, xóa, tìm kiếm; lọc theo lớp |
| Học phần | Thêm, sửa, xóa, tìm kiếm học phần (chỉ Quản trị) |
| Kết quả học tập | Nhập điểm chuyên cần, giữa kỳ, cuối kỳ; tự tính điểm tổng kết, điểm chữ; lọc theo học kỳ, lớp |
| Thống kê | Điểm trung bình hệ 10 và hệ 4 theo tín chỉ, tín chỉ tích lũy, xếp loại học lực |
| Đổi mật khẩu | Đổi mật khẩu của tài khoản đang đăng nhập |

Điểm tổng kết = 10% chuyên cần + 30% giữa kỳ + 60% cuối kỳ (làm tròn 1 chữ số thập phân).
Học phần đạt khi điểm tổng kết từ 4,0.

## Cơ sở dữ liệu `QLSV_DaoTao`

6 bảng: `tblKhoa`, `tblLop`, `tblSinhVien`, `tblHocPhan`, `tblKetQua`, `tblNguoiDung`.
Script tạo bảng và dữ liệu mẫu: [`database/QLSV_DaoTao.sql`](database/QLSV_DaoTao.sql).

## Cài đặt và chạy

1. Cài SQL Server (bật xác thực SQL Server và TCP/IP cổng 1433), mở SSMS và chạy `database/QLSV_DaoTao.sql`.
2. Tạo một tài khoản SQL Server cho ứng dụng, cấp quyền đọc/ghi trên `QLSV_DaoTao`.
3. Sao chép `db.properties.example` thành `db.properties`, sửa `db.user`, `db.password`.
4. Tải `mssql-jdbc-12.8.1.jre11.jar` vào thư mục `lib/` (hoặc mở dự án bằng Maven để tự tải theo `pom.xml`).
5. Biên dịch và chạy (PowerShell, tại thư mục dự án):

```powershell
javac -encoding UTF-8 -cp "lib/*" -d out (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp "out;lib/*" quanlysinhvien.Main
```

Hoặc với Maven: `mvn compile exec:java`.

Tài khoản mẫu: `admin` / `admin@123` (Quản trị), `giaovu` / `giaovu@123` (Giáo vụ).

## Cấu trúc mã nguồn

```
src/main/java/quanlysinhvien
├── Main.java
├── database/KetNoiCSDL.java     kết nối JDBC
├── model/                       Khoa, Lop, SinhVien, HocPhan, KetQua, XepLoai, NguoiDung
├── dao/                         KhoaDAO, LopDAO, SinhVienDAO, HocPhanDAO, KetQuaDAO, NguoiDungDAO
├── util/                        KiemTra (kiểm tra dữ liệu nhập), MaHoa (SHA-256)
└── view/                        DangNhapForm, TrangChuForm, các Panel quản lý, ThongKePanel, DoiMatKhauDialog
```
