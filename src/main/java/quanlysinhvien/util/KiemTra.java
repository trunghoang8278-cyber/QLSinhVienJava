package quanlysinhvien.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Các hàm kiểm tra dữ liệu nhập trên giao diện. */
public final class KiemTra {

    public static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private KiemTra() {
    }

    public static boolean rong(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** Mã: chữ, số, dấu chấm, gạch ngang; không có khoảng trắng. */
    public static boolean maHopLe(String ma, int doDaiToiDa) {
        return ma != null && ma.length() <= doDaiToiDa && ma.matches("[A-Za-z0-9.\\-]+");
    }

    /** Ngày dạng dd/MM/yyyy; trả về null nếu sai. */
    public static LocalDate docNgay(String s) {
        try {
            return LocalDate.parse(s.trim(), NGAY);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /** Sinh viên phải đủ 16 tuổi trở lên và ngày sinh không ở tương lai. */
    public static boolean tuoiHopLe(LocalDate ngaySinh) {
        return !ngaySinh.isAfter(LocalDate.now().minusYears(16));
    }

    /** Số điện thoại di động Việt Nam: 10 chữ số, bắt đầu bằng 0. */
    public static boolean soDienThoai(String s) {
        return s.matches("0\\d{9}");
    }

    /** Niên khóa dạng yyyy-yyyy, năm sau lớn hơn năm trước từ 1 đến 6 năm. */
    public static boolean nienKhoa(String s) {
        if (!s.matches("\\d{4}-\\d{4}")) {
            return false;
        }
        int dau = Integer.parseInt(s.substring(0, 4));
        int cuoi = Integer.parseInt(s.substring(5));
        return cuoi - dau >= 1 && cuoi - dau <= 6;
    }

    /** Học kỳ dạng HK1-2025, HK2-2025, HK3-2025 (học kỳ hè). */
    public static boolean hocKy(String s) {
        return s.matches("HK[123]-\\d{4}");
    }

    /** Điểm từ 0 đến 10, tối đa 1 chữ số thập phân; trả về null nếu sai. Cho phép dấu phẩy. */
    public static BigDecimal docDiem(String s) {
        try {
            BigDecimal d = new BigDecimal(s.trim().replace(',', '.'));
            if (d.compareTo(BigDecimal.ZERO) < 0 || d.compareTo(BigDecimal.TEN) > 0) {
                return null;
            }
            if (d.stripTrailingZeros().scale() > 1) {
                return null;
            }
            return d.setScale(1);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
