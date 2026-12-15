package quanlysinhvien.model;

/** Tài khoản sử dụng phần mềm (bảng tblNguoiDung). */
public class NguoiDung {
    public static final String QUAN_TRI = "QuanTri";
    public static final String GIAO_VU = "GiaoVu";

    private String tenDangNhap;
    private String hoTen;
    private String vaiTro;

    public NguoiDung(String tenDangNhap, String hoTen, String vaiTro) {
        this.tenDangNhap = tenDangNhap;
        this.hoTen = hoTen;
        this.vaiTro = vaiTro;
    }

    public String getTenDangNhap() { return tenDangNhap; }
    public String getHoTen() { return hoTen; }
    public String getVaiTro() { return vaiTro; }

    public boolean laQuanTri() {
        return QUAN_TRI.equals(vaiTro);
    }

    public String getTenVaiTro() {
        return laQuanTri() ? "Quản trị" : "Giáo vụ";
    }
}
