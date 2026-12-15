package quanlysinhvien.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Khung chung cho các màn hình quản lý: tiêu đề, khung nhập liệu, hàng nút
 * Thêm - Sửa - Xóa - Làm mới, ô tìm kiếm và bảng danh sách.
 * Lớp con chỉ cần khai báo các ô nhập và cài đặt các thao tác dữ liệu.
 */
public abstract class QuanLyPanel extends JPanel {

    protected final DefaultTableModel model;
    protected final JTable table;
    protected final JTextField txtTimKiem = GiaoDien.o(18);
    protected final JButton btnThem = GiaoDien.nut("Thêm", new Color(0x2E7D32));
    protected final JButton btnSua = GiaoDien.nut("Sửa", new Color(0x1565C0));
    protected final JButton btnXoa = GiaoDien.nut("Xóa", new Color(0xC62828));
    protected final JButton btnLamMoi = GiaoDien.nut("Làm mới", new Color(0x607D8B));
    protected final JButton btnTim = GiaoDien.nut("Tìm kiếm", new Color(0xEF6C00));
    private final JPanel khungLoc = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));

    protected QuanLyPanel(String tieuDe, String tieuDeKhung, String[] cot) {
        setLayout(new BorderLayout(0, 8));
        setBackground(GiaoDien.MAU_NEN);
        setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel lbl = new JLabel(tieuDe, SwingConstants.CENTER);
        lbl.setFont(GiaoDien.TIEU_DE);
        lbl.setForeground(GiaoDien.MAU_CHINH);

        model = new DefaultTableModel(cot, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int c) {
                return kieuCot(c);
            }
        };
        table = new JTable(model);
        GiaoDien.dinhDangBang(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                dienForm(table.convertRowIndexToModel(table.getSelectedRow()));
                btnThem.setEnabled(false);
                khoaKhoaChinh(true);
            }
        });

        this.tieuDe = lbl;
        this.tieuDeKhung = tieuDeKhung;
    }

    private final JLabel tieuDe;
    private final String tieuDeKhung;

    /**
     * Dựng giao diện. Lớp con gọi ở cuối hàm khởi tạo, sau khi các ô nhập của nó đã được tạo
     * (trong Java, trường của lớp con chưa được khởi tạo khi hàm khởi tạo lớp cha đang chạy).
     */
    protected void dungGiaoDien() {
        JLabel lbl = tieuDe;
        JPanel khungNhap = new JPanel(new GridBagLayout());
        khungNhap.setBackground(Color.WHITE);
        TitledBorder vien = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(0xB0BEC5)), tieuDeKhung);
        vien.setTitleFont(GiaoDien.CHU_DAM);
        vien.setTitleColor(GiaoDien.MAU_CHINH);
        khungNhap.setBorder(BorderFactory.createCompoundBorder(vien, new EmptyBorder(4, 8, 8, 8)));
        taoONhap(khungNhap);

        JPanel hangNut = new JPanel(new BorderLayout(0, 6));
        hangNut.setOpaque(false);
        JPanel trai = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        trai.setOpaque(false);
        trai.add(btnThem);
        trai.add(btnSua);
        trai.add(btnXoa);
        trai.add(btnLamMoi);
        JPanel phai = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        phai.setOpaque(false);
        khungLoc.setOpaque(false);
        phai.add(GiaoDien.nhan("Từ khóa:"));
        phai.add(txtTimKiem);
        phai.add(btnTim);
        hangNut.add(trai, BorderLayout.WEST);
        if (khungLoc.getComponentCount() > 0) {
            // Màn hình có bộ lọc: đưa bộ lọc và ô tìm kiếm xuống hàng riêng cho khỏi chật
            JPanel hang2 = new JPanel(new BorderLayout());
            hang2.setOpaque(false);
            hang2.add(khungLoc, BorderLayout.WEST);
            hang2.add(phai, BorderLayout.EAST);
            hangNut.add(hang2, BorderLayout.SOUTH);
        } else {
            hangNut.add(phai, BorderLayout.EAST);
        }

        JPanel tren = new JPanel(new BorderLayout(0, 8));
        tren.setOpaque(false);
        tren.add(lbl, BorderLayout.NORTH);
        tren.add(khungNhap, BorderLayout.CENTER);
        tren.add(hangNut, BorderLayout.SOUTH);

        JScrollPane cuon = new JScrollPane(table);
        cuon.getViewport().setBackground(Color.WHITE);
        add(tren, BorderLayout.NORTH);
        add(cuon, BorderLayout.CENTER);

        btnThem.addActionListener(e -> thucHien(this::them));
        btnSua.addActionListener(e -> {
            if (table.getSelectedRow() < 0) {
                GiaoDien.loi(this, "Hãy chọn một dòng trong bảng để sửa.");
            } else {
                thucHien(this::sua);
            }
        });
        btnXoa.addActionListener(e -> {
            if (table.getSelectedRow() < 0) {
                GiaoDien.loi(this, "Hãy chọn một dòng trong bảng để xóa.");
            } else if (GiaoDien.xacNhan(this, "Bạn có chắc muốn xóa bản ghi đang chọn?")) {
                thucHien(this::xoa);
            }
        });
        btnLamMoi.addActionListener(e -> {
            txtTimKiem.setText("");
            lamMoi();
        });
        btnTim.addActionListener(e -> taiLai());
        txtTimKiem.addActionListener(e -> taiLai());
        taiLai();
    }

    /** Thêm một điều kiện lọc (ví dụ hộp chọn lớp) cạnh ô tìm kiếm. */
    protected void themBoLoc(String nhan, JComboBox<?> hop) {
        khungLoc.add(GiaoDien.nhan(nhan));
        khungLoc.add(hop);
        hop.addActionListener(e -> taiLai());
    }

    /** Đặt một nhãn và một ô nhập vào khung theo lưới 4 cột (2 cặp trên một hàng). */
    protected static void dat(JPanel khung, int hang, int cap, String nhan, JComponent o) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.gridy = hang;
        g.gridx = cap * 2;
        g.anchor = GridBagConstraints.WEST;
        khung.add(GiaoDien.nhan(nhan), g);
        g.gridx = cap * 2 + 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        khung.add(o, g);
    }

    /** Xóa trắng ô nhập, bỏ chọn bảng và tải lại dữ liệu. */
    protected void lamMoi() {
        table.clearSelection();
        xoaTrangForm();
        btnThem.setEnabled(true);
        khoaKhoaChinh(false);
        taiLai();
    }

    /** Tải lại bảng theo từ khóa và bộ lọc hiện tại. */
    public void taiLai() {
        try {
            model.setRowCount(0);
            for (Object[] dong : layDuLieu(txtTimKiem.getText())) {
                model.addRow(dong);
            }
        } catch (SQLException e) {
            GiaoDien.loiCSDL(this, e);
        }
    }

    private void thucHien(ThaoTac t) {
        try {
            if (t.chay()) {
                lamMoi();
            }
        } catch (SQLException e) {
            GiaoDien.loiCSDL(this, e);
        }
    }

    /** Gọi mỗi khi màn hình được mở: lớp con nạp lại các hộp chọn rồi tải lại bảng. */
    public void khiHienThi() {
        taiLai();
    }

    /** Chọn trong hộp chọn phần tử có toString() bắt đầu bằng "ma - ". */
    protected static void chonTheoMa(JComboBox<?> hop, String ma) {
        for (int i = 0; i < hop.getItemCount(); i++) {
            Object o = hop.getItemAt(i);
            if (o != null && o.toString().startsWith(ma + " - ")) {
                hop.setSelectedIndex(i);
                return;
            }
        }
        hop.setSelectedIndex(-1);
    }

    /** Lấy mã từ phần tử dạng "ma - ten" của hộp chọn; null nếu chưa chọn. */
    protected static String maDangChon(JComboBox<?> hop) {
        Object o = hop.getSelectedItem();
        if (o == null) {
            return null;
        }
        String s = o.toString();
        int i = s.indexOf(" - ");
        return i > 0 ? s.substring(0, i) : null;
    }

    protected Object giaTri(int dong, int cot) {
        return model.getValueAt(dong, cot);
    }

    protected Class<?> kieuCot(int cot) {
        return Object.class;
    }

    @FunctionalInterface
    private interface ThaoTac {
        boolean chay() throws SQLException;
    }

    // ---- Lớp con cài đặt ----
    protected abstract void taoONhap(JPanel khung);

    protected abstract List<Object[]> layDuLieu(String tuKhoa) throws SQLException;

    protected abstract void dienForm(int dong);

    protected abstract void xoaTrangForm();

    /** Khóa (không cho sửa) các ô thuộc khóa chính khi đang sửa một bản ghi. */
    protected abstract void khoaKhoaChinh(boolean khoa);

    /** Trả về true nếu thành công để làm mới màn hình. */
    protected abstract boolean them() throws SQLException;

    protected abstract boolean sua() throws SQLException;

    protected abstract boolean xoa() throws SQLException;
}
