package quanlysinhvien.view;

import quanlysinhvien.database.KetNoiCSDL;
import quanlysinhvien.model.NguoiDung;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Trang tổng quan: lời chào và số lượng khoa, lớp, sinh viên, học phần, kết quả. */
public class TongQuanPanel extends JPanel {

    private static final String[] TEN = {"Khoa", "Lớp", "Sinh viên", "Học phần", "Lượt nhập điểm"};
    private static final String[] BANG = {"tblKhoa", "tblLop", "tblSinhVien", "tblHocPhan", "tblKetQua"};
    private static final Color[] MAU = {new Color(0x6A1B9A), new Color(0x00838F), new Color(0x1565C0),
            new Color(0x2E7D32), new Color(0xEF6C00)};

    private final JLabel[] so = new JLabel[TEN.length];

    public TongQuanPanel(NguoiDung nd) {
        setLayout(new BorderLayout(0, 24));
        setBackground(GiaoDien.MAU_NEN);
        setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel chao = new JPanel(new GridLayout(3, 1, 0, 6));
        chao.setOpaque(false);
        JLabel l1 = new JLabel("CHÀO MỪNG ĐẾN VỚI PHẦN MỀM QUẢN LÝ SINH VIÊN", SwingConstants.CENTER);
        l1.setFont(new Font("Segoe UI", Font.BOLD, 22));
        l1.setForeground(GiaoDien.MAU_CHINH);
        JLabel l2 = new JLabel("Người dùng: " + nd.getHoTen() + "  |  Vai trò: " + nd.getTenVaiTro(),
                SwingConstants.CENTER);
        l2.setFont(GiaoDien.CHU);
        JLabel l3 = new JLabel("Chọn chức năng ở thanh bên trái để bắt đầu làm việc.", SwingConstants.CENTER);
        l3.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        chao.add(l1);
        chao.add(l2);
        chao.add(l3);

        JPanel the = new JPanel(new GridLayout(1, TEN.length, 16, 0));
        the.setOpaque(false);
        for (int i = 0; i < TEN.length; i++) {
            JPanel o = new JPanel(new BorderLayout());
            o.setBackground(Color.WHITE);
            o.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(5, 0, 0, 0, MAU[i]), new EmptyBorder(14, 14, 14, 14)));
            JLabel ten = new JLabel(TEN[i], SwingConstants.CENTER);
            ten.setFont(GiaoDien.CHU_DAM);
            so[i] = new JLabel("0", SwingConstants.CENTER);
            so[i].setFont(new Font("Segoe UI", Font.BOLD, 34));
            so[i].setForeground(MAU[i]);
            o.add(so[i], BorderLayout.CENTER);
            o.add(ten, BorderLayout.SOUTH);
            the.add(o);
        }
        JPanel giua = new JPanel(new BorderLayout());
        giua.setOpaque(false);
        giua.add(the, BorderLayout.NORTH);

        add(chao, BorderLayout.NORTH);
        add(giua, BorderLayout.CENTER);
    }

    public void khiHienThi() {
        try (Connection c = KetNoiCSDL.moKetNoi()) {
            for (int i = 0; i < BANG.length; i++) {
                try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM " + BANG[i]);
                     ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    so[i].setText(String.valueOf(rs.getInt(1)));
                }
            }
        } catch (SQLException e) {
            GiaoDien.loiCSDL(this, e);
        }
    }
}
