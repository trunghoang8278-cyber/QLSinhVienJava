package quanlysinhvien.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Tạo kết nối JDBC tới cơ sở dữ liệu QLSV_DaoTao trên SQL Server.
 * Chuỗi kết nối, tài khoản và mật khẩu đọc từ tệp db.properties
 * (sao chép từ db.properties.example rồi sửa cho đúng máy).
 */
public final class KetNoiCSDL {

    private static final String URL_MAC_DINH = "jdbc:sqlserver://localhost:1433;"
            + "databaseName=QLSV_DaoTao;encrypt=true;trustServerCertificate=true";

    private static final Properties CAU_HINH = docCauHinh();

    private KetNoiCSDL() {
    }

    private static Properties docCauHinh() {
        Properties p = new Properties();
        Path[] viTri = {Paths.get("db.properties"), Paths.get("QLSinhVienJava", "db.properties")};
        for (Path f : viTri) {
            if (Files.exists(f)) {
                try (InputStream in = Files.newInputStream(f)) {
                    p.load(in);
                    break;
                } catch (IOException e) {
                    System.err.println("Không đọc được " + f + ": " + e.getMessage());
                }
            }
        }
        return p;
    }

    public static Connection moKetNoi() throws SQLException {
        return DriverManager.getConnection(
                CAU_HINH.getProperty("db.url", URL_MAC_DINH),
                CAU_HINH.getProperty("db.user", "sa"),
                CAU_HINH.getProperty("db.password", ""));
    }
}
