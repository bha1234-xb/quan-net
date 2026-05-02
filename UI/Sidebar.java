package UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Sidebar extends JPanel {

    private static final long serialVersionUID = 1L;
    private JButton currentSelected = null;

    public Sidebar(MainFrame frame) {

        setPreferredSize(new Dimension(220, 0));
        setBackground(new Color(192, 0, 0));
        setLayout(new BorderLayout());

        // ===== HEADER =====
        JPanel header = new JPanel();
        header.setBackground(new Color(160, 0, 0));
        header.setPreferredSize(new Dimension(200, 80));
        header.setLayout(new GridLayout(2,1));

        JLabel title = new JLabel("QUÁN NET", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 18));

        header.add(new JLabel());
        header.add(title);

        add(header, BorderLayout.NORTH);

        // ===== MENU =====
        JPanel menu = new JPanel();
        menu.setBackground(new Color(192, 0, 0));
        menu.setLayout(new GridLayout(10,1,5,5));

        menu.add(createButton(" Menu", frame, "MENU", "Menu"));
        menu.add(createButton(" Combo", frame, "COMBO", "Combo"));
        menu.add(createButton(" Tình trạng máy", frame, "MAY", "Tình trạng máy"));
        menu.add(createButton(" Khách hàng", frame, "KHACH", "Khách hàng"));
        menu.add(createButton(" Khuyến mại", frame, "KM", "Khuyến mại"));
        menu.add(createButton(" Doanh thu", frame, "DOANHTHU", "Doanh thu"));

        add(menu, BorderLayout.CENTER);

        // ===== LOGOUT =====
        JButton logout = new JButton(" Đăng xuất");
        logout.setBackground(new Color(150, 0, 0));
        logout.setForeground(Color.WHITE);
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(logout, BorderLayout.SOUTH);
        logout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                    null,
                    "Bạn có chắc muốn đăng xuất?",
                    "Xác nhận",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                // Mở lại form đăng nhập
                new DangNhapUI().setVisible(true);

                // Đóng cửa sổ hiện tại
                SwingUtilities.getWindowAncestor(logout).dispose();
            }
        });
    }

    // ===== BUTTON =====
    private JButton createButton(String text, MainFrame frame, String panel, String title){

        JButton btn = new JButton(text);

        btn.setFocusPainted(false);
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(192, 0, 0));
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);

        // 🔥 STYLE ĐẸP HƠN
        btn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);

        // ===== CLICK =====
        btn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                // reset nút cũ
                if(currentSelected != null){
                    currentSelected.setBackground(new Color(192, 0, 0));
                }

                // set nút mới (đỏ sáng)
                btn.setBackground(new Color(255, 80, 80));
                currentSelected = btn;

                frame.showPanel(panel);
                frame.setTitleText(title);
            }
        });

        // ===== HOVER =====
        btn.addMouseListener(new MouseAdapter() {

            public void mouseEntered(MouseEvent e) {
                if(btn != currentSelected){
                    btn.setBackground(new Color(255, 120, 120));
                }
            }

            public void mouseExited(MouseEvent e) {
                if(btn != currentSelected){
                    btn.setBackground(new Color(192, 0, 0));
                }
            }
        });

        return btn;
    }
}