package UIUser;

import javax.swing.Timer;
import QuanLyQuanNetB.DBConnection;
import java.sql.*;
import QuanLyQuanNetB.KhachHang;
import javax.swing.*;
import java.awt.*;

public class UserSidebar extends JPanel {

    private static final long serialVersionUID = 1L;

    public UserSidebar(UserFrame frame, KhachHang kh) {
        setPreferredSize(new Dimension(220, 0));
        setBackground(new Color(180, 0, 0));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        add(Box.createVerticalStrut(20));

        // Logo
        JLabel lblLogo = new JLabel("QUÁN NET", SwingConstants.CENTER);
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Arial", Font.BOLD, 22));
        lblLogo.setAlignmentX(CENTER_ALIGNMENT);
        add(lblLogo);

        add(Box.createVerticalStrut(5));

        // Tên khách
        JLabel lblTen = new JLabel(kh.getTenKH(), SwingConstants.CENTER);
        lblTen.setForeground(new Color(255, 200, 200));
        lblTen.setFont(new Font("Arial", Font.ITALIC, 13));
        lblTen.setAlignmentX(CENTER_ALIGNMENT);
        add(lblTen);

        // Máy đang dùng
        // THÊM: tự động cập nhật tên máy mỗi 10 giây
JLabel lblMay = new JLabel(getTenMayTuDB(kh.getMaKH()), SwingConstants.CENTER);
lblMay.setForeground(new Color(255, 220, 220));
lblMay.setFont(new Font("Arial", Font.PLAIN, 12));
lblMay.setAlignmentX(CENTER_ALIGNMENT);
add(lblMay);

// Timer cập nhật realtime
Timer timerMay = new Timer(10000, e ->
    SwingUtilities.invokeLater(() -> lblMay.setText(getTenMayTuDB(kh.getMaKH())))
);
timerMay.start();

        add(Box.createVerticalStrut(20));

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(180, 1));
        sep.setForeground(new Color(200, 80, 80));
        add(sep);

        add(Box.createVerticalStrut(20));

        // Buttons
        JButton btnMenu    = createButton("🍜 Menu món");
        JButton btnCombo   = createButton("🎁 Combo");
        JButton btnThongTin = createButton("👤 Thông tin");
        JButton btnHoaDon  = createButton("📋 Hóa đơn");
        JButton btnNapTien = createButton("💰 Nạp tiền");
        JButton btnDoiMK   = createButton("🔑 Đổi mật khẩu");

        add(btnMenu);      add(Box.createVerticalStrut(8));
        add(btnCombo);     add(Box.createVerticalStrut(8));
        add(btnThongTin);  add(Box.createVerticalStrut(8));
        add(btnHoaDon);    add(Box.createVerticalStrut(8));
        add(btnNapTien);   add(Box.createVerticalStrut(8));
        add(btnDoiMK);     add(Box.createVerticalStrut(8));

        add(Box.createVerticalGlue());

        JButton btnLogout = createButton("🚪 Đăng xuất");
        btnLogout.setBackground(new Color(120, 0, 0));
        add(btnLogout);
        add(Box.createVerticalStrut(20));

        // Events
        btnMenu.addActionListener(e     -> frame.showPanel(new UserMenuPanel(kh)));
        btnCombo.addActionListener(e    -> frame.showPanel(new UserComboPanel(kh)));
        btnThongTin.addActionListener(e -> frame.showPanel(new UserThongTinPanel(kh)));
        btnHoaDon.addActionListener(e   -> frame.showPanel(new UserHoaDonPanel(kh)));
        btnNapTien.addActionListener(e  -> frame.showPanel(new UserNapTienPanel(kh)));
        btnDoiMK.addActionListener(e    -> frame.showPanel(new UserDoiMKPanel(kh, frame)));
        btnLogout.addActionListener(e -> {
    int confirm = JOptionPane.showConfirmDialog(frame,
        "Bạn có chắc muốn đăng xuất?\nPhiên chơi sẽ kết thúc.",
        "Đăng xuất", JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) return;

    frame.stopTimer();

    // Đóng phiên trong DB
    String sql = "UPDATE PHIENCHOI SET ThoiGianKetThuc = GETDATE() " +
                 "WHERE MaKH = ? AND ThoiGianKetThuc IS NULL";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, kh.getMaKH());
        ps.executeUpdate();
    } catch (Exception ex) { ex.printStackTrace(); }

    frame.dispose();
    new UserLoginFrame();
});
    }

    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(200, 42));
        btn.setAlignmentX(CENTER_ALIGNMENT);
        btn.setBackground(new Color(180, 0, 0));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(new Color(130, 0, 0)); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(new Color(180, 0, 0)); }
        });
        return btn;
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