package quanlysinhvien.view;

import quanlysinhvien.model.NguoiDung;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Cửa sổ chính: thanh tiêu đề phía trên, thanh chức năng bên trái và vùng nội dung
 * dùng CardLayout để chuyển giữa các màn hình. Tài khoản Giáo vụ không thấy
 * chức năng quản lý khoa và học phần.
 */
public class TrangChuForm extends JFrame {

    private final CardLayout the = new CardLayout();
    private final JPanel noiDung = new JPanel(the);
    private final List<JButton> nutMenu = new ArrayList<>();
    private final NguoiDung nguoiDung;

    private TongQuanPanel tongQuan;
    private KhoaPanel khoa;
    private LopPanel lop;
    private SinhVienPanel sinhVien;
    private HocPhanPanel hocPhan;
    private KetQuaPanel ketQua;
    private ThongKePanel thongKe;

    public TrangChuForm(NguoiDung nd) {
        this.nguoiDung = nd;
        setTitle("Phần mềm Quản lý sinh viên");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(1050, 640));
        setLocationRelativeTo(null);

        // Thanh tiêu đề
        JPanel dau = new JPanel(new BorderLayout());
        dau.setBackground(GiaoDien.MAU_CHINH);
        dau.setBorder(new EmptyBorder(10, 16, 10, 16));
        JLabel ten = new JLabel("QUẢN LÝ SINH VIÊN");
        ten.setFont(new Font("Segoe UI", Font.BOLD, 18));
        ten.setForeground(Color.WHITE);
        JLabel chao = new JLabel("Xin chào, " + nd.getHoTen() + " (" + nd.getTenVaiTro() + ")  ");
        chao.setFont(GiaoDien.CHU);
        chao.setForeground(Color.WHITE);
        dau.add(ten, BorderLayout.WEST);
        dau.add(chao, BorderLayout.EAST);

        // Thanh chức năng
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(GiaoDien.MAU_MENU);
        menu.setBorder(new EmptyBorder(10, 0, 10, 0));
        menu.setPreferredSize(new Dimension(190, 0));

        tongQuan = new TongQuanPanel(nd);
        themManHinh(menu, "Trang chủ", "TONGQUAN", tongQuan, tongQuan::khiHienThi);
        if (nd.laQuanTri()) {
            khoa = new KhoaPanel();
            themManHinh(menu, "Khoa", "KHOA", khoa, khoa::khiHienThi);
        }
        lop = new LopPanel();
        themManHinh(menu, "Lớp", "LOP", lop, lop::khiHienThi);
        sinhVien = new SinhVienPanel();
        themManHinh(menu, "Sinh viên", "SINHVIEN", sinhVien, sinhVien::khiHienThi);
        if (nd.laQuanTri()) {
            hocPhan = new HocPhanPanel();
            themManHinh(menu, "Học phần", "HOCPHAN", hocPhan, hocPhan::khiHienThi);
        }
        ketQua = new KetQuaPanel();
        themManHinh(menu, "Kết quả học tập", "KETQUA", ketQua, ketQua::khiHienThi);
        thongKe = new ThongKePanel();
        themManHinh(menu, "Thống kê", "THONGKE", thongKe, thongKe::khiHienThi);

        menu.add(Box.createVerticalGlue());
        JButton doiMK = nutMenu("Đổi mật khẩu");
        doiMK.addActionListener(e -> new DoiMatKhauDialog(this, nguoiDung).setVisible(true));
        menu.add(doiMK);
        JButton dangXuat = nutMenu("Đăng xuất");
        dangXuat.addActionListener(e -> {
            if (GiaoDien.xacNhan(this, "Bạn muốn đăng xuất?")) {
                dispose();
                new DangNhapForm().setVisible(true);
            }
        });
        menu.add(dangXuat);

        JPanel goc = new JPanel(new BorderLayout());
        goc.add(dau, BorderLayout.NORTH);
        goc.add(menu, BorderLayout.WEST);
        goc.add(noiDung, BorderLayout.CENTER);
        setContentPane(goc);

        nutMenu.get(0).doClick();
    }

    private JButton nutMenu(String chu) {
        JButton b = new JButton(chu);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());   // để giao diện Windows không ghi đè màu nền
        b.setFont(GiaoDien.CHU_DAM);
        b.setForeground(Color.WHITE);
        b.setBackground(GiaoDien.MAU_MENU);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(11, 22, 11, 10));
        b.setFocusPainted(false);
        b.setContentAreaFilled(true);
        b.setOpaque(true);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void themManHinh(JPanel menu, String chu, String ma, JPanel manHinh, Runnable khiMo) {
        JButton b = nutMenu(chu);
        noiDung.add(manHinh, ma);
        b.addActionListener(e -> {
            for (JButton n : nutMenu) {
                n.setBackground(GiaoDien.MAU_MENU);
            }
            b.setBackground(GiaoDien.MAU_MENU_CHON);
            the.show(noiDung, ma);
            khiMo.run();
        });
        nutMenu.add(b);
        menu.add(b);
    }

    /** Mở một màn hình theo mã (dùng khi chụp ảnh minh họa). */
    public void moManHinh(String chu) {
        for (JButton b : nutMenu) {
            if (b.getText().equals(chu)) {
                b.doClick();
                return;
            }
        }
    }
}
