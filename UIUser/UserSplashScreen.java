package UIUser;

import javax.swing.*;
import java.awt.*;

public class UserSplashScreen extends JWindow {

    public UserSplashScreen() {

        // ===== FULL MÀN HÌNH =====
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(screen.width, screen.height);
        setLocationRelativeTo(null);

        // ===== PANEL NỀN GRADIENT ĐỎ ĐEN =====
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(20, 0, 0),
                        getWidth(), getHeight(), new Color(180, 0, 0)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 20, 0);

        // ===== LOGO =====
        JLabel lblLogo = new JLabel();
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/img/logov3.jpg"));
            if (icon.getIconWidth() > 0) {
                Image img = icon.getImage().getScaledInstance(400, 250, Image.SCALE_SMOOTH);
                lblLogo.setIcon(new ImageIcon(img));
            }
        } catch (Exception ignored) {}
        panel.add(lblLogo, gbc);

        // ===== TÊN QUÁN =====
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        JLabel lblTen = new JLabel("QUÁN NÉT");
        lblTen.setFont(new Font("Arial", Font.BOLD, 60));
        lblTen.setForeground(Color.WHITE);
        lblTen.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblTen, gbc);

        // ===== SLOGAN =====
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 15, 0);
        JLabel lblSlogan = new JLabel("Chào mừng bạn đến với hệ thống khách hàng");
        lblSlogan.setFont(new Font("Arial", Font.ITALIC, 22));
        lblSlogan.setForeground(new Color(255, 200, 200));
        lblSlogan.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblSlogan, gbc);

        // ===== CHÀO MỪNG =====
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 40, 0);
        JLabel lblWelcome = new JLabel("CAM ON VI DA DEN" );
        lblWelcome.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        lblWelcome.setForeground(new Color(255, 220, 220));
        lblWelcome.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblWelcome, gbc);

        // ===== LOADING BAR =====
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 10, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setPreferredSize(new Dimension(400, 8));
        bar.setForeground(Color.WHITE);
        bar.setBackground(new Color(100, 0, 0));
        bar.setBorderPainted(false);
        panel.add(bar, gbc);

        // ===== CHỮ LOADING =====
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 0, 0);
        JLabel lblLoading = new JLabel("Đang tải...");
        lblLoading.setFont(new Font("Arial", Font.PLAIN, 14));
        lblLoading.setForeground(new Color(255, 180, 180));
        lblLoading.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(lblLoading, gbc);

        setContentPane(panel);
        setVisible(true);

        // ===== ANIMATE LOADING BAR =====
        Timer timer = new Timer(30, null);
        final int[] progress = {0};
        timer.addActionListener(e -> {
            progress[0] += 1;
            bar.setValue(progress[0]);
            if (progress[0] >= 100) timer.stop();
        });
        timer.start();
    }

    /** Hiển thị splash rồi chạy onDone sau 3 giây */
    public static void show(Runnable onDone) {
        UserSplashScreen splash = new UserSplashScreen();
        Timer closeTimer = new Timer(3000, e -> {
            splash.dispose();
            onDone.run();
        });
        closeTimer.setRepeats(false);
        closeTimer.start();
    }
}
