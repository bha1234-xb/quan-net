package UIUser;

import QuanLyQuanNetB.DBConnection;
import java.sql.*;
import QuanLyQuanNetB.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;

public class UserComboPanel extends JPanel {

    private ComboDAO dao = new ComboDAO();
    private KhachHang kh;

    // Panel chi tiết bên phải
    private JLabel lblPreviewAnh;
    private JLabel lblTen;
    private JLabel lblGia;
    private JLabel lblGio;
    private JButton btnChon;
    private Combo comboDangChon = null;
    private JPanel gridPanel;

    public UserComboPanel(KhachHang kh) {
        this.kh = kh;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Combo");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 10));
        add(title, BorderLayout.NORTH);

        // ===== SPLIT PANE =====
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(580);
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);

        // ===== TRÁI — LƯỚI COMBO =====
        gridPanel = new JPanel();
        gridPanel.setBackground(new Color(248, 248, 248));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        split.setLeftComponent(new JScrollPane(gridPanel));

        // ===== PHẢI — CHI TIẾT =====
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);

        JPanel detailContent = new JPanel();
        detailContent.setLayout(new BoxLayout(detailContent, BoxLayout.Y_AXIS));
        detailContent.setBackground(Color.WHITE);
        detailContent.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Ảnh preview — tỉ lệ 3:5 (portrait)
        lblPreviewAnh = new JLabel("← Chọn combo để xem chi tiết", SwingConstants.CENTER);
        lblPreviewAnh.setFont(new Font("Arial", Font.ITALIC, 14));
        lblPreviewAnh.setForeground(Color.LIGHT_GRAY);
        lblPreviewAnh.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPreviewAnh.setPreferredSize(new Dimension(210, 350)); // 3:5
        lblPreviewAnh.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        lblPreviewAnh.setHorizontalAlignment(SwingConstants.CENTER);

        // Tên combo
        lblTen = new JLabel(" ");
        lblTen.setFont(new Font("Arial", Font.BOLD, 22));
        lblTen.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Giá
        lblGia = new JLabel(" ");
        lblGia.setFont(new Font("Arial", Font.PLAIN, 18));
        lblGia.setForeground(new Color(200, 0, 0));
        lblGia.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Giờ chơi
        lblGio = new JLabel(" ");
        lblGio.setFont(new Font("Arial", Font.BOLD, 16));
        lblGio.setForeground(new Color(0, 130, 0));
        lblGio.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Nút chọn
        btnChon = new JButton("Chọn combo này");
        btnChon.setBackground(new Color(200, 0, 0));
        btnChon.setForeground(Color.WHITE);
        btnChon.setFont(new Font("Arial", Font.BOLD, 15));
        btnChon.setFocusPainted(false);
        btnChon.setBorderPainted(false);
        btnChon.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChon.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnChon.setMaximumSize(new Dimension(220, 45));
        btnChon.setPreferredSize(new Dimension(220, 45));
        btnChon.setVisible(false); // Ẩn khi chưa chọn combo
        btnChon.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnChon.setBackground(new Color(160, 0, 0)); }
            public void mouseExited(MouseEvent e)  { btnChon.setBackground(new Color(200, 0, 0)); }
        });
        btnChon.addActionListener(e -> {
            if (comboDangChon != null) muaCombo(comboDangChon);
        });

        detailContent.add(lblPreviewAnh);
        detailContent.add(Box.createVerticalStrut(18));
        detailContent.add(lblTen);
        detailContent.add(Box.createVerticalStrut(8));
        detailContent.add(lblGia);
        detailContent.add(Box.createVerticalStrut(6));
        detailContent.add(lblGio);
        detailContent.add(Box.createVerticalStrut(24));
        detailContent.add(btnChon);

        rightPanel.add(detailContent, BorderLayout.CENTER);
        split.setRightComponent(rightPanel);

        loadGrid();
    }

    private void loadGrid() {
        gridPanel.removeAll();
        List<Combo> list = dao.getAll();
        gridPanel.setLayout(new GridLayout(0, 2, 15, 15));

        for (Combo c : list) {
            JPanel card = new JPanel(new BorderLayout(5, 5));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Ảnh
            JLabel imgLabel = new JLabel();
            imgLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imgLabel.setPreferredSize(new Dimension(90, 150)); // tỉ lệ 3:5
            if (c.getAnh() != null && !c.getAnh().isEmpty()) {
                File f = new File("img/" + c.getAnh());
                if (f.exists()) {
                    ImageIcon ic = new ImageIcon(f.getAbsolutePath());
                    imgLabel.setIcon(new ImageIcon(ic.getImage().getScaledInstance(90, 150, Image.SCALE_SMOOTH)));
                }
            }
            if (imgLabel.getIcon() == null) {
                imgLabel.setText("🎁");
                imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
            }

            // Thông tin
            JPanel infoPanel = new JPanel(new GridLayout(0, 1, 0, 2));
            infoPanel.setBackground(Color.WHITE);
            infoPanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 6, 8));

            JLabel lTen = new JLabel(c.getTen(), SwingConstants.CENTER);
            lTen.setFont(new Font("Arial", Font.BOLD, 13));

            JLabel lGia = new JLabel(String.format("%,.0f đ", c.getGia()), SwingConstants.CENTER);
            lGia.setForeground(new Color(200, 0, 0));
            lGia.setFont(new Font("Arial", Font.PLAIN, 12));

            infoPanel.add(lTen);
            infoPanel.add(lGia);

            if (c.getGioChoi() > 0) {
                JLabel lGio = new JLabel("⏱ +" + c.getGioChoi() + " giờ chơi", SwingConstants.CENTER);
                lGio.setForeground(new Color(0, 130, 0));
                lGio.setFont(new Font("Arial", Font.BOLD, 11));
                infoPanel.add(lGio);
            }

            card.add(imgLabel, BorderLayout.NORTH);
            card.add(infoPanel, BorderLayout.CENTER);

            // Highlight khi click
            card.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    comboDangChon = c;
                    hienThiChiTiet(c);
                    for (Component comp : gridPanel.getComponents())
                        comp.setBackground(Color.WHITE);
                    card.setBackground(new Color(255, 230, 230));
                }
                public void mouseEntered(MouseEvent e) {
                    if (comboDangChon == null || comboDangChon.getMa() != c.getMa())
                        card.setBackground(new Color(255, 245, 245));
                }
                public void mouseExited(MouseEvent e) {
                    if (comboDangChon == null || comboDangChon.getMa() != c.getMa())
                        card.setBackground(Color.WHITE);
                }
            });

            gridPanel.add(card);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    private void hienThiChiTiet(Combo c) {
        lblTen.setText(c.getTen());
        lblGia.setText(String.format("%,.0f đ", c.getGia()));
        lblGio.setText(c.getGioChoi() > 0 ? "⏱ +" + c.getGioChoi() + " giờ chơi miễn phí" : " ");

        // Scale ảnh theo khung
        if (c.getAnh() != null && !c.getAnh().isEmpty()) {
            File f = new File("img/" + c.getAnh());
            if (f.exists()) {
                // Tỉ lệ 3:5 (portrait): tính chiều cao từ chiều rộng khung
                int w = Math.max(lblPreviewAnh.getParent().getWidth() - 50, 180);
                w = Math.min(w, 240); // giới hạn max width
                int h = (int)(w * 5.0 / 3.0);
                ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                lblPreviewAnh.setIcon(new ImageIcon(icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH)));
                lblPreviewAnh.setText("");
                btnChon.setVisible(true);
                return;
            }
        }
        lblPreviewAnh.setIcon(null);
        lblPreviewAnh.setText("Không có ảnh");
        btnChon.setVisible(true);
    }

    private void muaCombo(Combo c) {
        double soDuHienTai = getSoDuTuDB();
        if (soDuHienTai < c.getGia()) {
            JOptionPane.showMessageDialog(this,
                String.format("Số dư không đủ!\nCần: %,.0f đ  |  Còn: %,.0f đ",
                              c.getGia(), soDuHienTai),
                "Không đủ tiền", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String thongBaoGio = c.getGioChoi() > 0
            ? String.format("\n(+%d giờ chơi sẽ được cộng vào tài khoản)", c.getGioChoi())
            : "";

        int confirm = JOptionPane.showConfirmDialog(this,
            String.format("Mua combo \"%s\"?\nGiá: %,.0f đ%s", c.getTen(), c.getGia(), thongBaoGio),
            "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sqlPhien = "SELECT MaPhien FROM PHIENCHOI WHERE MaKH = ? AND ThoiGianKetThuc IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlPhien)) {
            ps.setInt(1, kh.getMaKH());
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "Không tìm thấy phiên chơi!");
                return;
            }
            int maPhien = rs.getInt("MaPhien");

            // Ghi CHITIETDICHVU
            String sqlInsert = "INSERT INTO CHITIETDICHVU (MaPhien, MaDV, SoLuong, ThanhTien) VALUES (?, ?, 1, ?)";
            try (PreparedStatement ps2 = conn.prepareStatement(sqlInsert)) {
                ps2.setInt(1, maPhien);
                ps2.setInt(2, c.getMa());
                ps2.setDouble(3, c.getGia());
                ps2.executeUpdate();
            }

            // Trừ SoDu + Cộng GioConLai (phút)
            int phutThem = c.getGioChoi() * 60;
            String sqlUpdate = "UPDATE KHACHHANG SET SoDu = SoDu - ?, GioConLai = GioConLai + ? WHERE MaKH = ?";
            try (PreparedStatement ps3 = conn.prepareStatement(sqlUpdate)) {
                ps3.setDouble(1, c.getGia());
                ps3.setInt(2, phutThem);
                ps3.setInt(3, kh.getMaKH());
                ps3.executeUpdate();
            }

            kh.setCombo(c.getTen(), c.getGia());
            kh.setSoDu(soDuHienTai - c.getGia());

            String thongBaoKQ = c.getGioChoi() > 0
                ? String.format("Đã mua combo \"%s\"!\nSố dư còn: %,.0f đ\n+%d giờ chơi đã được cộng!",
                                c.getTen(), kh.getSoDu(), c.getGioChoi())
                : String.format("Đã mua combo \"%s\"!\nSố dư còn: %,.0f đ", c.getTen(), kh.getSoDu());

            JOptionPane.showMessageDialog(this, thongBaoKQ, "Thành công", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi mua combo!");
        }
    }

    private double getSoDuTuDB() {
        String sql = "SELECT SoDu FROM KHACHHANG WHERE MaKH = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kh.getMaKH());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }
}
