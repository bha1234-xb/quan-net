package UIUser;

import QuanLyQuanNetB.*;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.*;

public class UserNapTienPanel extends JPanel {

    public UserNapTienPanel(KhachHang kh) {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 10, 12, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("💰 NẠP TIỀN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(new Color(200, 0, 0));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(lblTitle, gbc);

        JLabel lblSoDu = new JLabel("Số dư hiện tại: " + String.format("%,.0f đ", kh.getSoDu()), SwingConstants.CENTER);
        lblSoDu.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 1;
        card.add(lblSoDu, gbc);

        JSeparator sep = new JSeparator();
        gbc.gridy = 2;
        card.add(sep, gbc);

        // Nhanh
        gbc.gridy = 3;
        JLabel lblNhanh = new JLabel("Nạp nhanh:");
        lblNhanh.setFont(new Font("Arial", Font.BOLD, 13));
        gbc.gridwidth = 2;
        card.add(lblNhanh, gbc);

        gbc.gridy = 4; gbc.gridwidth = 1;
        int[] amounts = {50000, 100000, 200000, 500000};
        JPanel quickPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        quickPanel.setBackground(Color.WHITE);
        KhachHangDAO dao = new KhachHangDAO();

        JTextField txtSoTien = new JTextField("0", 15);

        for (int amt : amounts) {
            JButton btn = new JButton(String.format("%,d đ", amt));
            btn.setBackground(new Color(255, 240, 240));
            btn.setForeground(new Color(200, 0, 0));
            btn.setFocusPainted(false);
            btn.addActionListener(e -> txtSoTien.setText(String.valueOf(amt)));
            quickPanel.add(btn);
        }
        gbc.gridwidth = 2;
        card.add(quickPanel, gbc);

        // Nhập tay
        gbc.gridy = 5; gbc.gridwidth = 1;
        card.add(new JLabel("Số tiền (VNĐ):"), gbc);
        gbc.gridx = 1;
        card.add(txtSoTien, gbc);

        // Nút nạp
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        JButton btnNap = new JButton("💳 Xác nhận nạp tiền");
        btnNap.setBackground(new Color(200, 0, 0));
        btnNap.setForeground(Color.WHITE);
        btnNap.setFont(new Font("Arial", Font.BOLD, 14));
        btnNap.setFocusPainted(false);
        btnNap.setBorderPainted(false);
        btnNap.setPreferredSize(new Dimension(0, 45));
        btnNap.addActionListener(e -> {
            try {
                double soTien = Double.parseDouble(txtSoTien.getText().trim());
                if (soTien <= 0) {
                    JOptionPane.showMessageDialog(this, "Số tiền phải lớn hơn 0!");
                    return;
                }
                kh.setSoDu(kh.getSoDu() + soTien);
                dao.update(kh);
                String sqlNap = "INSERT INTO NAPTIEN (MaKH, MaTK, SoTien, ThoiGian) VALUES (?, 0, ?, GETDATE())";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sqlNap)) {
                    ps.setInt(1, kh.getMaKH());
                    ps.setDouble(2, soTien);
                    ps.executeUpdate();
                } catch (Exception ex) { ex.printStackTrace(); }
                lblSoDu.setText("Số dư hiện tại: " + String.format("%,.0f đ", kh.getSoDu()));
                JOptionPane.showMessageDialog(this,
                    "Nạp thành công " + String.format("%,.0f đ", soTien) + "!\nSố dư mới: " + String.format("%,.0f đ", kh.getSoDu()),
                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
                txtSoTien.setText("0");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ!");
            }
        });
        card.add(btnNap, gbc);

        add(card);
    }
}