package quanlysinhvien.view;

import quanlysinhvien.dao.HocPhanDAO;
import quanlysinhvien.dao.KetQuaDAO;
import quanlysinhvien.dao.LopDAO;
import quanlysinhvien.dao.SinhVienDAO;
import quanlysinhvien.model.HocPhan;
import quanlysinhvien.model.KetQua;
import quanlysinhvien.model.Lop;
import quanlysinhvien.model.SinhVien;
import quanlysinhvien.util.KiemTra;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Màn hình nhập kết quả học tập: chọn sinh viên, học phần, học kỳ; nhập điểm chuyên cần,
 * giữa kỳ, cuối kỳ. Điểm tổng kết, điểm chữ được tính tự động và xem trước ngay khi nhập.
 */
public class KetQuaPanel extends QuanLyPanel {

    private static final String TAT_CA_HK = "Tất cả học kỳ";
    private static final String TAT_CA_LOP = "Tất cả các lớp";

    private final KetQuaDAO dao = new KetQuaDAO();
    private final JComboBox<SinhVien> cboSinhVien = new JComboBox<>();
    private final JComboBox<HocPhan> cboHocPhan = new JComboBox<>();
    private final JTextField txtHocKy = GiaoDien.o(10);
    private final JTextField txtDiemCC = GiaoDien.o(5);
    private final JTextField txtDiemGK = GiaoDien.o(5);
    private final JTextField txtDiemCK = GiaoDien.o(5);
    private final JLabel lblTongKet = new JLabel("-");
    private final JComboBox<String> cboLocHocKy = new JComboBox<>();
    private final JComboBox<Object> cboLocLop = new JComboBox<>();

    public KetQuaPanel() {
        super("KẾT QUẢ HỌC TẬP", "Nhập điểm (Tổng kết = 10% chuyên cần + 30% giữa kỳ + 60% cuối kỳ)",
                new String[]{"Mã SV", "Họ tên", "Mã HP", "Tên học phần", "TC", "Học kỳ",
                        "CC", "GK", "CK", "Tổng kết", "Điểm chữ", "Kết quả"});
        for (JComboBox<?> c : new JComboBox<?>[]{cboSinhVien, cboHocPhan, cboLocHocKy, cboLocLop}) {
            c.setFont(GiaoDien.CHU);
        }
        lblTongKet.setFont(GiaoDien.CHU_DAM);
        lblTongKet.setForeground(new Color(0xC62828));
        DocumentListener xemTruoc = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { tinhXemTruoc(); }
            public void removeUpdate(DocumentEvent e) { tinhXemTruoc(); }
            public void changedUpdate(DocumentEvent e) { tinhXemTruoc(); }
        };
        txtDiemCC.getDocument().addDocumentListener(xemTruoc);
        txtDiemGK.getDocument().addDocumentListener(xemTruoc);
        txtDiemCK.getDocument().addDocumentListener(xemTruoc);
        napDanhMuc();
        themBoLoc("Học kỳ:", cboLocHocKy);
        themBoLoc("Lớp:", cboLocLop);
        dungGiaoDien();
        int[] rong = {80, 150, 55, 170, 35, 80, 45, 45, 45, 70, 70, 75};
        for (int i = 0; i < rong.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(rong[i]);
        }
    }

    private void napDanhMuc() {
        try {
            cboSinhVien.removeAllItems();
            for (SinhVien sv : new SinhVienDAO().layTatCa()) {
                cboSinhVien.addItem(sv);
            }
            cboHocPhan.removeAllItems();
            for (HocPhan hp : new HocPhanDAO().layTatCa()) {
                cboHocPhan.addItem(hp);
            }
            cboLocHocKy.removeAllItems();
            cboLocHocKy.addItem(TAT_CA_HK);
            for (String hk : dao.layDanhSachHocKy()) {
                cboLocHocKy.addItem(hk);
            }
            cboLocLop.removeAllItems();
            cboLocLop.addItem(TAT_CA_LOP);
            for (Lop l : new LopDAO().layTatCa()) {
                cboLocLop.addItem(l);
            }
        } catch (SQLException e) {
            GiaoDien.loiCSDL(this, e);
        }
    }

    @Override
    public void khiHienThi() {
        napDanhMuc();
        lamMoi();
    }

    @Override
    protected void taoONhap(JPanel khung) {
        dat(khung, 0, 0, "Sinh viên:", cboSinhVien);
        dat(khung, 0, 1, "Học phần:", cboHocPhan);
        dat(khung, 1, 0, "Học kỳ (HK1-2025):", txtHocKy);
        JPanel diem = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        diem.setOpaque(false);
        diem.add(GiaoDien.nhan("CC"));
        diem.add(txtDiemCC);
        diem.add(GiaoDien.nhan("GK"));
        diem.add(txtDiemGK);
        diem.add(GiaoDien.nhan("CK"));
        diem.add(txtDiemCK);
        diem.add(GiaoDien.nhan("  Tổng kết:"));
        diem.add(lblTongKet);
        dat(khung, 1, 1, "Điểm:", diem);
    }

    /** Hiển thị điểm tổng kết và điểm chữ khi 3 ô điểm đều hợp lệ. */
    private void tinhXemTruoc() {
        BigDecimal cc = KiemTra.docDiem(txtDiemCC.getText());
        BigDecimal gk = KiemTra.docDiem(txtDiemGK.getText());
        BigDecimal ck = KiemTra.docDiem(txtDiemCK.getText());
        if (cc == null || gk == null || ck == null) {
            lblTongKet.setText("-");
            return;
        }
        KetQua kq = new KetQua("", "", "", cc, gk, ck);
        lblTongKet.setText(kq.getDiemTongKet() + " (" + kq.getDiemChu() + ")");
    }

    @Override
    protected List<Object[]> layDuLieu(String tuKhoa) throws SQLException {
        Object hk = cboLocHocKy.getSelectedItem();
        Object lop = cboLocLop.getSelectedItem();
        String hocKy = hk == null || TAT_CA_HK.equals(hk) ? null : hk.toString();
        String maLop = lop instanceof Lop ? ((Lop) lop).getMaLop() : null;
        List<Object[]> ds = new ArrayList<>();
        for (KetQua kq : dao.timKiem(tuKhoa, hocKy, maLop)) {
            ds.add(new Object[]{kq.getMaSV(), kq.getHoTen(), kq.getMaHP(), kq.getTenHP(), kq.getSoTinChi(),
                    kq.getHocKy(), kq.getDiemCC(), kq.getDiemGK(), kq.getDiemCK(), kq.getDiemTongKet(),
                    kq.getDiemChu(), kq.isDat() ? "Đạt" : "Học lại"});
        }
        return ds;
    }

    @Override
    protected Class<?> kieuCot(int cot) {
        return cot == 4 ? Integer.class : (cot >= 6 && cot <= 9 ? BigDecimal.class : Object.class);
    }

    @Override
    protected void dienForm(int dong) {
        chonTheoMa(cboSinhVien, giaTri(dong, 0).toString());
        chonTheoMa(cboHocPhan, giaTri(dong, 2).toString());
        txtHocKy.setText(giaTri(dong, 5).toString());
        txtDiemCC.setText(giaTri(dong, 6).toString());
        txtDiemGK.setText(giaTri(dong, 7).toString());
        txtDiemCK.setText(giaTri(dong, 8).toString());
    }

    @Override
    protected void xoaTrangForm() {
        cboSinhVien.setSelectedIndex(cboSinhVien.getItemCount() > 0 ? 0 : -1);
        cboHocPhan.setSelectedIndex(cboHocPhan.getItemCount() > 0 ? 0 : -1);
        txtHocKy.setText("");
        txtDiemCC.setText("");
        txtDiemGK.setText("");
        txtDiemCK.setText("");
    }

    @Override
    protected void khoaKhoaChinh(boolean khoa) {
        cboSinhVien.setEnabled(!khoa);
        cboHocPhan.setEnabled(!khoa);
        txtHocKy.setEditable(!khoa);
    }

    private KetQua docForm() {
        if (cboSinhVien.getSelectedItem() == null || cboHocPhan.getSelectedItem() == null) {
            GiaoDien.loi(this, "Hãy chọn sinh viên và học phần.");
            return null;
        }
        String hocKy = txtHocKy.getText().trim().toUpperCase();
        if (!KiemTra.hocKy(hocKy)) {
            GiaoDien.loi(this, "Học kỳ phải có dạng HK1-2025, HK2-2025 hoặc HK3-2025 (học kỳ hè).");
            return null;
        }
        BigDecimal cc = KiemTra.docDiem(txtDiemCC.getText());
        BigDecimal gk = KiemTra.docDiem(txtDiemGK.getText());
        BigDecimal ck = KiemTra.docDiem(txtDiemCK.getText());
        if (cc == null || gk == null || ck == null) {
            GiaoDien.loi(this, "Điểm phải là số từ 0 đến 10, tối đa 1 chữ số thập phân (ví dụ 7.5).");
            return null;
        }
        return new KetQua(((SinhVien) cboSinhVien.getSelectedItem()).getMaSV(),
                ((HocPhan) cboHocPhan.getSelectedItem()).getMaHP(), hocKy, cc, gk, ck);
    }

    @Override
    protected boolean them() throws SQLException {
        KetQua kq = docForm();
        if (kq == null) return false;
        dao.them(kq);
        GiaoDien.thongBao(this, "Đã lưu điểm. Điểm tổng kết: " + kq.getDiemTongKet() + " (" + kq.getDiemChu() + ").");
        napDanhMuc();
        return true;
    }

    @Override
    protected boolean sua() throws SQLException {
        KetQua kq = docForm();
        if (kq == null) return false;
        dao.sua(kq);
        GiaoDien.thongBao(this, "Đã cập nhật điểm. Điểm tổng kết: " + kq.getDiemTongKet() + " (" + kq.getDiemChu() + ").");
        return true;
    }

    @Override
    protected boolean xoa() throws SQLException {
        int dong = table.convertRowIndexToModel(table.getSelectedRow());
        dao.xoa(giaTri(dong, 0).toString(), giaTri(dong, 2).toString(), giaTri(dong, 5).toString());
        GiaoDien.thongBao(this, "Đã xóa kết quả học tập.");
        return true;
    }
}
