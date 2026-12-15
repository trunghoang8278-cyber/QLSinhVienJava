package quanlysinhvien.view;

import quanlysinhvien.dao.NguoiDungDAO;
import quanlysinhvien.model.NguoiDung;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.util.Arrays;

/** Hộp thoại đổi mật khẩu cho người dùng đang đăng nhập. */
public class DoiMatKhauDialog extends JDialog {

    private final JPasswordField txtCu = new JPasswordField(18);
    private final JPasswordField txtMoi = new JPasswordField(18);
    private final JPasswordField txtNhapLai = new JPasswordField(18);
    private final NguoiDung nguoiDung;

    public DoiMatKhauDialog(Frame cha, NguoiDung nd) {
        super(cha, "Đổi mật khẩu", true);
        this.nguoiDung = nd;
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(14, 18, 14, 18));
        p.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        String[] nhan = {"Tài khoản:", "Mật khẩu hiện tại:", "Mật khẩu mới:", "Nhập lại mật khẩu mới:"};
        JComponent[] o = {new JLabel(nd.getTenDangNhap()), txtCu, txtMoi, txtNhapLai};
        for (int i = 0; i < nhan.length; i++) {
            g.gridy = i;
            g.gridx = 0;
            p.add(GiaoDien.nhan(nhan[i]), g);
            g.gridx = 1;
            o[i].setFont(i == 0 ? GiaoDien.CHU_DAM : GiaoDien.CHU);
            p.add(o[i], g);
        }
        JButton btnLuu = GiaoDien.nut("Lưu", GiaoDien.MAU_CHINH);
        JButton btnHuy = GiaoDien.nut("Hủy", new Color(0x9E9E9E));
        JPanel nut = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        nut.setBackground(Color.WHITE);
        nut.add(btnLuu);
        nut.add(btnHuy);
        g.gridy = nhan.length;
        g.gridx = 0;
        g.gridwidth = 2;
        g.anchor = GridBagConstraints.EAST;
        p.add(nut, g);
        setContentPane(p);
        pack();
        setLocationRelativeTo(cha);
        btnHuy.addActionListener(e -> dispose());
        btnLuu.addActionListener(e -> luu());
        getRootPane().setDefaultButton(btnLuu);
    }

    private void luu() {
        char[] cu = txtCu.getPassword();
        char[] moi = txtMoi.getPassword();
        char[] lai = txtNhapLai.getPassword();
        if (cu.length == 0 || moi.length == 0) {
            GiaoDien.loi(this, "Hãy nhập mật khẩu hiện tại và mật khẩu mới.");
            return;
        }
        if (moi.length < 6) {
            GiaoDien.loi(this, "Mật khẩu mới phải có ít nhất 6 ký tự.");
            return;
        }
        if (!Arrays.equals(moi, lai)) {
            GiaoDien.loi(this, "Nhập lại mật khẩu mới không khớp.");
            return;
        }
        try {
            if (new NguoiDungDAO().doiMatKhau(nguoiDung.getTenDangNhap(), new String(cu), new String(moi))) {
                GiaoDien.thongBao(this, "Đổi mật khẩu thành công.");
                dispose();
            } else {
                GiaoDien.loi(this, "Mật khẩu hiện tại không đúng.");
            }
        } catch (SQLException e) {
            GiaoDien.loiCSDL(this, e);
        }
    }
}
