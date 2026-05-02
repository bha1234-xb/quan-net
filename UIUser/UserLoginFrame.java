package UIUser;

import QuanLyQuanNetB.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserLoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;

    public UserLoginFrame() {
        setTitle("Quán Net - Đăng nhập");
        setSize(500, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(Color.WHITE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblLogo = new JLabel("QUÁN NET", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Arial", Font.BOLD, 32));
        lblLogo.setForeground(new Color(200, 0, 0));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblLogo, gbc);

        JLabel lblSub = new JLabel("Cổng thông tin khách hàng", SwingConstants.CENTER);
        lblSub.setFont(new Font("Arial", Font.ITALIC, 13));
        lblSub.setForeground(Color.GRAY);
        gbc.gridy = 1;
        panel.add(lblSub, gbc);

        gbc.gridy = 2;
        panel.add(new JSeparator(), gbc);

        gbc.gridwidth = 1; gbc.gridy = 3; gbc.gridx = 0; gbc.weightx = 0;
        panel.add(new JLabel("Tài khoản:"), gbc);
        txtUsername = new JTextField();
        txtUsername.setPreferredSize(new Dimension(240, 35));
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(txtUsername, gbc);

        gbc.gridy = 4; gbc.gridx = 0; gbc.weightx = 0;
        panel.add(new JLabel("Mật khẩu:"), gbc);
        txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(240, 35));
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(txtPassword, gbc);

        gbc.gridy = 5; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton btnLogin = new JButton("Đăng nhập");
        btnLogin.setPreferredSize(new Dimension(200, 45));
        btnLogin.setBackground(new Color(200, 0, 0));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 15));
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnLogin.setBackground(new Color(160, 0, 0)); }
            public void mouseExited(MouseEvent e)  { btnLogin.setBackground(new Color(200, 0, 0)); }
        });
        panel.add(btnLogin, gbc);

        add(panel);
        btnLogin.addActionListener(e -> login());
        txtPassword.addActionListener(e -> login());
        setVisible(true);
    }

    private void login() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập tài khoản và mật khẩu!");
            return;
        }

        KhachHangDAO dao = new KhachHangDAO();
        KhachHang kh = dao.dangNhap(user, pass);

        if (kh == null) {
            JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Đã có phiên chơi
        if (kh.getSoMay() > 0) {
            dispose();
            UserSplashScreen.show(() -> new UserFrame(kh));
            return;
        }

        // Chưa có phiên — cho chọn máy
        List<String> mayTrong = getMayTrong();
        if (mayTrong.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hiện tại không có máy trống!\nVui lòng chờ.", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] options = mayTrong.toArray(new String[0]);
        String chon = (String) JOptionPane.showInputDialog(
            this,
            "Chào " + kh.getTenKH() + "!\nVui lòng chọn máy:",
            "Chọn máy",
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (chon == null) return; // Bấm Cancel

        // Lấy MaMay từ tên máy
        int maMay = getMaMayTuTen(chon);
        if (maMay <= 0) {
            JOptionPane.showMessageDialog(this, "Lỗi chọn máy!");
            return;
        }

        // Tạo phiên chơi trong SQL
        if (taoPhienChoi(kh.getMaKH(), maMay)) {
            kh.setSoMay(maMay);
            dispose();
            UserSplashScreen.show(() -> new UserFrame(kh));
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi tạo phiên chơi! Vui lòng thử lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Lấy danh sách máy trống từ SQL
    private List<String> getMayTrong() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT M.MaMay, M.TenMay FROM MAY M " +
                     "WHERE M.IsDeleted = 0 " +
                     "AND M.MaMay NOT IN (" +
                     "  SELECT MaMay FROM PHIENCHOI WHERE ThoiGianKetThuc IS NULL" +
                     ") ORDER BY M.MaMay";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("TenMay"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // Lấy MaMay từ TenMay
    private int getMaMayTuTen(String tenMay) {
        String sql = "SELECT MaMay FROM MAY WHERE TenMay = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenMay);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("MaMay");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    private boolean taoPhienChoi(int maKH, int maMay) {
    String sqlDong = "UPDATE PHIENCHOI SET ThoiGianKetThuc = GETDATE() " +
                     "WHERE MaKH = ? AND ThoiGianKetThuc IS NULL";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sqlDong)) {
        ps.setInt(1, maKH);
        ps.executeUpdate();
    } catch (Exception e) { e.printStackTrace(); }

    // Tạo phiên mới
    String sql = "INSERT INTO PHIENCHOI (MaKH, MaMay, ThoiGianBatDau) VALUES (?, ?, ?)";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, maKH);
        ps.setInt(2, maMay);
        ps.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
        return ps.executeUpdate() > 0;
    } catch (Exception e) {
        e.printStackTrace();
        return false;
    }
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
    return "may khong xac dinh";
    }
    
}