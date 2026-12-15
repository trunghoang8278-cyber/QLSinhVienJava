package quanlysinhvien.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Băm mật khẩu bằng SHA-256, trả về chuỗi hex 64 ký tự viết thường. */
public final class MaHoa {

    private MaHoa() {
    }

    public static String sha256(String matKhau) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bam = md.digest(matKhau.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bam) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Máy Java không hỗ trợ SHA-256", e);
        }
    }
}
