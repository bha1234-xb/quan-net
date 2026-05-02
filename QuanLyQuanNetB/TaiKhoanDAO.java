package QuanLyQuanNetB;
import java.sql.*;



public class TaiKhoanDAO {
        public int getMaTK(String tenDangNhap) {
    String sql = "SELECT MaTK FROM TAIKHOAN WHERE TenDangNhap = ? AND IsDeleted = 0";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, tenDangNhap);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) return rs.getInt("MaTK");
    } catch (Exception e) {
        e.printStackTrace();
    }
    return 1;
}

        // ===== ĐĂNG NHẬP =====
        public boolean dangNhap(String user, String pass) {
            try {
                Connection conn = DBConnection.getConnection();

                String sql = "SELECT * FROM TAIKHOAN WHERE TenDangNhap=? AND MatKhau=? AND IsDeleted=0";
                PreparedStatement ps = conn.prepareStatement(sql);

                ps.setString(1, user);
                ps.setString(2, pass);

                ResultSet rs = ps.executeQuery();

                return rs.next();

            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

        // ===== ĐỔI MẬT KHẨU =====
        public boolean doiMatKhau(String userCu, String passCu, String userMoi, String passMoi) {
            try {
                Connection conn = DBConnection.getConnection();

                // kiểm tra tài khoản cũ
                String check = "SELECT * FROM TAIKHOAN WHERE TenDangNhap=? AND MatKhau=? AND IsDeleted=0";
                PreparedStatement ps1 = conn.prepareStatement(check);

                ps1.setString(1, userCu);
                ps1.setString(2, passCu);

                ResultSet rs = ps1.executeQuery();

                if (!rs.next()) return false;

                // update
                String update = "UPDATE TAIKHOAN SET TenDangNhap=?, MatKhau=? WHERE TenDangNhap=?";
                PreparedStatement ps2 = conn.prepareStatement(update);

                ps2.setString(1, userMoi);
                ps2.setString(2, passMoi);
                ps2.setString(3, userCu);

                return ps2.executeUpdate() > 0;

            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

}
