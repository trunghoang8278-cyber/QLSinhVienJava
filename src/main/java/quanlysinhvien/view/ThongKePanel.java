package quanlysinhvien.view;

import quanlysinhvien.dao.KetQuaDAO;
import quanlysinhvien.dao.LopDAO;
import quanlysinhvien.dao.SinhVienDAO;
import quanlysinhvien.model.KetQua;
import quanlysinhvien.model.Lop;
import quanlysinhvien.model.SinhVien;
import quanlysinhvien.model.XepLoai;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.*;
import java.util.List;

/**
 * Thống kê học tập: điểm trung bình (hệ 10 và hệ 4) có trọng số tín chỉ, số tín chỉ tích lũy
 * và xếp loại học lực của từng sinh viên; lọc theo lớp và học kỳ.
 */
public class ThongKePanel extends JPanel {

    private static final String TAT_CA_LOP = "Tất cả các lớp";
    private static final String TAT_CA_HK = "Tất cả học kỳ (tích lũy)";
    private static final String[] LOAI = {"Xuất sắc", "Giỏi", "Khá", "Trung bình", "Yếu", "Chưa có điểm"};

    private final JComboBox<Object> cboLop = new JComboBox<>();
    private final JComboBox<String> cboHocKy = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"STT", "Mã SV", "Họ tên", "Lớp",
            "Số HP", "TC học", "TC tích lũy", "Điểm TB (10)", "Điểm TB (4)", "Xếp loại"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int c) {
            return c == 0 || (c >= 4 && c <= 6) ? Integer.class : Object.class;
        }
    };
    private final JTable table = new JTable(model);
    private final Map<String, JLabel> oDem = new LinkedHashMap<>();

    public ThongKePanel() {
        setLayout(new BorderLayout(0, 10));
        setBackground(GiaoDien.MAU_NEN);
        setBorder(new EmptyBorder(12, 16, 12, 16));
        GiaoDien.dinhDangBang(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(2).setPreferredWidth(170);

        JLabel tieuDe = new JLabel("THỐNG KÊ KẾT QUẢ HỌC TẬP", SwingConstants.CENTER);
        tieuDe.setFont(GiaoDien.TIEU_DE);
        tieuDe.setForeground(GiaoDien.MAU_CHINH);

        JPanel loc = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        loc.setOpaque(false);
        cboLop.setFont(GiaoDien.CHU);
        cboHocKy.setFont(GiaoDien.CHU);
        loc.add(GiaoDien.nhan("Lớp:"));
        loc.add(cboLop);
        loc.add(GiaoDien.nhan("Học kỳ:"));
        loc.add(cboHocKy);
        JButton btnXem = GiaoDien.nut("Xem thống kê", GiaoDien.MAU_CHINH);
        btnXem.addActionListener(e -> thongKe());
        loc.add(btnXem);

        JPanel the = new JPanel(new GridLayout(1, LOAI.length, 10, 0));
        the.setOpaque(false);
        Color[] mau = {new Color(0x6A1B9A), new Color(0x2E7D32), new Color(0x1565C0),
                new Color(0xEF6C00), new Color(0xC62828), new Color(0x607D8B)};
        for (int i = 0; i < LOAI.length; i++) {
            JPanel o = new JPanel(new BorderLayout());
            o.setBackground(Color.WHITE);
            o.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 4, 0, mau[i]), new EmptyBorder(6, 10, 6, 10)));
            JLabel ten = GiaoDien.nhan(LOAI[i]);
            JLabel so = new JLabel("0", SwingConstants.RIGHT);
            so.setFont(new Font("Segoe UI", Font.BOLD, 22));
            so.setForeground(mau[i]);
            o.add(ten, BorderLayout.NORTH);
            o.add(so, BorderLayout.CENTER);
            the.add(o);
            oDem.put(LOAI[i], so);
        }

        JPanel tren = new JPanel(new BorderLayout(0, 10));
        tren.setOpaque(false);
        tren.add(tieuDe, BorderLayout.NORTH);
        tren.add(loc, BorderLayout.CENTER);
        tren.add(the, BorderLayout.SOUTH);
        add(tren, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JLabel ghiChu = GiaoDien.nhan("<html>Điểm TB tính theo trọng số tín chỉ. Xếp loại theo điểm TB hệ 4: "
                + "Xuất sắc ≥ 3,6; Giỏi ≥ 3,2; Khá ≥ 2,5; Trung bình ≥ 2,0; dưới 2,0 là Yếu.<br>"
                + "Tín chỉ tích lũy chỉ tính các học phần đạt (điểm tổng kết ≥ 4,0).</html>");
        ghiChu.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        add(ghiChu, BorderLayout.SOUTH);
    }

    public void khiHienThi() {
        try {
            cboLop.removeAllItems();
            cboLop.addItem(TAT_CA_LOP);
            for (Lop l : new LopDAO().layTatCa()) {
                cboLop.addItem(l);
            }
            cboHocKy.removeAllItems();
            cboHocKy.addItem(TAT_CA_HK);
            for (String hk : new KetQuaDAO().layDanhSachHocKy()) {
                cboHocKy.addItem(hk);
            }
        } catch (SQLException e) {
            GiaoDien.loiCSDL(this, e);
        }
        thongKe();
    }

    /** Tính và hiển thị thống kê theo bộ lọc. */
    public void thongKe() {
        Object lop = cboLop.getSelectedItem();
        String maLop = lop instanceof Lop ? ((Lop) lop).getMaLop() : null;
        Object hk = cboHocKy.getSelectedItem();
        String hocKy = hk == null || TAT_CA_HK.equals(hk) ? null : hk.toString();
        try {
            List<SinhVien> dsSV = new SinhVienDAO().timKiem("", maLop);
            Map<String, List<KetQua>> theoSV = new HashMap<>();
            for (KetQua kq : new KetQuaDAO().timKiem("", hocKy, maLop)) {
                theoSV.computeIfAbsent(kq.getMaSV(), k -> new ArrayList<>()).add(kq);
            }
            List<Object[]> dong = new ArrayList<>();
            Map<String, Integer> dem = new HashMap<>();
            for (SinhVien sv : dsSV) {
                List<KetQua> ds = theoSV.getOrDefault(sv.getMaSV(), Collections.emptyList());
                int tc = 0, tcDat = 0;
                BigDecimal tong10 = BigDecimal.ZERO;
                double tong4 = 0;
                for (KetQua kq : ds) {
                    tc += kq.getSoTinChi();
                    if (kq.isDat()) tcDat += kq.getSoTinChi();
                    tong10 = tong10.add(kq.getDiemTongKet().multiply(BigDecimal.valueOf(kq.getSoTinChi())));
                    tong4 += kq.getDiemHe4() * kq.getSoTinChi();
                }
                String loai;
                Object tb10 = "-", tb4 = "-";
                double gpa = -1;
                if (tc == 0) {
                    loai = "Chưa có điểm";
                } else {
                    tb10 = tong10.divide(BigDecimal.valueOf(tc), 2, RoundingMode.HALF_UP);
                    gpa = Math.round(tong4 / tc * 100) / 100.0;
                    tb4 = String.format(Locale.US, "%.2f", gpa);
                    loai = XepLoai.hocLuc(gpa);
                }
                dem.merge(loai, 1, Integer::sum);
                dong.add(new Object[]{0, sv.getMaSV(), sv.getHoTen(), sv.getMaLop(), ds.size(), tc, tcDat,
                        tb10, tb4, loai, gpa});
            }
            // Sắp xếp: điểm hệ 4 giảm dần, chưa có điểm xuống cuối
            dong.sort((a, b) -> Double.compare((double) b[10], (double) a[10]));
            model.setRowCount(0);
            int stt = 1;
            for (Object[] d : dong) {
                d[0] = stt++;
                model.addRow(Arrays.copyOf(d, 10));
            }
            for (String l : LOAI) {
                oDem.get(l).setText(String.valueOf(dem.getOrDefault(l, 0)));
            }
        } catch (SQLException e) {
            GiaoDien.loiCSDL(this, e);
        }
    }
}
