package quanlysinhvien.dao;

import quanlysinhvien.database.KetNoiCSDL;
import quanlysinhvien.model.SinhVien;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Truy cập bảng tblSinhVien. */
public class SinhVienDAO {

    private static final String COT = "fldMaSV, fldHoTen, fldNgaySinh, fldGioiTinh, fldQueQuan, fldSoDienThoai, fldMaLop";

    /**
     * Tìm sinh viên theo từ khóa (mã, họ tên, quê quán, số điện thoại) và lọc theo lớp.
     * maLop = null nghĩa là tất cả các lớp.
     */
    public List<SinhVien> timKiem(String tuKhoa, String maLop) throws SQLException {
        String sql = "SELECT " + COT + " FROM tblSinhVien "
                + "WHERE (fldMaSV LIKE ? OR fldHoTen LIKE ? OR fldQueQuan LIKE ? OR fldSoDienThoai LIKE ?) "
                + "AND (? IS NULL OR fldMaLop = ?) ORDER BY fldMaLop, fldMaSV";
        List<SinhVien> ds = new ArrayList<>();
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, k);
            }
            ps.setString(5, maLop);
            ps.setString(6, maLop);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(docDong(rs));
                }
            }
        }
        return ds;
    }

    public List<SinhVien> layTatCa() throws SQLException {
        return timKiem("", null);
    }

    public int demSinhVien() throws SQLException {
        try (Connection c = KetNoiCSDL.moKetNoi();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM tblSinhVien");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    public void them(SinhVien sv) throws SQLException {
        String sql = "INSERT INTO tblSinhVien (" + COT + ") VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sv.getMaSV());
            ganThamSo(ps, sv, 2);
            ps.executeUpdate();
        }
    }

    public boolean sua(SinhVien sv) throws SQLException {
        String sql = "UPDATE tblSinhVien SET fldHoTen = ?, fldNgaySinh = ?, fldGioiTinh = ?, "
                + "fldQueQuan = ?, fldSoDienThoai = ?, fldMaLop = ? WHERE fldMaSV = ?";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ganThamSo(ps, sv, 1);
            ps.setString(7, sv.getMaSV());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maSV) throws SQLException {
        try (Connection c = KetNoiCSDL.moKetNoi();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tblSinhVien WHERE fldMaSV = ?")) {
            ps.setString(1, maSV);
            return ps.executeUpdate() > 0;
        }
    }

    /** Gán 6 tham số từ họ tên đến mã lớp, bắt đầu ở vị trí i. */
    private void ganThamSo(PreparedStatement ps, SinhVien sv, int i) throws SQLException {
        ps.setString(i, sv.getHoTen());
        ps.setDate(i + 1, Date.valueOf(sv.getNgaySinh()));
        ps.setString(i + 2, sv.getGioiTinh());
        ganChuoiCoTheRong(ps, i + 3, sv.getQueQuan());
        ganChuoiCoTheRong(ps, i + 4, sv.getSoDienThoai());
        ps.setString(i + 5, sv.getMaLop());
    }

    private void ganChuoiCoTheRong(PreparedStatement ps, int i, String s) throws SQLException {
        if (s == null || s.trim().isEmpty()) {
            ps.setNull(i, Types.NVARCHAR);
        } else {
            ps.setString(i, s.trim());
        }
    }

    private SinhVien docDong(ResultSet rs) throws SQLException {
        return new SinhVien(rs.getString(1), rs.getString(2), rs.getDate(3).toLocalDate(),
                rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7));
    }
}
