package quanlysinhvien.dao;

import quanlysinhvien.database.KetNoiCSDL;
import quanlysinhvien.model.Khoa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Truy cập bảng tblKhoa. */
public class KhoaDAO {

    /** Lấy danh sách khoa; tuKhoa rỗng thì lấy tất cả. */
    public List<Khoa> timKiem(String tuKhoa) throws SQLException {
        String sql = "SELECT fldMaKhoa, fldTenKhoa FROM tblKhoa "
                + "WHERE fldMaKhoa LIKE ? OR fldTenKhoa LIKE ? ORDER BY fldMaKhoa";
        List<Khoa> ds = new ArrayList<>();
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            String k = "%" + (tuKhoa == null ? "" : tuKhoa.trim()) + "%";
            ps.setString(1, k);
            ps.setString(2, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Khoa(rs.getString(1), rs.getString(2)));
                }
            }
        }
        return ds;
    }

    public List<Khoa> layTatCa() throws SQLException {
        return timKiem("");
    }

    public void them(Khoa k) throws SQLException {
        String sql = "INSERT INTO tblKhoa (fldMaKhoa, fldTenKhoa) VALUES (?, ?)";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getMaKhoa());
            ps.setString(2, k.getTenKhoa());
            ps.executeUpdate();
        }
    }

    public boolean sua(Khoa k) throws SQLException {
        String sql = "UPDATE tblKhoa SET fldTenKhoa = ? WHERE fldMaKhoa = ?";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getTenKhoa());
            ps.setString(2, k.getMaKhoa());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maKhoa) throws SQLException {
        try (Connection c = KetNoiCSDL.moKetNoi();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tblKhoa WHERE fldMaKhoa = ?")) {
            ps.setString(1, maKhoa);
            return ps.executeUpdate() > 0;
        }
    }
}
