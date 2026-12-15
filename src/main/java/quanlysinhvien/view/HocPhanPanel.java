package quanlysinhvien.view;

import quanlysinhvien.dao.HocPhanDAO;
import quanlysinhvien.dao.KhoaDAO;
import quanlysinhvien.model.HocPhan;
import quanlysinhvien.model.Khoa;
import quanlysinhvien.util.KiemTra;

import javax.swing.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Màn hình quản lý học phần. */
public class HocPhanPanel extends QuanLyPanel {

    private final HocPhanDAO dao = new HocPhanDAO();
    private final JTextField txtMaHP = GiaoDien.o(10);
    private final JTextField txtTenHP = GiaoDien.o(22);
    private final JSpinner spnTinChi = new JSpinner(new SpinnerNumberModel(3, 1, 6, 1));
    private final JComboBox<Khoa> cboKhoa = new JComboBox<>();

    public HocPhanPanel() {
        super("QUẢN LÝ HỌC PHẦN", "Thông tin học phần",
                new String[]{"Mã HP", "Tên học phần", "Số tín chỉ", "Khoa phụ trách"});
        spnTinChi.setFont(GiaoDien.CHU);
        cboKhoa.setFont(GiaoDien.CHU);
        napKhoa();
        dungGiaoDien();
    }

    private void napKhoa() {
        try {
            cboKhoa.removeAllItems();
            for (Khoa k : new KhoaDAO().layTatCa()) {
                cboKhoa.addItem(k);
            }
        } catch (SQLException e) {
            GiaoDien.loiCSDL(this, e);
        }
    }

    @Override
    public void khiHienThi() {
        napKhoa();
        lamMoi();
    }

    @Override
    protected Class<?> kieuCot(int cot) {
        return cot == 2 ? Integer.class : Object.class;
    }

    @Override
    protected void taoONhap(JPanel khung) {
        dat(khung, 0, 0, "Mã học phần:", txtMaHP);
        dat(khung, 0, 1, "Tên học phần:", txtTenHP);
        dat(khung, 1, 0, "Số tín chỉ (1 - 6):", spnTinChi);
        dat(khung, 1, 1, "Khoa phụ trách:", cboKhoa);
    }

    @Override
    protected List<Object[]> layDuLieu(String tuKhoa) throws SQLException {
        List<Object[]> ds = new ArrayList<>();
        for (HocPhan hp : dao.timKiem(tuKhoa)) {
            ds.add(new Object[]{hp.getMaHP(), hp.getTenHP(), hp.getSoTinChi(), hp.getMaKhoa()});
        }
        return ds;
    }

    @Override
    protected void dienForm(int dong) {
        txtMaHP.setText(giaTri(dong, 0).toString());
        txtTenHP.setText(giaTri(dong, 1).toString());
        spnTinChi.setValue(giaTri(dong, 2));
        chonTheoMa(cboKhoa, giaTri(dong, 3).toString());
    }

    @Override
    protected void xoaTrangForm() {
        txtMaHP.setText("");
        txtTenHP.setText("");
        spnTinChi.setValue(3);
        cboKhoa.setSelectedIndex(cboKhoa.getItemCount() > 0 ? 0 : -1);
    }

    @Override
    protected void khoaKhoaChinh(boolean khoa) {
        txtMaHP.setEditable(!khoa);
    }

    private HocPhan docForm() {
        String ma = txtMaHP.getText().trim().toUpperCase();
        String ten = txtTenHP.getText().trim();
        if (!KiemTra.maHopLe(ma, 10)) {
            GiaoDien.loi(this, "Mã học phần không được trống, tối đa 10 ký tự, chỉ gồm chữ và số.");
            return null;
        }
        if (KiemTra.rong(ten)) {
            GiaoDien.loi(this, "Tên học phần không được để trống.");
            return null;
        }
        if (cboKhoa.getSelectedItem() == null) {
            GiaoDien.loi(this, "Hãy chọn khoa phụ trách.");
            return null;
        }
        return new HocPhan(ma, ten, (Integer) spnTinChi.getValue(), ((Khoa) cboKhoa.getSelectedItem()).getMaKhoa());
    }

    @Override
    protected boolean them() throws SQLException {
        HocPhan hp = docForm();
        if (hp == null) return false;
        dao.them(hp);
        GiaoDien.thongBao(this, "Đã thêm học phần " + hp.getMaHP() + ".");
        return true;
    }

    @Override
    protected boolean sua() throws SQLException {
        HocPhan hp = docForm();
        if (hp == null) return false;
        dao.sua(hp);
        GiaoDien.thongBao(this, "Đã cập nhật học phần " + hp.getMaHP() + ".");
        return true;
    }

    @Override
    protected boolean xoa() throws SQLException {
        dao.xoa(txtMaHP.getText().trim());
        GiaoDien.thongBao(this, "Đã xóa học phần.");
        return true;
    }
}
