package quanlysinhvien.model;

/** Khoa đào tạo (bảng tblKhoa). */
public class Khoa {
    private String maKhoa;
    private String tenKhoa;

    public Khoa(String maKhoa, String tenKhoa) {
        this.maKhoa = maKhoa;
        this.tenKhoa = tenKhoa;
    }

    public String getMaKhoa() { return maKhoa; }
    public String getTenKhoa() { return tenKhoa; }

    /** Hiển thị trong hộp chọn. */
    @Override
    public String toString() {
        return maKhoa + " - " + tenKhoa;
    }
}
