package quanlysinhvien.model;

/** Lớp sinh hoạt (bảng tblLop). */
public class Lop {
    private String maLop;
    private String tenLop;
    private String nienKhoa;
    private String maKhoa;
    private int siSo;          // chỉ dùng khi hiển thị, không lưu trong bảng

    public Lop(String maLop, String tenLop, String nienKhoa, String maKhoa) {
        this.maLop = maLop;
        this.tenLop = tenLop;
        this.nienKhoa = nienKhoa;
        this.maKhoa = maKhoa;
    }

    public String getMaLop() { return maLop; }
    public String getTenLop() { return tenLop; }
    public String getNienKhoa() { return nienKhoa; }
    public String getMaKhoa() { return maKhoa; }
    public int getSiSo() { return siSo; }
    public void setSiSo(int siSo) { this.siSo = siSo; }

    @Override
    public String toString() {
        return maLop + " - " + tenLop;
    }
}
