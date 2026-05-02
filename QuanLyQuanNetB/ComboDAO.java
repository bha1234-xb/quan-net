package QuanLyQuanNetB;

import java.sql.*;
import java.util.*;

public class ComboDAO {

    public List<Combo> getAll() {
        List<Combo> list = new ArrayList<>();
        String sql = "SELECT * FROM DICHVU WHERE Loai='Combo' AND IsDeleted=0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int gioChoi = 0;
                try { gioChoi = rs.getInt("GioChoi"); } catch (Exception ignored) {}
                list.add(new Combo(
                        rs.getInt("MaDV"),
                        rs.getString("TenDV"),
                        rs.getDouble("Gia"),
                        rs.getString("AnhMon"),
                        null,
                        gioChoi
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public void insert(Combo c) {
        String sql = "INSERT INTO DICHVU (TenDV, Gia, Loai, IsDeleted, AnhMon, GioChoi) VALUES (?, ?, 'Combo', 0, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getTen());
            ps.setDouble(2, c.getGia());
            ps.setString(3, c.getAnh());
            ps.setInt(4, c.getGioChoi());
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void update(Combo c) {
        String sql = "UPDATE DICHVU SET TenDV=?, Gia=?, AnhMon=?, GioChoi=? WHERE MaDV=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getTen());
            ps.setDouble(2, c.getGia());
            ps.setString(3, c.getAnh());
            ps.setInt(4, c.getGioChoi());
            ps.setInt(5, c.getMa());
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
