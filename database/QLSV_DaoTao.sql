-- =============================================================
-- CƠ SỞ DỮ LIỆU: QLSV_DaoTao (Microsoft SQL Server)
-- Đề tài: Xây dựng phần mềm Quản lý sinh viên (Java Swing + JDBC)
-- Sinh viên thực hiện: Hoàng Văn Thắng - 3025105161
-- Chạy toàn bộ tệp này trong SQL Server Management Studio (SSMS)
-- =============================================================
IF DB_ID(N'QLSV_DaoTao') IS NULL
    CREATE DATABASE QLSV_DaoTao;
GO
USE QLSV_DaoTao;
GO

-- Xóa bảng cũ khi chạy lại script (xóa bảng con trước, bảng cha sau)
IF OBJECT_ID(N'tblKetQua', N'U')   IS NOT NULL DROP TABLE tblKetQua;
IF OBJECT_ID(N'tblSinhVien', N'U') IS NOT NULL DROP TABLE tblSinhVien;
IF OBJECT_ID(N'tblHocPhan', N'U')  IS NOT NULL DROP TABLE tblHocPhan;
IF OBJECT_ID(N'tblLop', N'U')      IS NOT NULL DROP TABLE tblLop;
IF OBJECT_ID(N'tblKhoa', N'U')     IS NOT NULL DROP TABLE tblKhoa;
IF OBJECT_ID(N'tblNguoiDung', N'U') IS NOT NULL DROP TABLE tblNguoiDung;
GO

-- 1. Khoa đào tạo
CREATE TABLE tblKhoa (
    fldMaKhoa   VARCHAR(10)   NOT NULL,
    fldTenKhoa  NVARCHAR(100) NOT NULL,
    CONSTRAINT PK_tblKhoa PRIMARY KEY (fldMaKhoa),
    CONSTRAINT UQ_tblKhoa_Ten UNIQUE (fldTenKhoa)
);

-- 2. Lớp sinh hoạt (thuộc một khoa)
CREATE TABLE tblLop (
    fldMaLop    VARCHAR(15)   NOT NULL,
    fldTenLop   NVARCHAR(100) NOT NULL,
    fldNienKhoa VARCHAR(9)    NOT NULL,          -- ví dụ 2025-2029
    fldMaKhoa   VARCHAR(10)   NOT NULL,
    CONSTRAINT PK_tblLop PRIMARY KEY (fldMaLop),
    CONSTRAINT CK_tblLop_NienKhoa CHECK (fldNienKhoa LIKE '[12][0-9][0-9][0-9]-[12][0-9][0-9][0-9]'),
    CONSTRAINT FK_tblLop_Khoa FOREIGN KEY (fldMaKhoa) REFERENCES tblKhoa(fldMaKhoa)
);

-- 3. Sinh viên (thuộc một lớp)
CREATE TABLE tblSinhVien (
    fldMaSV       VARCHAR(15)   NOT NULL,
    fldHoTen      NVARCHAR(100) NOT NULL,
    fldNgaySinh   DATE          NOT NULL,
    fldGioiTinh   NVARCHAR(5)   NOT NULL,
    fldQueQuan    NVARCHAR(100) NULL,
    fldSoDienThoai VARCHAR(10)  NULL,
    fldMaLop      VARCHAR(15)   NOT NULL,
    CONSTRAINT PK_tblSinhVien PRIMARY KEY (fldMaSV),
    CONSTRAINT CK_tblSinhVien_GioiTinh CHECK (fldGioiTinh IN (N'Nam', N'Nữ')),
    CONSTRAINT CK_tblSinhVien_SDT CHECK (fldSoDienThoai IS NULL OR fldSoDienThoai LIKE '0[0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9][0-9]'),
    CONSTRAINT FK_tblSinhVien_Lop FOREIGN KEY (fldMaLop) REFERENCES tblLop(fldMaLop)
);
-- Số điện thoại không trùng (cho phép để trống)
CREATE UNIQUE INDEX UQ_tblSinhVien_SDT ON tblSinhVien(fldSoDienThoai) WHERE fldSoDienThoai IS NOT NULL;

-- 4. Học phần (do một khoa phụ trách)
CREATE TABLE tblHocPhan (
    fldMaHP     VARCHAR(10)   NOT NULL,
    fldTenHP    NVARCHAR(120) NOT NULL,
    fldSoTinChi TINYINT       NOT NULL,
    fldMaKhoa   VARCHAR(10)   NOT NULL,
    CONSTRAINT PK_tblHocPhan PRIMARY KEY (fldMaHP),
    CONSTRAINT CK_tblHocPhan_TinChi CHECK (fldSoTinChi BETWEEN 1 AND 6),
    CONSTRAINT FK_tblHocPhan_Khoa FOREIGN KEY (fldMaKhoa) REFERENCES tblKhoa(fldMaKhoa)
);

-- 5. Kết quả học tập: mỗi sinh viên, mỗi học phần, mỗi học kỳ một dòng
CREATE TABLE tblKetQua (
    fldMaSV     VARCHAR(15)  NOT NULL,
    fldMaHP     VARCHAR(10)  NOT NULL,
    fldHocKy    VARCHAR(11)  NOT NULL,           -- ví dụ HK1-2025
    fldDiemCC   DECIMAL(3,1) NOT NULL,           -- chuyên cần (10%)
    fldDiemGK   DECIMAL(3,1) NOT NULL,           -- giữa kỳ (30%)
    fldDiemCK   DECIMAL(3,1) NOT NULL,           -- cuối kỳ (60%)
    CONSTRAINT PK_tblKetQua PRIMARY KEY (fldMaSV, fldMaHP, fldHocKy),
    CONSTRAINT CK_tblKetQua_HocKy CHECK (fldHocKy LIKE 'HK[123]-[12][0-9][0-9][0-9]'),
    CONSTRAINT CK_tblKetQua_CC CHECK (fldDiemCC BETWEEN 0 AND 10),
    CONSTRAINT CK_tblKetQua_GK CHECK (fldDiemGK BETWEEN 0 AND 10),
    CONSTRAINT CK_tblKetQua_CK CHECK (fldDiemCK BETWEEN 0 AND 10),
    CONSTRAINT FK_tblKetQua_SinhVien FOREIGN KEY (fldMaSV) REFERENCES tblSinhVien(fldMaSV) ON DELETE CASCADE,
    CONSTRAINT FK_tblKetQua_HocPhan FOREIGN KEY (fldMaHP) REFERENCES tblHocPhan(fldMaHP)
);

-- 6. Người dùng phần mềm
CREATE TABLE tblNguoiDung (
    fldTenDangNhap VARCHAR(30)   NOT NULL,
    fldMatKhau     CHAR(64)      NOT NULL,       -- SHA-256 dạng hex
    fldHoTen       NVARCHAR(100) NOT NULL,
    fldVaiTro      VARCHAR(10)   NOT NULL CONSTRAINT DF_tblNguoiDung_VaiTro DEFAULT 'GiaoVu',
    CONSTRAINT PK_tblNguoiDung PRIMARY KEY (fldTenDangNhap),
    CONSTRAINT CK_tblNguoiDung_VaiTro CHECK (fldVaiTro IN ('QuanTri', 'GiaoVu'))
);
GO

-- ===================== DỮ LIỆU MẪU =====================
INSERT INTO tblNguoiDung VALUES
('admin',  LOWER(CONVERT(CHAR(64), HASHBYTES('SHA2_256', 'admin@123'), 2)),  N'Quản trị hệ thống', 'QuanTri'),
('giaovu', LOWER(CONVERT(CHAR(64), HASHBYTES('SHA2_256', 'giaovu@123'), 2)), N'Nguyễn Thị Hoa',    'GiaoVu');

INSERT INTO tblKhoa VALUES
('CNTT', N'Công nghệ thông tin'),
('KT',   N'Kế toán'),
('NNA',  N'Ngôn ngữ Anh');

INSERT INTO tblLop VALUES
('TH30.05',  N'Tin học 30.05',        '2025-2029', 'CNTT'),
('TH30.06',  N'Tin học 30.06',        '2025-2029', 'CNTT'),
('KT30.02',  N'Kế toán 30.02',        '2025-2029', 'KT'),
('NNA30.01', N'Ngôn ngữ Anh 30.01',   '2025-2029', 'NNA');

INSERT INTO tblSinhVien VALUES
('SV250001', N'Đỗ Minh Khang',    '2007-02-14', N'Nam', N'Hà Nội',     '0961234501', 'TH30.05'),
('SV250002', N'Vũ Thị Lan Anh',   '2007-06-03', N'Nữ',  N'Nam Định',   '0961234502', 'TH30.05'),
('SV250003', N'Ngô Đức Mạnh',     '2007-09-21', N'Nam', N'Thái Bình',  '0961234503', 'TH30.05'),
('SV250004', N'Bùi Thu Trang',    '2007-11-08', N'Nữ',  N'Hải Phòng',  '0961234504', 'TH30.06'),
('SV250005', N'Phan Quốc Bảo',    '2007-04-30', N'Nam', N'Nghệ An',    NULL,         'TH30.06'),
('SV250006', N'Đinh Ngọc Hà',     '2007-01-17', N'Nữ',  N'Hà Nam',     '0961234506', 'KT30.02'),
('SV250007', N'Lý Thanh Tùng',    '2007-08-25', N'Nam', N'Bắc Ninh',   '0961234507', 'KT30.02'),
('SV250008', N'Trịnh Mai Phương', '2007-12-12', N'Nữ',  N'Thanh Hóa',  '0961234508', 'NNA30.01');

INSERT INTO tblHocPhan VALUES
('JAVA', N'Lập trình Java',           3, 'CNTT'),
('CSDL', N'Cơ sở dữ liệu',            3, 'CNTT'),
('MMT',  N'Mạng máy tính',            3, 'CNTT'),
('TRR',  N'Toán rời rạc',             2, 'CNTT'),
('NLKT', N'Nguyên lý kế toán',        3, 'KT'),
('KTVM', N'Kinh tế vi mô',            2, 'KT'),
('NGHE', N'Kỹ năng nghe tiếng Anh',   2, 'NNA');

INSERT INTO tblKetQua VALUES
('SV250001', 'JAVA', 'HK1-2025', 10.0, 9.0, 9.0),
('SV250001', 'CSDL', 'HK1-2025',  9.0, 8.5, 8.0),
('SV250001', 'TRR',  'HK1-2025', 10.0, 8.0, 9.5),
('SV250002', 'JAVA', 'HK1-2025',  8.0, 7.0, 6.5),
('SV250002', 'CSDL', 'HK1-2025',  9.0, 7.5, 7.0),
('SV250003', 'JAVA', 'HK1-2025',  6.0, 4.0, 3.0),
('SV250003', 'TRR',  'HK1-2025',  8.0, 6.0, 5.5),
('SV250004', 'JAVA', 'HK1-2025', 10.0, 8.5, 8.5),
('SV250004', 'MMT',  'HK1-2025',  9.0, 8.0, 7.5),
('SV250006', 'NLKT', 'HK1-2025', 10.0, 7.0, 8.0),
('SV250006', 'KTVM', 'HK1-2025',  9.0, 6.5, 6.0),
('SV250007', 'NLKT', 'HK1-2025',  7.0, 5.0, 4.5),
('SV250008', 'NGHE', 'HK1-2025', 10.0, 9.5, 9.0);
GO
