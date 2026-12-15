package quanlysinhvien.view;

import quanlysinhvien.dao.LopDAO;
import quanlysinhvien.dao.SinhVienDAO;
import quanlysinhvien.model.Lop;
import quanlysinhvien.model.SinhVien;
import quanlysinhvien.util.KiemTra;

import javax.swing.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Màn hình quản lý sinh viên; có lọc theo lớp và tìm theo mã, tên, quê quán, số điện thoại. */
public class SinhVienPanel extends QuanLyPanel {

    private static final String TAT_CA = "Tất cả các lớp";

    private final SinhVienDAO dao = new SinhVienDAO();
    private final JTextField txtMaSV = GiaoDien.o(10);
    private final JTextField txtHoTen = GiaoDien.o(20);
    private final JTextField txtNgaySinh = GiaoDien.o(10);
    private final JComboBox<String> cboGioiTinh = new JComboBox<>(new String[]{"Nam", "Nữ"});
    private final JTextField txtQueQuan = GiaoDien.o(20);
    private final JTextField txtSoDienThoai = GiaoDien.o(10);
    private final JComboBox<Lop> cboLop = new JComboBox<>();
    private final JComboBox<Object> cboLocLop = new JComboBox<>();

    public SinhVienPanel() {
        super("QUẢN LÝ SINH VIÊN", "Thông tin sinh viên",
                new String[]{"Mã SV", "Họ tên", "Ngày sinh", "Giới tính", "Quê quán", "Số điện thoại", "Lớp"});
        cboGioiTinh.setFont(GiaoDien.CHU);
        cboLop.setFont(GiaoDien.CHU);
        cboLocLop.setFont(GiaoDien.CHU);
        napLop();
        themBoLoc("Lớp:", cboLocLop);
        dungGiaoDien();
        table.getColumnModel().getColumn(1).setPreferredWidth(170);
    }

    private void napLop() {
        try {
            cboLop.removeAllItems();
            cboLocLop.removeAllItems();
            cboLocLop.addItem(TAT_CA);
            for (Lop l : new LopDAO().layTatCa()) {
                cboLop.addItem(l);
                cboLocLop.addItem(l);
            }
        } catch (SQLException e) {
            GiaoDien.loiCSDL(this, e);
        }
    }

    @Override
    public void khiHienThi() {
        napLop();
        lamMoi();
    }

    @Override
    protected void taoONhap(JPanel khung) {
        dat(khung, 0, 0, "Mã sinh viên:", txtMaSV);
        dat(khung, 0, 1, "Họ và tên:", txtHoTen);
        dat(khung, 1, 0, "Ngày sinh (dd/MM/yyyy):", txtNgaySinh);
        dat(khung, 1, 1, "Giới tính:", cboGioiTinh);
        dat(khung, 2, 0, "Quê quán:", txtQueQuan);
        dat(khung, 2, 1, "Số điện thoại:", txtSoDienThoai);
        dat(khung, 3, 0, "Lớp:", cboLop);
    }

    @Override
    protected List<Object[]> layDuLieu(String tuKhoa) throws SQLException {
        Object loc = cboLocLop.getSelectedItem();
        String maLop = loc instanceof Lop ? ((Lop) loc).getMaLop() : null;
        List<Object[]> ds = new ArrayList<>();
        for (SinhVien sv : dao.timKiem(tuKhoa, maLop)) {
            ds.add(new Object[]{sv.getMaSV(), sv.getHoTen(), sv.getNgaySinh().format(KiemTra.NGAY),
                    sv.getGioiTinh(), sv.getQueQuan() == null ? "" : sv.getQueQuan(),
                    sv.getSoDienThoai() == null ? "" : sv.getSoDienThoai(), sv.getMaLop()});
        }
        return ds;
    }

    @Override
    protected void dienForm(int dong) {
        txtMaSV.setText(giaTri(dong, 0).toString());
        txtHoTen.setText(giaTri(dong, 1).toString());
        txtNgaySinh.setText(giaTri(dong, 2).toString());
        cboGioiTinh.setSelectedItem(giaTri(dong, 3));
        txtQueQuan.setText(giaTri(dong, 4).toString());
        txtSoDienThoai.setText(giaTri(dong, 5).toString());
        chonTheoMa(cboLop, giaTri(dong, 6).toString());
    }

    @Override
    protected void xoaTrangForm() {
        txtMaSV.setText("");
        txtHoTen.setText("");
        txtNgaySinh.setText("");
        cboGioiTinh.setSelectedIndex(0);
        txtQueQuan.setText("");
        txtSoDienThoai.setText("");
        cboLop.setSelectedIndex(cboLop.getItemCount() > 0 ? 0 : -1);
    }

    @Override
    protected void khoaKhoaChinh(boolean khoa) {
        txtMaSV.setEditable(!khoa);
    }

    private SinhVien docForm() {
        String ma = txtMaSV.getText().trim().toUpperCase();
        String ten = txtHoTen.getText().trim().replaceAll("\\s+", " ");
        String sdt = txtSoDienThoai.getText().trim();
        if (!KiemTra.maHopLe(ma, 15)) {
            GiaoDien.loi(this, "Mã sinh viên không được trống, tối đa 15 ký tự, chỉ gồm chữ và số.");
            return null;
        }
        if (KiemTra.rong(ten)) {
            GiaoDien.loi(this, "Họ tên không được để trống.");
            return null;
        }
        LocalDate ngay = KiemTra.docNgay(txtNgaySinh.getText());
        if (ngay == null) {
            GiaoDien.loi(this, "Ngày sinh không hợp lệ. Nhập theo dạng dd/MM/yyyy, ví dụ 14/02/2007.");
            return null;
        }
        if (!KiemTra.tuoiHopLe(ngay)) {
            GiaoDien.loi(this, "Sinh viên phải đủ 16 tuổi trở lên.");
            return null;
        }
        if (!sdt.isEmpty() && !KiemTra.soDienThoai(sdt)) {
            GiaoDien.loi(this, "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0.");
            return null;
        }
        if (cboLop.getSelectedItem() == null) {
            GiaoDien.loi(this, "Hãy chọn lớp.");
            return null;
        }
        return new SinhVien(ma, ten, ngay, (String) cboGioiTinh.getSelectedItem(),
                txtQueQuan.getText().trim(), sdt, ((Lop) cboLop.getSelectedItem()).getMaLop());
    }

    @Override
    protected boolean them() throws SQLException {
        SinhVien sv = docForm();
        if (sv == null) return false;
        dao.them(sv);
        GiaoDien.thongBao(this, "Đã thêm sinh viên " + sv.getMaSV() + ".");
        return true;
    }

    @Override
    protected boolean sua() throws SQLException {
        SinhVien sv = docForm();
        if (sv == null) return false;
        dao.sua(sv);
        GiaoDien.thongBao(this, "Đã cập nhật sinh viên " + sv.getMaSV() + ".");
        return true;
    }

    @Override
    protected boolean xoa() throws SQLException {
        dao.xoa(txtMaSV.getText().trim());
        GiaoDien.thongBao(this, "Đã xóa sinh viên và toàn bộ kết quả học tập của sinh viên đó.");
        return true;
    }
}
