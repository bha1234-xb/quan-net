package UI;
import QuanLyQuanNetB.DBConnection;
import QuanLyQuanNetB.TaiKhoanDAO;

import javax.swing.*;
import java.awt.*;

public class DangNhapUI extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;

    private TaiKhoanDAO dao = new TaiKhoanDAO();

    public DangNhapUI() {

        setTitle("Đăng nhập hệ thống");
        setSize(900, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ===== BACKGROUND PANEL =====
        BackgroundPanel background = new BackgroundPanel("/img/logov3.jpg");
        background.setLayout(new GridBagLayout()); // giúp căn giữa
        add(background);

        // ===== FORM (trong suốt) =====
        JPanel form = new JPanel();
        form.setOpaque(false); // 👈 không nền
        form.setLayout(new GridLayout(5,1,10,10));

        txtUser = new JTextField();
        txtPass = new JPasswordField();

        JLabel lbUser = new JLabel("Tên đăng nhập");
        JLabel lbPass = new JLabel("Mật khẩu");

        lbUser.setForeground(Color.WHITE);
        lbPass.setForeground(Color.WHITE);

        JButton btnLogin = new JButton("Đăng nhập");
        JButton btnChange = new JButton("Đổi mật khẩu");

        Color darkRed = new Color(180,0,0);

        btnLogin.setBackground(darkRed);
        btnLogin.setForeground(Color.WHITE);

        btnChange.setBackground(Color.GRAY);
        btnChange.setForeground(Color.WHITE);

        JPanel panelBtn = new JPanel(new GridLayout(1,2,10,0));
        panelBtn.setOpaque(false);
        panelBtn.add(btnLogin);
        panelBtn.add(btnChange);

        form.add(lbUser);
        form.add(txtUser);
        form.add(lbPass);
        form.add(txtPass);
        form.add(panelBtn);

        // ===== ĐẶT FORM LỆCH PHẢI =====
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 1; // 👈 đẩy sang phải
        gbc.weightx = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(0,0,0,50);

        background.add(form, gbc);

        // ===== EVENT =====
        btnLogin.addActionListener(e -> dangNhap());
        btnChange.addActionListener(e -> doiMatKhau());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ===== LOGIN =====
    // ===== LOGIN =====
private void dangNhap() {

    String u = txtUser.getText();
    String p = new String(txtPass.getPassword());

    if (dao.dangNhap(u, p)) {
        DBConnection.currentMaTK = dao.getMaTK(u);
        dispose();

        SplashScreen.show(() -> {
            MainFrame frame = new MainFrame();
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH); // 👈 tự full màn hình
        });

    } else {
        JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc mật khẩu!");
    }
}

    // ===== ĐỔI MẬT KHẨU =====
    private void doiMatKhau() {

        JDialog dialog = new JDialog(this, "Đổi mật khẩu", true);
        dialog.setSize(350, 350);
        dialog.setLayout(new GridLayout(8,1,5,5));

        JTextField txtUserCu = new JTextField();
        JPasswordField txtPassCu = new JPasswordField();

        JTextField txtUserMoi = new JTextField();
        JPasswordField txtPassMoi = new JPasswordField();

        JButton btnSave = new JButton("Lưu");

        dialog.add(new JLabel("Tài khoản cũ"));
        dialog.add(txtUserCu);

        dialog.add(new JLabel("Mật khẩu cũ"));
        dialog.add(txtPassCu);

        dialog.add(new JLabel("Tài khoản mới"));
        dialog.add(txtUserMoi);

        dialog.add(new JLabel("Mật khẩu mới"));
        dialog.add(txtPassMoi);

        dialog.add(btnSave);

        btnSave.addActionListener(e -> {

            String uCu = txtUserCu.getText();
            String pCu = new String(txtPassCu.getPassword());

            String uMoi = txtUserMoi.getText();
            String pMoi = new String(txtPassMoi.getPassword());

            if (dao.doiMatKhau(uCu, pCu, uMoi, pMoi)) {
                JOptionPane.showMessageDialog(dialog, "Đổi thành công!");
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Sai thông tin!");
            }
        });

        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }
}