package UI;

import QuanLyQuanNetB.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.*;
import java.util.*;
import java.util.Date;

@SuppressWarnings("unused")
public class KhuyenMaiPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private QuanLyQuanNet ql;
    private JTextField txtTen, txtPhanTram, txtStart, txtEnd;
    private JLabel lblInfo;
    private DefaultTableModel model;
    private JTextField txtGiaGio;
    private JLabel lblGiaHienTai;

    public KhuyenMaiPanel(QuanLyQuanNet ql) {
        this.ql = ql;
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ===== PANEL GIÁ GIỜ =====
        JPanel giaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        giaPanel.setBackground(new Color(255, 245, 245));
        giaPanel.setBorder(BorderFactory.createTitledBorder("Cài đặt giá tiền/giờ"));

        lblGiaHienTai = new JLabel("Hiện tại: đang tải...");
        lblGiaHienTai.setFont(new Font("Arial", Font.BOLD, 13));
        lblGiaHienTai.setForeground(new Color(200, 0, 0));

        txtGiaGio = new JTextField("", 8);

        JButton btnLuuGia = new JButton("💾 Lưu giá");
        btnLuuGia.setBackground(new Color(200, 0, 0));
        btnLuuGia.setForeground(Color.WHITE);
        btnLuuGia.setFocusPainted(false);
        btnLuuGia.setBorderPainted(false);
        btnLuuGia.setEnabled(false);

        giaPanel.add(lblGiaHienTai);
        giaPanel.add(new JLabel("  →  Giá mới (đ/giờ):"));
        giaPanel.add(txtGiaGio);
        giaPanel.add(btnLuuGia);
        add(giaPanel, BorderLayout.NORTH);

        // ===== PANEL KHUYẾN MÃI =====
        JPanel kmPanel = new JPanel(new BorderLayout());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        txtStart    = new JTextField(8);
        txtEnd      = new JTextField(8);
        txtTen      = new JTextField(10);
        txtPhanTram = new JTextField(5);

        SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy");
        txtStart.setText(sdf.format(new Date()));

        JButton btnApDung = new JButton("Áp dụng");
        btnApDung.setBackground(new Color(192, 0, 0));
        btnApDung.setForeground(Color.WHITE);
        btnApDung.setFocusPainted(false);

        JButton btnXoa = new JButton("🗑 Xóa KM đã chọn");
        btnXoa.setBackground(new Color(100, 100, 100));
        btnXoa.setForeground(Color.WHITE);
        btnXoa.setFocusPainted(false);
        btnXoa.setBorderPainted(false);

        top.add(new JLabel("Từ ngày:")); top.add(txtStart);
        top.add(new JLabel("Đến ngày:")); top.add(txtEnd);
        top.add(new JLabel("Tên KM:")); top.add(txtTen);
        top.add(new JLabel("%:")); top.add(txtPhanTram);
        top.add(btnApDung);
        top.add(btnXoa);
        kmPanel.add(top, BorderLayout.NORTH);

        lblInfo = new JLabel("Chưa có khuyến mãi đang áp dụng");
        lblInfo.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        lblInfo.setForeground(new Color(150, 150, 150));
        kmPanel.add(lblInfo, BorderLayout.CENTER);

        model = new DefaultTableModel(
            new String[]{"Mã KM", "Tên KM", "%", "Ngày bắt đầu", "Ngày kết thúc", "Trạng thái"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        // Ẩn cột Mã KM (dùng nội bộ)
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        kmPanel.add(new JScrollPane(table), BorderLayout.SOUTH);
        add(kmPanel, BorderLayout.CENTER);

        // ===== EVENTS =====
        btnLuuGia.addActionListener(e -> luuGiaGio());
        btnApDung.addActionListener(e -> apDung());
        btnXoa.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Chọn một KM để xóa!"); return; }
            int maKM = (int) model.getValueAt(row, 0);
            xoaKhuyenMai(maKM, row);
        });

        // Load giá giờ từ DB trên luồng nền
        new SwingWorker<Double, Void>() {
            @Override protected Double doInBackground() { return DBConnection.getGiaGio(); }
            @Override protected void done() {
                try {
                    double gia = get();
                    lblGiaHienTai.setText(String.format("Hiện tại: %,.0f đ/giờ", gia));
                    txtGiaGio.setText(String.valueOf((int) gia));
                    btnLuuGia.setEnabled(true);
                } catch (Exception ex) {
                    lblGiaHienTai.setText("Hiện tại: lỗi tải giá");
                    btnLuuGia.setEnabled(true);
                }
            }
        }.execute();

        // Load danh sách KM từ DB
        loadKhuyenMaiFromDB();
    }

    // ===== LOAD KHUYẾN MÃI TỪ DB =====
    private void loadKhuyenMaiFromDB() {
        new SwingWorker<java.util.List<Object[]>, Void>() {
            @Override
            protected java.util.List<Object[]> doInBackground() {
                java.util.List<Object[]> rows = new java.util.ArrayList<>();
                String sql = "SELECT MaKM, TenKM, GiamGia, NgayBatDau, NgayKetThuc " +
                             "FROM KHUYENMAI WHERE IsDeleted = 0 OR IsDeleted IS NULL " +
                             "ORDER BY NgayBatDau DESC";
                SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy");
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Date bd = rs.getTimestamp("NgayBatDau");
                        Date kt = rs.getTimestamp("NgayKetThuc");
                        boolean dangAp = bd != null && kt != null &&
                                         !new Date().before(bd) && !new Date().after(kt);
                        String trangThai = (bd == null || kt == null) ? "Không rõ"
                                         : (new Date().after(kt) ? "Hết hạn"
                                         : (dangAp ? "✅ Đang áp dụng" : "Chưa đến hạn"));
                        rows.add(new Object[]{
                            rs.getInt("MaKM"),
                            rs.getString("TenKM"),
                            rs.getDouble("GiamGia") + "%",
                            bd != null ? sdf.format(bd) : "",
                            kt != null ? sdf.format(kt) : "",
                            trangThai
                        });
                        // Nếu đang áp dụng, set vào ql
                        if (dangAp) {
                            java.util.Calendar c1 = java.util.Calendar.getInstance(); c1.setTime(bd);
                            java.util.Calendar c2 = java.util.Calendar.getInstance(); c2.setTime(kt);
                            ql.taoKhuyenMai(
                                c1.get(java.util.Calendar.DAY_OF_MONTH),
                                c1.get(java.util.Calendar.MONTH)+1,
                                c1.get(java.util.Calendar.YEAR),
                                c2.get(java.util.Calendar.DAY_OF_MONTH),
                                c2.get(java.util.Calendar.MONTH)+1,
                                c2.get(java.util.Calendar.YEAR),
                                rs.getDouble("GiamGia")
                            );
                        }
                    }
                } catch (Exception e) { e.printStackTrace(); }
                return rows;
            }

            @Override
            protected void done() {
                try {
                    model.setRowCount(0);
                    boolean coAngDung = false;
                    for (Object[] row : get()) {
                        model.addRow(row);
                        if (String.valueOf(row[5]).contains("Đang áp dụng")) {
                            lblInfo.setText("✅ Đang áp dụng: " + row[1] + " | Giảm: " + row[2]);
                            lblInfo.setForeground(new Color(0, 130, 0));
                            coAngDung = true;
                        }
                    }
                    if (!coAngDung) {
                        lblInfo.setText("Chưa có khuyến mãi đang áp dụng");
                        lblInfo.setForeground(new Color(150, 150, 150));
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    // ===== LƯU GIÁ GIỜ =====
    private void luuGiaGio() {
        double gia;
        try {
            gia = Double.parseDouble(txtGiaGio.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Giá phải là số!"); return;
        }
        if (gia <= 0) { JOptionPane.showMessageDialog(this, "Giá phải lớn hơn 0!"); return; }
        final double giaFinal = gia;
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                String sql = "UPDATE CAUHINH SET GiaTri = ? WHERE MaConfig = 'GIA_GIO'";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setDouble(1, giaFinal);
                    ps.executeUpdate();
                    return true;
                } catch (Exception ex) { ex.printStackTrace(); return false; }
            }
            @Override
            protected void done() {
                try {
                    if (get()) {
                        lblGiaHienTai.setText(String.format("Hiện tại: %,.0f đ/giờ", giaFinal));
                        JOptionPane.showMessageDialog(KhuyenMaiPanel.this,
                            String.format("Đã cập nhật giá: %,.0f đ/giờ", giaFinal),
                            "Thành công", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(KhuyenMaiPanel.this, "Lỗi khi lưu giá!");
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        }.execute();
    }

    // ===== ÁP DỤNG KHUYẾN MÃI — LƯU VÀO DB =====
    private void apDung() {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy");
            Date d1 = sdf.parse(txtStart.getText().trim());
            Date d2 = sdf.parse(txtEnd.getText().trim());
            String ten = txtTen.getText().trim();
            if (ten.isEmpty()) { JOptionPane.showMessageDialog(this, "Nhập tên khuyến mãi!"); return; }
            double pt = Double.parseDouble(txtPhanTram.getText().trim());
            if (pt <= 0 || pt > 100) { JOptionPane.showMessageDialog(this, "% phải từ 1 đến 100!"); return; }
            if (d2.before(d1)) { JOptionPane.showMessageDialog(this, "Ngày kết thúc phải sau ngày bắt đầu!"); return; }

            final Date fd1 = d1, fd2 = d2;
            final String fTen = ten;
            final double fPt = pt;

            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() {
                    String sql = "INSERT INTO KHUYENMAI (TenKM, GiamGia, NgayBatDau, NgayKetThuc, IsDeleted) " +
                                 "VALUES (?, ?, ?, ?, 0)";
                    try (Connection conn = DBConnection.getConnection();
                         PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, fTen);
                        ps.setDouble(2, fPt);
                        ps.setTimestamp(3, new Timestamp(fd1.getTime()));
                        ps.setTimestamp(4, new Timestamp(fd2.getTime()));
                        ps.executeUpdate();
                        return true;
                    } catch (Exception ex) { ex.printStackTrace(); return false; }
                }

                @Override
                protected void done() {
                    try {
                        if (get()) {
                            // Cập nhật ql nếu KM đang trong thời hạn
                            java.util.Calendar c1 = java.util.Calendar.getInstance(); c1.setTime(fd1);
                            java.util.Calendar c2 = java.util.Calendar.getInstance(); c2.setTime(fd2);
                            ql.taoKhuyenMai(
                                c1.get(java.util.Calendar.DAY_OF_MONTH), c1.get(java.util.Calendar.MONTH)+1, c1.get(java.util.Calendar.YEAR),
                                c2.get(java.util.Calendar.DAY_OF_MONTH), c2.get(java.util.Calendar.MONTH)+1, c2.get(java.util.Calendar.YEAR),
                                fPt
                            );
                            JOptionPane.showMessageDialog(KhuyenMaiPanel.this,
                                "Đã lưu khuyến mãi \"" + fTen + "\" vào hệ thống!",
                                "Thành công", JOptionPane.INFORMATION_MESSAGE);
                            loadKhuyenMaiFromDB(); // Refresh bảng
                        } else {
                            JOptionPane.showMessageDialog(KhuyenMaiPanel.this, "Lỗi lưu khuyến mãi!");
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }.execute();

        } catch (ParseException pe) {
            JOptionPane.showMessageDialog(this, "Sai định dạng ngày, dùng d/M/yyyy (VD: 1/4/2026)");
        } catch (NumberFormatException ne) {
            JOptionPane.showMessageDialog(this, "% khuyến mãi phải là số!");
        }
    }

    // ===== XÓA MỀM KHUYẾN MÃI =====
    private void xoaKhuyenMai(int maKM, int rowIndex) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Xóa khuyến mãi này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                String sql = "UPDATE KHUYENMAI SET IsDeleted = 1 WHERE MaKM = ?";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, maKM);
                    ps.executeUpdate();
                    return true;
                } catch (Exception ex) { ex.printStackTrace(); return false; }
            }
            @Override
            protected void done() {
                try {
                    if (get()) loadKhuyenMaiFromDB();
                    else JOptionPane.showMessageDialog(KhuyenMaiPanel.this, "Lỗi xóa!");
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        }.execute();
    }
}
