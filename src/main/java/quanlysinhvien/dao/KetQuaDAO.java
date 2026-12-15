package quanlysinhvien.dao;

import quanlysinhvien.database.KetNoiCSDL;
import quanlysinhvien.model.KetQua;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy cập bảng tblKetQua, kết hợp tblSinhVien và tblHocPhan để hiển thị tên. */
public class KetQuaDAO {

    /**
     * Tìm kết quả theo từ khóa (mã/tên sinh viên, mã/tên học phần) và lọc theo học kỳ, lớp.
     * hocKy hoặc maLop = null nghĩa là không lọc.
     */
    public List<KetQua> timKiem(String tuKhoa, String hocKy, String maLop) throws SQLException {
        String sql = "SELECT k.fldMaSV, s.fldHoTen, k.fldMaHP, h.fldTenHP, h.fldSoTinChi, k.fldHocKy, "
                + "k.fldDiemCC, k.fldDiemGK, k.fldDiemCK "
                + "FROM tblKetQua k "
                + "JOIN tblSinhVien s ON s.fldMaSV = k.fldMaSV "
                + "JOIN tblHocPhan h ON h.fldMaHP = k.fldMaHP "
                + "WHERE (k.fldMaSV LIKE ? OR s.fldHoTen LIKE ? OR k.fldMaHP LIKE ? OR h.fldTenHP LIKE ?) "
                + "AND (? IS NULL OR k.fldHocKy = ?) AND (? IS NULL OR s.fldMaLop = ?) "
                + "ORDER BY k.fldHocKy, k.fldMaSV, k.fldMaHP";
        List<KetQua> ds = new ArrayList<>();
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, k);
            }
            ps.setString(5, hocKy);
            ps.setString(6, hocKy);
            ps.setString(7, maLop);
            ps.setString(8, maLop);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    KetQua kq = new KetQua(rs.getString(1), rs.getString(3), rs.getString(6),
                            rs.getBigDecimal(7), rs.getBigDecimal(8), rs.getBigDecimal(9));
                    kq.setThongTinHienThi(rs.getString(2), rs.getString(4), rs.getInt(5));
                    ds.add(kq);
                }
            }
        }
        return ds;
    }

    public List<KetQua> layTatCa() throws SQLException {
        return timKiem("", null, null);
    }

    /** Danh sách học kỳ đã có điểm, mới nhất trước. */
    public List<String> layDanhSachHocKy() throws SQLException {
        List<String> ds = new ArrayList<>();
        String sql = "SELECT DISTINCT fldHocKy, RIGHT(fldHocKy, 4) AS Nam FROM tblKetQua ORDER BY Nam DESC, fldHocKy DESC";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(rs.getString(1));
            }
        }
        return ds;
    }

    public void them(KetQua kq) throws SQLException {
        String sql = "INSERT INTO tblKetQua (fldMaSV, fldMaHP, fldHocKy, fldDiemCC, fldDiemGK, fldDiemCK) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kq.getMaSV());
            ps.setString(2, kq.getMaHP());
            ps.setString(3, kq.getHocKy());
            ps.setBigDecimal(4, kq.getDiemCC());
            ps.setBigDecimal(5, kq.getDiemGK());
            ps.setBigDecimal(6, kq.getDiemCK());
            ps.executeUpdate();
        }
    }

    public boolean sua(KetQua kq) throws SQLException {
        String sql = "UPDATE tblKetQua SET fldDiemCC = ?, fldDiemGK = ?, fldDiemCK = ? "
                + "WHERE fldMaSV = ? AND fldMaHP = ? AND fldHocKy = ?";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setBigDecimal(1, kq.getDiemCC());
            ps.setBigDecimal(2, kq.getDiemGK());
            ps.setBigDecimal(3, kq.getDiemCK());
            ps.setString(4, kq.getMaSV());
            ps.setString(5, kq.getMaHP());
            ps.setString(6, kq.getHocKy());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maSV, String maHP, String hocKy) throws SQLException {
        String sql = "DELETE FROM tblKetQua WHERE fldMaSV = ? AND fldMaHP = ? AND fldHocKy = ?";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maSV);
            ps.setString(2, maHP);
            ps.setString(3, hocKy);
            return ps.executeUpdate() > 0;
        }
    }
}
