package quanlysinhvien.model;

import java.math.BigDecimal;

/** Quy đổi điểm hệ 10 sang điểm chữ, hệ 4 và xếp loại học lực theo điểm trung bình tích lũy. */
public final class XepLoai {

    // Ngưỡng điểm hệ 10 (cận dưới) và điểm chữ, điểm hệ 4 tương ứng
    private static final String[] NGUONG = {"8.5", "8.0", "7.0", "6.5", "5.5", "5.0", "4.0"};
    private static final String[] CHU = {"A", "B+", "B", "C+", "C", "D+", "D"};
    private static final double[] HE4 = {4.0, 3.5, 3.0, 2.5, 2.0, 1.5, 1.0};

    private XepLoai() {
    }

    public static String diemChu(BigDecimal diem10) {
        for (int i = 0; i < NGUONG.length; i++) {
            if (diem10.compareTo(new BigDecimal(NGUONG[i])) >= 0) {
                return CHU[i];
            }
        }
        return "F";
    }

    public static double diemHe4(BigDecimal diem10) {
        for (int i = 0; i < NGUONG.length; i++) {
            if (diem10.compareTo(new BigDecimal(NGUONG[i])) >= 0) {
                return HE4[i];
            }
        }
        return 0.0;
    }

    /** Xếp loại học lực theo điểm trung bình tích lũy hệ 4. */
    public static String hocLuc(double gpa) {
        if (gpa >= 3.6) return "Xuất sắc";
        if (gpa >= 3.2) return "Giỏi";
        if (gpa >= 2.5) return "Khá";
        if (gpa >= 2.0) return "Trung bình";
        return "Yếu";
    }
}
