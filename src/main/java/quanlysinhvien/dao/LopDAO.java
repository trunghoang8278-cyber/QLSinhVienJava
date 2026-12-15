package quanlysinhvien.dao;

import quanlysinhvien.database.KetNoiCSDL;
import quanlysinhvien.model.Lop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy cập bảng tblLop; kèm sĩ số tính từ tblSinhVien. */
public class LopDAO {

    public List<Lop> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT l.fldMaLop, l.fldTenLop, l.fldNienKhoa, l.fldMaKhoa, "
                + "(SELECT COUNT(*) FROM tblSinhVien s WHERE s.fldMaLop = l.fldMaLop) AS SiSo "
                + "FROM tblLop l "
                + "WHERE l.fldMaLop LIKE ? OR l.fldTenLop LIKE ? OR l.fldMaKhoa LIKE ? OR l.fldNienKhoa LIKE ? "
                + "ORDER BY l.fldMaLop";
        List<Lop> ds = new ArrayList<>();
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, k);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Lop l = new Lop(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4));
                    l.setSiSo(rs.getInt(5));
                    ds.add(l);
                }
            }
        }
        return ds;
    }

    public List<Lop> layTatCa() throws SQLException {
        return timKiem("");
    }

    public void them(Lop l) throws SQLException {
        String sql = "INSERT INTO tblLop (fldMaLop, fldTenLop, fldNienKhoa, fldMaKhoa) VALUES (?, ?, ?, ?)";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, l.getMaLop());
            ps.setString(2, l.getTenLop());
            ps.setString(3, l.getNienKhoa());
            ps.setString(4, l.getMaKhoa());
            ps.executeUpdate();
        }
    }

    public boolean sua(Lop l) throws SQLException {
        String sql = "UPDATE tblLop SET fldTenLop = ?, fldNienKhoa = ?, fldMaKhoa = ? WHERE fldMaLop = ?";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, l.getTenLop());
            ps.setString(2, l.getNienKhoa());
            ps.setString(3, l.getMaKhoa());
            ps.setString(4, l.getMaLop());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maLop) throws SQLException {
        try (Connection c = KetNoiCSDL.moKetNoi();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tblLop WHERE fldMaLop = ?")) {
            ps.setString(1, maLop);
            return ps.executeUpdate() > 0;
        }
    }
}
