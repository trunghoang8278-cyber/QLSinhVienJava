package quanlysinhvien.dao;

import quanlysinhvien.database.KetNoiCSDL;
import quanlysinhvien.model.NguoiDung;
import quanlysinhvien.util.MaHoa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Xác thực đăng nhập và đổi mật khẩu (bảng tblNguoiDung). */
public class NguoiDungDAO {

    /** Trả về người dùng nếu tên đăng nhập và mật khẩu đúng, ngược lại trả về null. */
    public NguoiDung dangNhap(String tenDangNhap, String matKhau) throws SQLException {
        String sql = "SELECT fldTenDangNhap, fldHoTen, fldVaiTro FROM tblNguoiDung "
                + "WHERE fldTenDangNhap = ? AND fldMatKhau = ?";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            ps.setString(2, MaHoa.sha256(matKhau));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new NguoiDung(rs.getString(1), rs.getString(2), rs.getString(3));
                }
            }
        }
        return null;
    }

    /** Đổi mật khẩu; trả về false nếu mật khẩu cũ không đúng. */
    public boolean doiMatKhau(String tenDangNhap, String matKhauCu, String matKhauMoi) throws SQLException {
        String sql = "UPDATE tblNguoiDung SET fldMatKhau = ? WHERE fldTenDangNhap = ? AND fldMatKhau = ?";
        try (Connection c = KetNoiCSDL.moKetNoi(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, MaHoa.sha256(matKhauMoi));
            ps.setString(2, tenDangNhap);
            ps.setString(3, MaHoa.sha256(matKhauCu));
            return ps.executeUpdate() > 0;
        }
    }
}
