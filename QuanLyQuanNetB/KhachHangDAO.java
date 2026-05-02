package QuanLyQuanNetB;

import java.sql.*;
import java.util.ArrayList;

public class KhachHangDAO {

    // ===== LẤY TẤT CẢ KH =====
    public ArrayList<KhachHang> getAll() {
        ArrayList<KhachHang> list = new ArrayList<>();
        String sql = "SELECT * FROM KHACHHANG WHERE IsDeleted = 0";
        try (Connection conn = DBConnection.getConnection();         // SỬA: thêm try-with-resources
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                KhachHang kh = new KhachHang(
                        rs.getInt("MaKH"),                          // SỬA: getString → getInt
                        rs.getString("TenKH"),
                        0,
                        rs.getString("SoDienThoai"),
                        rs.getString("TenDangNhap"),
                        rs.getString("MatKhau"),
                        rs.getDouble("SoDu")
                );
                kh.setEmail(rs.getString("Email"));
                list.add(kh);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ===== THÊM KHÁCH =====
    public boolean insert(KhachHang kh) {
      
        String sql = "INSERT INTO KHACHHANG (TenKH, Email, SoDienThoai, SoDu, TenDangNhap, MatKhau, IsDeleted) VALUES (?, ?, ?, ?, ?, ?, 0)";
        try (Connection conn = DBConnection.getConnection();         // SỬA: thêm try-with-resources
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kh.getTenKH());
            ps.setString(2, kh.getEmail());
            ps.setString(3, kh.getSoDT());
            ps.setDouble(4, kh.getSoDu());
            ps.setString(5, kh.getTaiKhoan());
            ps.setString(6, kh.getMatKhau());
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ===== ĐĂNG NHẬP =====
    public KhachHang dangNhap(String tenDangNhap, String matKhau) {
        String sql = "SELECT KH.*, PC.MaMay " +
                "FROM KHACHHANG KH " +
                "LEFT JOIN PHIENCHOI PC ON KH.MaKH = PC.MaKH AND PC.ThoiGianKetThuc IS NULL " +
                "WHERE KH.TenDangNhap=? AND KH.MatKhau=? AND KH.IsDeleted=0";
        try (Connection conn = DBConnection.getConnection();         // SỬA: thêm try-with-resources
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            ps.setString(2, matKhau);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                KhachHang kh = new KhachHang(
                        rs.getInt("MaKH"),                          // SỬA: getString → getInt
                        rs.getString("TenKH"),
                        0,
                        rs.getString("SoDienThoai"),
                        rs.getString("TenDangNhap"),
                        rs.getString("MatKhau"),
                        rs.getDouble("SoDu")
                );
                int maMay = rs.getInt("MaMay");
                if (!rs.wasNull()) {
                    kh.setSoMay(maMay);
                } else {
                    kh.setSoMay(-1);
                }
                kh.setEmail(rs.getString("Email"));
                return kh;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // ===== XÓA MỀM =====
    public boolean delete(int maKH) {                               // SỬA: String → int
        String sql = "UPDATE KHACHHANG SET IsDeleted = 1 WHERE MaKH = ?";
        try (Connection conn = DBConnection.getConnection();         // SỬA: thêm try-with-resources
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKH);                                     // SỬA: setString → setInt
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===== TÌM THEO SĐT =====
    public ArrayList<KhachHang> timTheoSDT(String sdt) {
        ArrayList<KhachHang> list = new ArrayList<>();
        String sql = "SELECT * FROM KHACHHANG WHERE SoDienThoai LIKE ? AND IsDeleted = 0";
        try (Connection conn = DBConnection.getConnection();         // SỬA: thêm try-with-resources
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + sdt + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                KhachHang kh = new KhachHang(
                        rs.getInt("MaKH"),                          // SỬA: getString → getInt
                        rs.getString("TenKH"),
                        0,
                        rs.getString("SoDienThoai"),
                        rs.getString("TenDangNhap"),
                        rs.getString("MatKhau"),
                        rs.getDouble("SoDu")
                );
                kh.setEmail(rs.getString("Email"));
                list.add(kh);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ===== CẬP NHẬT THÔNG TIN / NẠP TIỀN =====
    public boolean update(KhachHang kh) {
        String sql = "UPDATE KHACHHANG SET TenKH=?, Email=?, SoDienThoai=?, SoDu=?, TenDangNhap=?, MatKhau=? WHERE MaKH=?";
        try (Connection conn = DBConnection.getConnection();         // SỬA: thêm try-with-resources
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kh.getTenKH());
            ps.setString(2, kh.getEmail());
            ps.setString(3, kh.getSoDT());
            ps.setDouble(4, kh.getSoDu());
            ps.setString(5, kh.getTaiKhoan());
            ps.setString(6, kh.getMatKhau());
            ps.setInt(7, kh.getMaKH());                             // SỬA: setString → setInt
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // ===== KIỂM TRA USERNAME TỒN TẠI =====
    public boolean isUsernameExists(String tenDangNhap) {
        String sql = "SELECT COUNT(*) FROM KHACHHANG WHERE TenDangNhap = ?";
        try (Connection conn = DBConnection.getConnection();         // SỬA: thêm try-with-resources
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenDangNhap);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}