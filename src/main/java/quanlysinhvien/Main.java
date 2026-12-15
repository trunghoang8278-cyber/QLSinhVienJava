package quanlysinhvien;

import quanlysinhvien.view.DangNhapForm;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Điểm khởi động chương trình Quản lý sinh viên. */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // dùng giao diện mặc định của Java nếu không đặt được
        }
        SwingUtilities.invokeLater(() -> new DangNhapForm().setVisible(true));
    }
}
