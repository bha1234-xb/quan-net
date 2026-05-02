package UI;

import QuanLyQuanNetB.*;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JLabel lblTitle;

    public MainFrame() {

        // ===== TẠO QL — dùng đúng danh sách từ super =====
        QuanLyQuanNet ql = new QuanLyQuanNet(20) {
            @Override
            public List<KhachHang> getDanhSachKhachDangChoi() {
                return danhSachKhach;
            }

            @Override
            public List<MayTinh> getDanhSachMay() {
                return danhSachMay;
            }
        };

        setTitle("Quản Lý Quán Net");
        setSize(1100, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===== SIDEBAR =====
        Sidebar sidebar = new Sidebar(this);
        add(sidebar, BorderLayout.WEST);

        // ===== PANEL PHẢI =====
        JPanel rightPanel = new JPanel(new BorderLayout());

        // ===== TOP BAR =====
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setPreferredSize(new Dimension(0, 60));

        lblTitle = new JLabel("Trang chủ");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 10));

        topBar.add(lblTitle, BorderLayout.WEST);
        rightPanel.add(topBar, BorderLayout.NORTH);

        // ===== CONTENT =====
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        DoanhThuPanel dtPanel    = new DoanhThuPanel(ql);
        MenuPanel menuPanel      = new MenuPanel(ql);
        ComboPanel comboPanel    = new ComboPanel();
        MayPanel mayPanel        = new MayPanel(ql);
        KhachPanel khachPanel    = new KhachPanel(ql, mayPanel);
        KhuyenMaiPanel kmPanel   = new KhuyenMaiPanel(ql);

        contentPanel.add(menuPanel,  "MENU");
        contentPanel.add(comboPanel, "COMBO");
        contentPanel.add(mayPanel,   "MAY");
        contentPanel.add(khachPanel, "KHACH");
        contentPanel.add(kmPanel,    "KM");
        contentPanel.add(dtPanel,    "DOANHTHU");

        rightPanel.add(contentPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    public void showPanel(String name) {
        cardLayout.show(contentPanel, name);
    }

    public void setTitleText(String text) {
        lblTitle.setText(text);
    }
}