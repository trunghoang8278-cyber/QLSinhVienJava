package quanlysinhvien.model;

/** Học phần (bảng tblHocPhan). */
public class HocPhan {
    private String maHP;
    private String tenHP;
    private int soTinChi;
    private String maKhoa;

    public HocPhan(String maHP, String tenHP, int soTinChi, String maKhoa) {
        this.maHP = maHP;
        this.tenHP = tenHP;
        this.soTinChi = soTinChi;
        this.maKhoa = maKhoa;
    }

    public String getMaHP() { return maHP; }
    public String getTenHP() { return tenHP; }
    public int getSoTinChi() { return soTinChi; }
    public String getMaKhoa() { return maKhoa; }

    @Override
    public String toString() {
        return maHP + " - " + tenHP + " (" + soTinChi + " TC)";
    }
}
