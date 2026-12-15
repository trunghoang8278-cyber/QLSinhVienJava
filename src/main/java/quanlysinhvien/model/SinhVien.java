package quanlysinhvien.model;

import java.time.LocalDate;

/** Sinh viên (bảng tblSinhVien). */
public class SinhVien {
    private String maSV;
    private String hoTen;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String queQuan;
    private String soDienThoai;
    private String maLop;

    public SinhVien(String maSV, String hoTen, LocalDate ngaySinh, String gioiTinh,
                    String queQuan, String soDienThoai, String maLop) {
        this.maSV = maSV;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.gioiTinh = gioiTinh;
        this.queQuan = queQuan;
        this.soDienThoai = soDienThoai;
        this.maLop = maLop;
    }

    public String getMaSV() { return maSV; }
    public String getHoTen() { return hoTen; }
    public LocalDate getNgaySinh() { return ngaySinh; }
    public String getGioiTinh() { return gioiTinh; }
    public String getQueQuan() { return queQuan; }
    public String getSoDienThoai() { return soDienThoai; }
    public String getMaLop() { return maLop; }

    @Override
    public String toString() {
        return maSV + " - " + hoTen;
    }
}
