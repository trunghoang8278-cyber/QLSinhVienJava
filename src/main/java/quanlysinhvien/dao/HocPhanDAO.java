package quanlysinhvien.dao;

import quanlysinhvien.database.KetNoiCSDL;
import quanlysinhvien.model.HocPhan;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy cập bảng tblHocPhan. */
public class HocPhanDAO {

    public List<HocPhan> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT fldMaHP, fldTenHP, fldSoTinChi, fldMaKhoa FROM tblHocPhan "
                + "WHERE fldMaHP LIKE ? OR fldTenHP LIKE ? OR fldMaKhoa LIKE ? ORDER BY fldMaKhoa, fldMaHP";
        List<HocPhan> ds = new ArrayList<>();
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
            for (int i = 1; i <= 3; i++) {
                ps.setString(i, k);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new HocPhan(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getString(4)));
                }
            }
        }
        return ds;
    }

    public List<HocPhan> layTatCa() throws SQLException {
        return timKiem("");
    }

    public void them(HocPhan hp) throws SQLException {
        String sql = "INSERT INTO tblHocPhan (fldMaHP, fldTenHP, fldSoTinChi, fldMaKhoa) VALUES (?, ?, ?, ?)";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hp.getMaHP());
            ps.setString(2, hp.getTenHP());
            ps.setInt(3, hp.getSoTinChi());
            ps.setString(4, hp.getMaKhoa());
            ps.executeUpdate();
        }
    }

    public boolean sua(HocPhan hp) throws SQLException {
        String sql = "UPDATE tblHocPhan SET fldTenHP = ?, fldSoTinChi = ?, fldMaKhoa = ? WHERE fldMaHP = ?";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hp.getTenHP());
            ps.setInt(2, hp.getSoTinChi());
            ps.setString(3, hp.getMaKhoa());
            ps.setString(4, hp.getMaHP());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maHP) throws SQLException {
        try (Connection c = KetNoiCSDL.moKetNoi();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tblHocPhan WHERE fldMaHP = ?")) {
            ps.setString(1, maHP);
            return ps.executeUpdate() > 0;
        }
    }
}
