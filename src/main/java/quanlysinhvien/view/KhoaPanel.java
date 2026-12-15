package quanlysinhvien.view;

import quanlysinhvien.dao.KhoaDAO;
import quanlysinhvien.model.Khoa;
import quanlysinhvien.util.KiemTra;

import javax.swing.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Màn hình quản lý khoa. */
public class KhoaPanel extends QuanLyPanel {

    private final KhoaDAO dao = new KhoaDAO();
    private final JTextField txtMaKhoa = GiaoDien.o(10);
    private final JTextField txtTenKhoa = GiaoDien.o(25);

    public KhoaPanel() {
        super("QUẢN LÝ KHOA", "Thông tin khoa", new String[]{"Mã khoa", "Tên khoa"});
        dungGiaoDien();
    }

    @Override
    protected void taoONhap(JPanel khung) {
        dat(khung, 0, 0, "Mã khoa:", txtMaKhoa);
        dat(khung, 0, 1, "Tên khoa:", txtTenKhoa);
    }

    @Override
    protected List<Object[]> layDuLieu(String tuKhoa) throws SQLException {
        List<Object[]> ds = new ArrayList<>();
        for (Khoa k : dao.timKiem(tuKhoa)) {
            ds.add(new Object[]{k.getMaKhoa(), k.getTenKhoa()});
        }
        return ds;
    }

    @Override
    protected void dienForm(int dong) {
        txtMaKhoa.setText(giaTri(dong, 0).toString());
        txtTenKhoa.setText(giaTri(dong, 1).toString());
    }

    @Override
    protected void xoaTrangForm() {
        txtMaKhoa.setText("");
        txtTenKhoa.setText("");
    }

    @Override
    protected void khoaKhoaChinh(boolean khoa) {
        txtMaKhoa.setEditable(!khoa);
    }

    private Khoa docForm() {
        String ma = txtMaKhoa.getText().trim().toUpperCase();
        String ten = txtTenKhoa.getText().trim();
        if (!KiemTra.maHopLe(ma, 10)) {
            GiaoDien.loi(this, "Mã khoa không được trống, tối đa 10 ký tự, chỉ gồm chữ và số.");
            return null;
        }
        if (KiemTra.rong(ten)) {
            GiaoDien.loi(this, "Tên khoa không được để trống.");
            return null;
        }
        return new Khoa(ma, ten);
    }

    @Override
    protected boolean them() throws SQLException {
        Khoa k = docForm();
        if (k == null) return false;
        dao.them(k);
        GiaoDien.thongBao(this, "Đã thêm khoa " + k.getMaKhoa() + ".");
        return true;
    }

    @Override
    protected boolean sua() throws SQLException {
        Khoa k = docForm();
        if (k == null) return false;
        dao.sua(k);
        GiaoDien.thongBao(this, "Đã cập nhật khoa " + k.getMaKhoa() + ".");
        return true;
    }

    @Override
    protected boolean xoa() throws SQLException {
        dao.xoa(txtMaKhoa.getText().trim());
        GiaoDien.thongBao(this, "Đã xóa khoa.");
        return true;
    }
}
