package UIUser;

import QuanLyQuanNetB.*;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class UserFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPanel;
    private KhachHang kh;
    private Timer timerTruTien;

    public UserFrame(KhachHang kh) {
        this.kh = kh;

        setTitle("Quán Net - " + kh.getTenKH());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setResizable(true);
        setLayout(new BorderLayout());

        UserSidebar sidebar = new UserSidebar(this, kh);
        add(sidebar, BorderLayout.WEST);

        contentPanel = new JPanel(new BorderLayout());
        add(contentPanel, BorderLayout.CENTER);

        showPanel(new UserMenuPanel(kh));

        // ===== TIMER TRỪ TIỀN GIỜ =====
        // Chạy mỗi 1 phút, kiểm tra xem đã đủ 1 giờ chưa
        timerTruTien = new Timer(60_000, e -> kiemTraTruTienGio());
        timerTruTien.start();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                timerTruTien.stop();
            }
        });

        setVisible(true);
    }

    // ===== KIỂM TRA VÀ TRỪ TIỀN GIỜ =====
    private void kiemTraTruTienGio() {
        // Lấy thời gian bắt đầu phiên từ DB
        String sqlPhien = "SELECT ThoiGianBatDau FROM PHIENCHOI " +
                          "WHERE MaKH = ? AND ThoiGianKetThuc IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlPhien)) {
            ps.setInt(1, kh.getMaKH());
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return;

            Timestamp batDau = rs.getTimestamp("ThoiGianBatDau");
            long phutDaSuDung = (System.currentTimeMillis() - batDau.getTime()) / 60_000;
            long gioTron = phutDaSuDung / 60; // số giờ tròn đã qua

            // Lấy số giờ đã bị trừ tiền (lưu trong LICHSU hoặc tính từ SoDu ban đầu)
            // Cách đơn giản: đếm số lần đã trừ từ bảng NAPTIEN có SoTien âm
            String sqlDaTru = "SELECT COUNT(*) FROM NAPTIEN " +
                               "WHERE MaKH = ? AND SoTien < 0 AND " +
                               "ThoiGian >= (SELECT ThoiGianBatDau FROM PHIENCHOI " +
                               "            WHERE MaKH = ? AND ThoiGianKetThuc IS NULL)";
            int soLanDaTru = 0;
            try (PreparedStatement ps2 = conn.prepareStatement(sqlDaTru)) {
                ps2.setInt(1, kh.getMaKH());
                ps2.setInt(2, kh.getMaKH());
                ResultSet rs2 = ps2.executeQuery();
                if (rs2.next()) soLanDaTru = rs2.getInt(1);
            }

            long canTru = gioTron - soLanDaTru; // số giờ chưa trừ tiền
            if (canTru <= 0) return;

            double giaGio = DBConnection.getGiaGio();
            double soTienTru = canTru * giaGio;

            if (kh.getSoDu() < soTienTru) {
                // Trừ hết số dư còn lại
                soTienTru = kh.getSoDu();
            }

            // Trừ tiền trong DB
            String sqlTru = "UPDATE KHACHHANG SET SoDu = SoDu - ? WHERE MaKH = ? AND SoDu >= 0";
            try (PreparedStatement ps3 = conn.prepareStatement(sqlTru)) {
                ps3.setDouble(1, soTienTru);
                ps3.setInt(2, kh.getMaKH());
                ps3.executeUpdate();
            }

            // Ghi lịch sử vào NAPTIEN (số âm = trừ tiền giờ)
            String sqlLog = "INSERT INTO NAPTIEN (MaKH, MaTK, SoTien, ThoiGian) VALUES (?, 0, ?, GETDATE())";
            try (PreparedStatement ps4 = conn.prepareStatement(sqlLog)) {
                for (int i = 0; i < canTru; i++) {
                    ps4.setInt(1, kh.getMaKH());
                    ps4.setDouble(2, -giaGio);
                    ps4.addBatch();
                }
                ps4.executeBatch();
            }

            // Cập nhật RAM
            kh.setSoDu(kh.getSoDu() - soTienTru);

            // Cảnh báo nếu sắp hết tiền
            if (kh.getSoDu() <= giaGio) {
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(this,
                        String.format("⚠️ Số dư còn lại: %,.0f đ\nVui lòng nạp thêm tiền!", kh.getSoDu()),
                        "Cảnh báo sắp hết tiền", JOptionPane.WARNING_MESSAGE)
                );
            }

            // Hết tiền hoàn toàn
            if (kh.getSoDu() <= 0) {
                kh.setSoDu(0);
                SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(this,
                        "Số dư đã hết! Vui lòng liên hệ nhân viên để nạp thêm tiền.\n" +
                        "Phiên chơi sẽ được giữ nguyên cho đến khi bạn nạp tiền.",
                        "Hết tiền", JOptionPane.ERROR_MESSAGE)
                );
            }

        } catch (Exception e) { e.printStackTrace(); }
    }

    public void showPanel(JPanel panel) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public KhachHang getKhachHang() { return kh; }

    public void stopTimer() { if (timerTruTien != null) timerTruTien.stop(); }
}