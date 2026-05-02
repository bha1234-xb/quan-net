package QuanLyQuanNetB;

import java.sql.*;
import java.util.*;

public class MonAnDAO {

    // Lấy MaDV lớn nhất để tự tăng ID
    public int getNextId() {
        String sql = "SELECT ISNULL(MAX(MaDV), 0) + 1 FROM DICHVU";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 1;
    }

    public List<MonAn> getAll() {
        List<MonAn> list = new ArrayList<>();
        String sql = "SELECT * FROM DICHVU WHERE Loai IN ('MonAn','NuocUong') AND IsDeleted=0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new MonAn(
                        rs.getInt("MaDV"),
                        rs.getString("TenDV"),
                        rs.getDouble("Gia"),
                        rs.getString("AnhMon"),
                        rs.getString("Loai")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

   public void insert(MonAn m) {
    String sql = "INSERT INTO DICHVU (TenDV, Gia, Loai, IsDeleted, AnhMon) VALUES (?, ?, ?, 0, ?)";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, m.getTen());
        ps.setDouble(2, m.getGia());
        ps.setString(3, m.getLoai());
        ps.setString(4, m.getAnh());
        ps.executeUpdate();
    } catch (Exception e) { e.printStackTrace(); }
}

    public void update(MonAn m) {
        String sql = "UPDATE DICHVU SET TenDV=?, Gia=?, Loai=?, AnhMon=? WHERE MaDV=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getTen());
            ps.setDouble(2, m.getGia());
            ps.setString(3, m.getLoai());
            ps.setString(4, m.getAnh());
            ps.setInt(5, m.getMa());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void delete(int ma) {
        String sql = "UPDATE DICHVU SET IsDeleted=1 WHERE MaDV=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ma);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }
}