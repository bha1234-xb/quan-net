package UIUser;

import QuanLyQuanNetB.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.*;

public class UserHoaDonPanel extends JPanel {

    public UserHoaDonPanel(KhachHang kh) {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Hóa đơn hiện tại");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 10));
        add(title, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        content.setBackground(Color.WHITE);

        // Lấy tên máy thực từ DB
        String tenMay = getTenMayTuDB(kh.getMaKH());

        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 10, 5));
        infoPanel.setBackground(new Color(255, 245, 245));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 200, 200)),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        infoPanel.add(new JLabel("Khách hàng: " + kh.getTenKH()));
        infoPanel.add(new JLabel("Máy: " + tenMay));  // SỬA: dùng tên máy từ DB
        infoPanel.add(new JLabel("Tài khoản: " + kh.getTaiKhoan()));
        infoPanel.add(new JLabel("Combo: " + (kh.getTenCombo().isEmpty() ? "Chưa chọn" : kh.getTenCombo())));
        content.add(infoPanel, BorderLayout.NORTH);

        // Bảng món — đọc từ DB
        String[] cols = {"STT", "Tên món", "Giá"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        double tongDoAn = 0;
        int stt = 1;
        String sqlMon = "SELECT DV.TenDV, CT.SoLuong, CT.ThanhTien " +
                        "FROM CHITIETDICHVU CT " +
                        "JOIN DICHVU DV ON CT.MaDV = DV.MaDV " +
                        "JOIN PHIENCHOI PC ON CT.MaPhien = PC.MaPhien " +
                        "WHERE PC.MaKH = ? AND PC.ThoiGianKetThuc IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlMon)) {
            ps.setInt(1, kh.getMaKH());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String ten = rs.getString("TenDV");
                int sl    = rs.getInt("SoLuong");
                double tt = rs.getDouble("ThanhTien") * sl;
                tongDoAn += tt;
                model.addRow(new Object[]{stt++, ten + " x" + sl, String.format("%,.0f đ", tt)});
            }
        } catch (Exception e) { e.printStackTrace(); }

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        content.add(new JScrollPane(table), BorderLayout.CENTER);

        // Tổng
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Color.WHITE);
        JLabel lblTong = new JLabel(String.format("TỔNG TIỀN DV: %,.0f đ", tongDoAn));
        lblTong.setFont(new Font("Arial", Font.BOLD, 16));
        lblTong.setForeground(new Color(200, 0, 0));
        bottom.add(lblTong);
        content.add(bottom, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
    }

    private String getTenMayTuDB(int maKH) {
        String sql = "SELECT M.TenMay FROM PHIENCHOI PC " +
                     "JOIN MAY M ON PC.MaMay = M.MaMay " +
                     "WHERE PC.MaKH = ? AND PC.ThoiGianKetThuc IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKH);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("TenMay");
        } catch (Exception e) { e.printStackTrace(); }
        return "Chua vao may";
    }
}