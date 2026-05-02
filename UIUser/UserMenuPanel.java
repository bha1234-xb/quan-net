package UIUser;

import QuanLyQuanNetB.DBConnection;
import QuanLyQuanNetB.KhachHang;
import QuanLyQuanNetB.MonAn;
import QuanLyQuanNetB.MonAnDAO;
import javax.swing.Timer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserMenuPanel extends JPanel {

    private MonAnDAO dao = new MonAnDAO();
    private KhachHang kh;
    private List<MonAn> gioHang = new ArrayList<>();
    private DefaultTableModel billModel;
    private JLabel lblTong;

    public UserMenuPanel(KhachHang kh) {
        this.kh = kh;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Menu món");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 10));
        add(title, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(750);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        // ===== LƯỚI MÓN =====
        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        grid.setBackground(new Color(248, 248, 248));
        grid.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (MonAn m : dao.getAll()) {
            JPanel card = new JPanel(new BorderLayout(5, 5));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

            // Ảnh
            JLabel lblAnh = new JLabel();
            lblAnh.setHorizontalAlignment(SwingConstants.CENTER);
            lblAnh.setPreferredSize(new Dimension(120, 100));
            if (m.getAnh() != null && !m.getAnh().isEmpty()) {
                File f = new File("img/" + m.getAnh());
                if (f.exists()) {
                    ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                    lblAnh.setIcon(new ImageIcon(icon.getImage().getScaledInstance(120, 100, Image.SCALE_SMOOTH)));
                } else {
                    lblAnh.setText("🍽"); lblAnh.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
                }
            } else {
                lblAnh.setText("🍽"); lblAnh.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
            }

            // Tên + Giá
            JLabel lblTen = new JLabel(m.getTen(), SwingConstants.CENTER);
            lblTen.setFont(new Font("Arial", Font.BOLD, 13));
            lblTen.setBorder(BorderFactory.createEmptyBorder(5, 5, 2, 5));

            JLabel lblGia = new JLabel(String.format("%,.0f đ", m.getGia()), SwingConstants.CENTER);
            lblGia.setForeground(Color.RED);
            lblGia.setFont(new Font("Arial", Font.PLAIN, 13));

            JPanel centerInfo = new JPanel(new GridLayout(2, 1));
            centerInfo.setBackground(Color.WHITE);
            centerInfo.add(lblTen);
            centerInfo.add(lblGia);

            // Nút thêm
            JButton btnChon = new JButton("+ Thêm");
            btnChon.setBackground(new Color(200, 0, 0));
            btnChon.setForeground(Color.WHITE);
            btnChon.setFocusPainted(false);
            btnChon.setBorderPainted(false);
            btnChon.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnChon.addActionListener(e -> {
                gioHang.add(m);
                capNhatHoaDon();
                btnChon.setText("✓ Đã thêm");
                Timer t = new Timer(800, ev -> btnChon.setText("+ Thêm"));
                t.setRepeats(false);
                t.start();
            });

            card.add(lblAnh, BorderLayout.NORTH);
            card.add(centerInfo, BorderLayout.CENTER);
            card.add(btnChon, BorderLayout.SOUTH);
            grid.add(card);
        }
        split.setLeftComponent(new JScrollPane(grid));

        // ===== GIỎ HÀNG =====
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);

        JLabel lblBillTitle = new JLabel("Giỏ hàng", SwingConstants.CENTER);
        lblBillTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblBillTitle.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        right.add(lblBillTitle, BorderLayout.NORTH);

        billModel = new DefaultTableModel(new String[]{"Món", "Giá"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable billTable = new JTable(billModel);
        billTable.setRowHeight(26);
        right.add(new JScrollPane(billTable), BorderLayout.CENTER);

        JPanel bottomRight = new JPanel(new BorderLayout(5, 5));
        bottomRight.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomRight.setBackground(Color.WHITE);

        lblTong = new JLabel("Tổng: 0 đ", SwingConstants.CENTER);
        lblTong.setFont(new Font("Arial", Font.BOLD, 15));
        lblTong.setForeground(new Color(200, 0, 0));

        JButton btnXoa = new JButton("Xóa món cuối");
        btnXoa.setFocusPainted(false);
        btnXoa.addActionListener(e -> {
            if (!gioHang.isEmpty()) {
                gioHang.remove(gioHang.size() - 1);
                capNhatHoaDon();
            }
        });

        JButton btnOrder = new JButton("📤 Gọi món");
        btnOrder.setBackground(new Color(200, 0, 0));
        btnOrder.setForeground(Color.WHITE);
        btnOrder.setFont(new Font("Arial", Font.BOLD, 14));
        btnOrder.setFocusPainted(false);
        btnOrder.setBorderPainted(false);
        btnOrder.setPreferredSize(new Dimension(0, 45));
        btnOrder.addActionListener(e -> goiMon());

        bottomRight.add(lblTong, BorderLayout.NORTH);
        bottomRight.add(btnXoa, BorderLayout.CENTER);
        bottomRight.add(btnOrder, BorderLayout.SOUTH);
        right.add(bottomRight, BorderLayout.SOUTH);

        split.setRightComponent(right);
    }

    // ===== GỌI MÓN =====
    private void goiMon() {
        if (gioHang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa chọn món nào!");
            return;
        }

        double tongGio = gioHang.stream().mapToDouble(MonAn::getGia).sum();
        double soDuHienTai = getSoDuTuDB();

        if (soDuHienTai < tongGio) {
            JOptionPane.showMessageDialog(this,
                String.format("Số dư không đủ!\nCần: %,.0f đ  |  Còn: %,.0f đ", tongGio, soDuHienTai),
                "Không đủ tiền", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int maPhien = getMaPhien();
        if (maPhien == -1) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy phiên chơi!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            // Ghi món vào CHITIETDICHVU
            String sqlInsert = "INSERT INTO CHITIETDICHVU (MaPhien, MaDV, SoLuong, ThanhTien) VALUES (?, ?, 1, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                for (MonAn m : gioHang) {
                    ps.setInt(1, maPhien);
                    ps.setInt(2, m.getMa());
                    ps.setDouble(3, m.getGia());
                    ps.addBatch();
                    kh.themMon(m);
                }
                ps.executeBatch();
            }
            // Trừ SoDu
            String sqlTru = "UPDATE KHACHHANG SET SoDu = SoDu - ? WHERE MaKH = ?";
            try (PreparedStatement ps2 = conn.prepareStatement(sqlTru)) {
                ps2.setDouble(1, tongGio);
                ps2.setInt(2, kh.getMaKH());
                ps2.executeUpdate();
            }
            kh.setSoDu(soDuHienTai - tongGio);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi gọi món!");
            return;
        }

        JOptionPane.showMessageDialog(this,
            String.format("Đã gọi %d món! Đã trừ %,.0f đ\nSố dư còn: %,.0f đ",
                          gioHang.size(), tongGio, kh.getSoDu()));
        gioHang.clear();
        capNhatHoaDon();
    }

    private void capNhatHoaDon() {
        billModel.setRowCount(0);
        double tong = 0;
        Map<String, Integer> sl = new LinkedHashMap<>();
        Map<String, Double> gia = new LinkedHashMap<>();
        for (MonAn m : gioHang) {
            sl.put(m.getTen(), sl.getOrDefault(m.getTen(), 0) + 1);
            gia.put(m.getTen(), m.getGia());
        }
        for (String ten : sl.keySet()) {
            int s = sl.get(ten);
            double g = gia.get(ten);
            double tt = s * g;
            tong += tt;
            billModel.addRow(new Object[]{ten + " x" + s, String.format("%,.0f đ", tt)});
        }
        lblTong.setText(String.format("Tổng: %,.0f đ", tong));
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

    private int getMaPhien() {
        String sql = "SELECT MaPhien FROM PHIENCHOI WHERE MaKH = ? AND ThoiGianKetThuc IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kh.getMaKH());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return -1;
    }
}