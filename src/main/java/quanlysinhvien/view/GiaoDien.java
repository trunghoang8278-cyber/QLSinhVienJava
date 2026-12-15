package quanlysinhvien.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.SQLException;

/** Màu sắc, phông chữ và các hàm tiện ích giao diện dùng chung. */
public final class GiaoDien {

    public static final Color MAU_CHINH = new Color(0x0D47A1);
    public static final Color MAU_NHAT = new Color(0xE3F2FD);
    public static final Color MAU_NEN = new Color(0xF5F7FA);
    public static final Color MAU_MENU = new Color(0x263238);
    public static final Color MAU_MENU_CHON = new Color(0x1976D2);
    public static final Font CHU = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font CHU_DAM = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font TIEU_DE = new Font("Segoe UI", Font.BOLD, 20);

    private GiaoDien() {
    }

    public static JButton nut(String chu, Color nen) {
        JButton b = new JButton(chu);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());   // giữ màu nền trên mọi giao diện
        b.setFont(CHU_DAM);
        b.setForeground(Color.WHITE);
        b.setBackground(nen);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(7, 16, 7, 16));
        return b;
    }

    public static JLabel nhan(String chu) {
        JLabel l = new JLabel(chu);
        l.setFont(CHU);
        return l;
    }

    public static JTextField o(int cot) {
        JTextField t = new JTextField(cot);
        t.setFont(CHU);
        return t;
    }

    /** Định dạng bảng: dòng cao, tiêu đề màu, chỉ chọn một dòng. */
    public static void dinhDangBang(JTable t) {
        t.setFont(CHU);
        t.setRowHeight(26);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setGridColor(new Color(0xDDDDDD));
        t.setSelectionBackground(new Color(0xBBDEFB));
        t.setSelectionForeground(Color.BLACK);
        t.setAutoCreateRowSorter(true);
        JTableHeader h = t.getTableHeader();
        h.setFont(CHU_DAM);
        h.setBackground(MAU_NHAT);
        h.setForeground(MAU_CHINH);
        h.setReorderingAllowed(false);
        DefaultTableCellRenderer giua = new DefaultTableCellRenderer();
        giua.setHorizontalAlignment(SwingConstants.CENTER);
        t.setDefaultRenderer(Number.class, giua);
    }

    public static void thongBao(Component cha, String noiDung) {
        JOptionPane.showMessageDialog(cha, noiDung, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void loi(Component cha, String noiDung) {
        JOptionPane.showMessageDialog(cha, noiDung, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean xacNhan(Component cha, String noiDung) {
        return JOptionPane.showConfirmDialog(cha, noiDung, "Xác nhận",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Chuyển lỗi SQL Server thành thông báo dễ hiểu. */
    public static void loiCSDL(Component cha, SQLException e) {
        String thongBao;
        switch (e.getErrorCode()) {
            case 2627:
            case 2601:
                thongBao = "Dữ liệu bị trùng (mã đã tồn tại hoặc giá trị không được trùng).";
                break;
            case 547:
                if (e.getMessage().contains("REFERENCE")) {
                    thongBao = "Không thực hiện được vì dữ liệu đang được bảng khác sử dụng\n"
                            + "(ví dụ: xóa khoa còn lớp, xóa lớp còn sinh viên, xóa học phần đã có điểm).";
                } else {
                    thongBao = "Dữ liệu vi phạm ràng buộc kiểm tra của cơ sở dữ liệu.";
                }
                break;
            case 0:
            case 18456:
                thongBao = "Không kết nối được SQL Server. Kiểm tra dịch vụ SQL Server và tệp db.properties.";
                break;
            default:
                thongBao = "Lỗi cơ sở dữ liệu: " + e.getMessage();
        }
        loi(cha, thongBao);
    }
}
