package quanlysinhvien.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Kết quả học tập của một sinh viên ở một học phần trong một học kỳ (bảng tblKetQua).
 * Điểm tổng kết = 10% chuyên cần + 30% giữa kỳ + 60% cuối kỳ, làm tròn 1 chữ số thập phân.
 */
public class KetQua {
    private String maSV;
    private String hoTen;      // lấy từ tblSinhVien khi hiển thị
    private String maHP;
    private String tenHP;      // lấy từ tblHocPhan khi hiển thị
    private int soTinChi;      // lấy từ tblHocPhan khi hiển thị
    private String hocKy;
    private BigDecimal diemCC;
    private BigDecimal diemGK;
    private BigDecimal diemCK;

    public KetQua(String maSV, String maHP, String hocKy,
                  BigDecimal diemCC, BigDecimal diemGK, BigDecimal diemCK) {
        this.maSV = maSV;
        this.maHP = maHP;
        this.hocKy = hocKy;
        this.diemCC = diemCC;
        this.diemGK = diemGK;
        this.diemCK = diemCK;
    }

    public void setThongTinHienThi(String hoTen, String tenHP, int soTinChi) {
        this.hoTen = hoTen;
        this.tenHP = tenHP;
        this.soTinChi = soTinChi;
    }

    /** Điểm tổng kết hệ 10. */
    public BigDecimal getDiemTongKet() {
        return diemCC.multiply(new BigDecimal("0.1"))
                .add(diemGK.multiply(new BigDecimal("0.3")))
                .add(diemCK.multiply(new BigDecimal("0.6")))
                .setScale(1, RoundingMode.HALF_UP);
    }

    public String getDiemChu() {
        return XepLoai.diemChu(getDiemTongKet());
    }

    public double getDiemHe4() {
        return XepLoai.diemHe4(getDiemTongKet());
    }

    /** Học phần đạt khi điểm tổng kết từ 4,0 trở lên. */
    public boolean isDat() {
        return getDiemTongKet().compareTo(new BigDecimal("4.0")) >= 0;
    }

    public String getMaSV() { return maSV; }
    public String getHoTen() { return hoTen; }
    public String getMaHP() { return maHP; }
    public String getTenHP() { return tenHP; }
    public int getSoTinChi() { return soTinChi; }
    public String getHocKy() { return hocKy; }
    public BigDecimal getDiemCC() { return diemCC; }
    public BigDecimal getDiemGK() { return diemGK; }
    public BigDecimal getDiemCK() { return diemCK; }
}
