package UIUser;

import QuanLyQuanNetB.*;
import javax.swing.*;
import java.awt.*;

public class UserDoiMKPanel extends JPanel {

    public UserDoiMKPanel(KhachHang kh, UserFrame frame) {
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

        JLabel lblTitle = new JLabel("🔑 ĐỔI MẬT KHẨU", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(new Color(200, 0, 0));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        JPasswordField txtCu  = new JPasswordField(20);
        JPasswordField txtMoi = new JPasswordField(20);
        JPasswordField txtXacNhan = new JPasswordField(20);

        String[][] rows = {{"Mật khẩu cũ:", null}, {"Mật khẩu mới:", null}, {"Xác nhận mật khẩu mới:", null}};
        JPasswordField[] fields = {txtCu, txtMoi, txtXacNhan};

        for (int i = 0; i < fields.length; i++) {
            gbc.gridy = 1 + i; gbc.gridx = 0; gbc.weightx = 0;
            card.add(new JLabel(rows[i][0]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            card.add(fields[i], gbc);
        }

        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2; gbc.weightx = 0;
        JButton btnLuu = new JButton("💾 Lưu mật khẩu mới");
        btnLuu.setBackground(new Color(200, 0, 0));
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setFont(new Font("Arial", Font.BOLD, 14));
        btnLuu.setFocusPainted(false);
        btnLuu.setBorderPainted(false);
        btnLuu.setPreferredSize(new Dimension(0, 45));
        btnLuu.addActionListener(e -> {
            String cu = new String(txtCu.getPassword());
            String moi = new String(txtMoi.getPassword());
            String xacNhan = new String(txtXacNhan.getPassword());

            if (!cu.equals(kh.getMatKhau())) {
                JOptionPane.showMessageDialog(this, "Mật khẩu cũ không đúng!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (moi.isEmpty() || moi.length() < 6) {
                JOptionPane.showMessageDialog(this, "Mật khẩu mới phải có ít nhất 6 ký tự!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!moi.equals(xacNhan)) {
                JOptionPane.showMessageDialog(this, "Mật khẩu xác nhận không khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
            kh.setMatKhau(moi);
            KhachHangDAO dao = new KhachHangDAO();
            dao.update(kh);
            JOptionPane.showMessageDialog(this, "Đổi mật khẩu thành công!", "Thành công", JOptionPane.INFORMATION_MESSAGE);
            txtCu.setText(""); txtMoi.setText(""); txtXacNhan.setText("");
        });
        card.add(btnLuu, gbc);

        add(card);
    }
}