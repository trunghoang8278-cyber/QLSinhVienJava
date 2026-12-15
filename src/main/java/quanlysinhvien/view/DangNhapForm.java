package quanlysinhvien.view;

import quanlysinhvien.dao.NguoiDungDAO;
import quanlysinhvien.model.NguoiDung;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;

/** Cửa sổ đăng nhập. Sai quá 5 lần thì chương trình tự đóng. */
public class DangNhapForm extends JFrame {

    private static final int SO_LAN_TOI_DA = 5;

    private final JTextField txtTenDangNhap = GiaoDien.o(20);
    private final JPasswordField txtMatKhau = new JPasswordField(20);
    private final JCheckBox chkHienMatKhau = new JCheckBox("Hiện mật khẩu");
    private int soLanSai = 0;

    public DangNhapForm() {
        setTitle("Đăng nhập - Quản lý sinh viên");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel dau = new JPanel(new GridLayout(2, 1));
        dau.setBackground(GiaoDien.MAU_CHINH);
        dau.setBorder(new EmptyBorder(18, 20, 18, 20));
        JLabel l1 = new JLabel("QUẢN LÝ SINH VIÊN", SwingConstants.CENTER);
        l1.setFont(new Font("Segoe UI", Font.BOLD, 22));
        l1.setForeground(Color.WHITE);
        JLabel l2 = new JLabel("Đăng nhập hệ thống", SwingConstants.CENTER);
        l2.setFont(GiaoDien.CHU);
        l2.setForeground(new Color(0xBBDEFB));
        dau.add(l1);
        dau.add(l2);

        JPanel than = new JPanel(new GridBagLayout());
        than.setBackground(Color.WHITE);
        than.setBorder(new EmptyBorder(16, 28, 10, 28));
        txtMatKhau.setFont(GiaoDien.CHU);
        chkHienMatKhau.setFont(GiaoDien.CHU);
        chkHienMatKhau.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 0, 5, 0);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.weightx = 1;
        g.gridy = 0;
        than.add(GiaoDien.nhan("Tên đăng nhập"), g);
        g.gridy = 1;
        than.add(txtTenDangNhap, g);
        g.gridy = 2;
        than.add(GiaoDien.nhan("Mật khẩu"), g);
        g.gridy = 3;
        than.add(txtMatKhau, g);
        g.gridy = 4;
        than.add(chkHienMatKhau, g);

        JButton btnDangNhap = GiaoDien.nut("Đăng nhập", GiaoDien.MAU_CHINH);
        JButton btnThoat = GiaoDien.nut("Thoát", new Color(0x9E9E9E));
        JPanel nut = new JPanel(new GridLayout(1, 2, 10, 0));
        nut.setBackground(Color.WHITE);
        nut.add(btnDangNhap);
        nut.add(btnThoat);
        g.gridy = 5;
        g.insets = new Insets(12, 0, 6, 0);
        than.add(nut, g);

        JPanel goc = new JPanel(new BorderLayout());
        goc.add(dau, BorderLayout.NORTH);
        goc.add(than, BorderLayout.CENTER);
        setContentPane(goc);
        pack();
        setSize(380, getHeight());
        setLocationRelativeTo(null);

        char an = txtMatKhau.getEchoChar();
        chkHienMatKhau.addActionListener(e -> txtMatKhau.setEchoChar(chkHienMatKhau.isSelected() ? (char) 0 : an));
        btnDangNhap.addActionListener(e -> dangNhap());
        txtMatKhau.addActionListener(e -> dangNhap());
        txtTenDangNhap.addActionListener(e -> txtMatKhau.requestFocus());
        btnThoat.addActionListener(e -> System.exit(0));
        getRootPane().setDefaultButton(btnDangNhap);
    }

    private void dangNhap() {
        String ten = txtTenDangNhap.getText().trim();
        String mk = new String(txtMatKhau.getPassword());
        if (ten.isEmpty() || mk.isEmpty()) {
            GiaoDien.loi(this, "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
            return;
        }
        try {
            NguoiDung nd = new NguoiDungDAO().dangNhap(ten, mk);
            if (nd == null) {
                soLanSai++;
                if (soLanSai >= SO_LAN_TOI_DA) {
                    GiaoDien.loi(this, "Bạn đã nhập sai " + SO_LAN_TOI_DA + " lần. Chương trình sẽ đóng.");
                    System.exit(0);
                }
                GiaoDien.loi(this, "Sai tên đăng nhập hoặc mật khẩu. Còn "
                        + (SO_LAN_TOI_DA - soLanSai) + " lần thử.");
                txtMatKhau.setText("");
                txtMatKhau.requestFocus();
                return;
            }
            dispose();
            new TrangChuForm(nd).setVisible(true);
        } catch (SQLException ex) {
            GiaoDien.loiCSDL(this, ex);
        }
    }
}
