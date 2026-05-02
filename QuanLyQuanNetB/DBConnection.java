package QuanLyQuanNetB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DBConnection {
   private static final String URL =
    "jdbc:sqlserver://HELLOWORLD\\SQLEXPRESS:1433;databaseName=QuanLyQuanNet;encrypt=true;trustServerCertificate=true";
    private static final String USER = "sa";
    private static final String PASSWORD = "123456";

    public static int currentMaTK = 1;

    public static Connection getConnection() {
        try {

            Connection conn =
                    DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("Ket noi SQL thanh cong");

            return conn;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static double getGiaGio() {
        String sql = "SELECT GiaTri FROM CAUHINH WHERE MaConfig = 'GIA_GIO'";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 5000; // fallback
    }

}
