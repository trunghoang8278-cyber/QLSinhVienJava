package quanlysinhvien.view;

import quanlysinhvien.dao.KhoaDAO;
import quanlysinhvien.dao.LopDAO;
import quanlysinhvien.model.Khoa;
import quanlysinhvien.model.Lop;
import quanlysinhvien.util.KiemTra;

import javax.swing.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Màn hình quản lý lớp; khoa chọn từ danh sách, bảng hiển thị sĩ số. */
public class LopPanel extends QuanLyPanel {

    private final LopDAO dao = new LopDAO();
    private final JTextField txtMaLop = GiaoDien.o(10);
    private final JTextField txtTenLop = GiaoDien.o(20);
    private final JTextField txtNienKhoa = GiaoDien.o(10);
    private final JComboBox<Khoa> cboKhoa = new JComboBox<>();

    public LopPanel() {
        super("QUẢN LÝ LỚP", "Thông tin lớp",
                new String[]{"Mã lớp", "Tên lớp", "Niên khóa", "Khoa", "Sĩ số"});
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
        return cot == 4 ? Integer.class : Object.class;
    }

    @Override
    protected void taoONhap(JPanel khung) {
        dat(khung, 0, 0, "Mã lớp:", txtMaLop);
        dat(khung, 0, 1, "Tên lớp:", txtTenLop);
        dat(khung, 1, 0, "Niên khóa (yyyy-yyyy):", txtNienKhoa);
        dat(khung, 1, 1, "Khoa:", cboKhoa);
    }

    @Override
    protected List<Object[]> layDuLieu(String tuKhoa) throws SQLException {
        List<Object[]> ds = new ArrayList<>();
        for (Lop l : dao.timKiem(tuKhoa)) {
            ds.add(new Object[]{l.getMaLop(), l.getTenLop(), l.getNienKhoa(), l.getMaKhoa(), l.getSiSo()});
        }
        return ds;
    }

    @Override
    protected void dienForm(int dong) {
        txtMaLop.setText(giaTri(dong, 0).toString());
        txtTenLop.setText(giaTri(dong, 1).toString());
        txtNienKhoa.setText(giaTri(dong, 2).toString());
        chonTheoMa(cboKhoa, giaTri(dong, 3).toString());
    }

    @Override
    protected void xoaTrangForm() {
        txtMaLop.setText("");
        txtTenLop.setText("");
        txtNienKhoa.setText("");
        cboKhoa.setSelectedIndex(cboKhoa.getItemCount() > 0 ? 0 : -1);
    }

    @Override
    protected void khoaKhoaChinh(boolean khoa) {
        txtMaLop.setEditable(!khoa);
    }

    private Lop docForm() {
        String ma = txtMaLop.getText().trim().toUpperCase();
        String ten = txtTenLop.getText().trim();
        String nk = txtNienKhoa.getText().trim();
        if (!KiemTra.maHopLe(ma, 15)) {
            GiaoDien.loi(this, "Mã lớp không được trống, tối đa 15 ký tự, chỉ gồm chữ, số, dấu chấm.");
            return null;
        }
        if (KiemTra.rong(ten)) {
            GiaoDien.loi(this, "Tên lớp không được để trống.");
            return null;
        }
        if (!KiemTra.nienKhoa(nk)) {
            GiaoDien.loi(this, "Niên khóa phải có dạng yyyy-yyyy, ví dụ 2025-2029.");
            return null;
        }
        if (cboKhoa.getSelectedItem() == null) {
            GiaoDien.loi(this, "Hãy chọn khoa.");
            return null;
        }
        return new Lop(ma, ten, nk, ((Khoa) cboKhoa.getSelectedItem()).getMaKhoa());
    }

    @Override
    protected boolean them() throws SQLException {
        Lop l = docForm();
        if (l == null) return false;
        dao.them(l);
        GiaoDien.thongBao(this, "Đã thêm lớp " + l.getMaLop() + ".");
        return true;
    }

    @Override
    protected boolean sua() throws SQLException {
        Lop l = docForm();
        if (l == null) return false;
        dao.sua(l);
        GiaoDien.thongBao(this, "Đã cập nhật lớp " + l.getMaLop() + ".");
        return true;
    }

    @Override
    protected boolean xoa() throws SQLException {
        dao.xoa(txtMaLop.getText().trim());
        GiaoDien.thongBao(this, "Đã xóa lớp.");
        return true;
    }
}
