package UI;

import javax.swing.Timer;
import QuanLyQuanNetB.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.sql.*;
import java.util.*;

import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.*;

public class MayPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private JPanel gridPanel;
    private QuanLyQuanNet ql;
    private MayTinh mayDangChon = null;

    private JLabel lblTenMay;
    private JLabel lblKhachInfo;
    private JTable billTable;
    private DefaultTableModel billModel;
    private JLabel lblTong, lblGiamGia, lblThanhTien;

    public MayPanel(QuanLyQuanNet ql) {
        this.ql = ql;
        setLayout(new BorderLayout());

        // ===== TOP =====
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBackground(new Color(245, 245, 245));

        JButton btnThemMay   = new JButton("+ Thêm máy");
        JButton btnChuyenMay = new JButton("⇄ Chuyển máy");
        JButton btnLamMoi    = new JButton("🔄 Làm mới");
        JButton btnXoaMay    = new JButton("🗑 Xóa máy"); 

        Style.styleButtonRed(btnThemMay);
        Style.styleButtonRed(btnChuyenMay);
        btnLamMoi.setFocusPainted(false); 
        btnXoaMay.setBackground(new Color(100, 100, 100));  
        btnXoaMay.setForeground(Color.WHITE);             
        btnXoaMay.setFocusPainted(false);                  
        btnXoaMay.setBorderPainted(false);

        top.add(btnChuyenMay);
        top.add(btnThemMay);
        top.add(btnXoaMay);
        top.add(btnLamMoi);
        add(top, BorderLayout.NORTH);

        // ===== SPLIT =====
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(650);
        add(split, BorderLayout.CENTER);

        // ===== LEFT — LƯỚI MÁY =====
        gridPanel = new JPanel();
        gridPanel.setBackground(Color.WHITE);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        split.setLeftComponent(new JScrollPane(gridPanel));

        // ===== RIGHT — THÔNG TIN =====
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(255, 245, 245));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        lblTenMay = new JLabel("Chọn máy", SwingConstants.CENTER);
        lblTenMay.setFont(new Font("Arial", Font.BOLD, 18));
        lblTenMay.setForeground(Color.RED);
        lblTenMay.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblKhachInfo = new JLabel(" ");
        lblKhachInfo.setFont(new Font("Arial", Font.PLAIN, 13));
        lblKhachInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        infoPanel.add(lblTenMay);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(lblKhachInfo);
        right.add(infoPanel, BorderLayout.NORTH);

        String[] col = {"Dịch vụ", "SL", "Thành tiền"};
        billModel = new DefaultTableModel(col, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        billTable = new JTable(billModel);
        billTable.setRowHeight(26);
        billTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        right.add(new JScrollPane(billTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(5, 1, 5, 5));
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        bottom.setBackground(Color.WHITE);

        lblTong      = new JLabel("Tổng: 0 VNĐ");
        lblGiamGia   = new JLabel("KM: 0 VNĐ");
        lblThanhTien = new JLabel("Thanh toán: 0 VNĐ");
        lblTong.setFont(new Font("Arial", Font.PLAIN, 13));
        lblGiamGia.setFont(new Font("Arial", Font.PLAIN, 13));
        lblThanhTien.setFont(new Font("Arial", Font.BOLD, 14));
        lblThanhTien.setForeground(Color.RED);

        JButton btnInHoaDon  = new JButton("🖨 In hóa đơn");
        JButton btnThanhToan = new JButton("✅ Xác nhận dịch vụ");

        Style.styleButtonRed(btnInHoaDon);
        Style.styleButtonRed(btnThanhToan);

        bottom.add(lblTong);
        bottom.add(lblGiamGia);
        bottom.add(lblThanhTien);
        bottom.add(btnInHoaDon);
        bottom.add(btnThanhToan);
        right.add(bottom, BorderLayout.SOUTH);

        split.setRightComponent(right);

        loadMay();

        // ===== EVENT =====
        btnChuyenMay.addActionListener(e -> chuyenMay());
        btnThemMay.addActionListener(e -> themMay());
        btnLamMoi.addActionListener(e -> refresh());     
        btnXoaMay.addActionListener(e -> xoaMay());

        btnInHoaDon.addActionListener(e -> {
            if (mayDangChon == null) {
                JOptionPane.showMessageDialog(null, "Chọn máy trước!");
                return;
            }
            KhachHang kh = getKhachCuaMayTuSQL(mayDangChon.getSoMay());
            if (kh != null) xuatPDF(kh);
            else JOptionPane.showMessageDialog(null, "Máy này không có khách!");
        });

        btnThanhToan.addActionListener(e -> {
    if (mayDangChon == null) {
        JOptionPane.showMessageDialog(null, "Chọn máy trước!");
        return;
    }
    // Lấy khách + đếm món trên luồng nền để tránh lag
    final int soMayChon = mayDangChon.getSoMay();
    btnThanhToan.setEnabled(false);

    new SwingWorker<int[], Void>() {
        KhachHang khResult = null;

        @Override
        protected int[] doInBackground() {
            khResult = getKhachCuaMayTuSQL(soMayChon);
            if (khResult == null) return new int[]{-1, 0};

            int soMonChuaXN = 0;
            String sqlDem = "SELECT COUNT(*) FROM CHITIETDICHVU CT " +
                            "JOIN PHIENCHOI PC ON CT.MaPhien = PC.MaPhien " +
                            "WHERE PC.MaKH = ? AND PC.ThoiGianKetThuc IS NULL " +
                            "AND CT.DaXacNhan = 0";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlDem)) {
                ps.setInt(1, khResult.getMaKH());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) soMonChuaXN = rs.getInt(1);
            } catch (Exception ex) { ex.printStackTrace(); }
            return new int[]{khResult.getMaKH(), soMonChuaXN};
        }

        @Override
        protected void done() {
            btnThanhToan.setEnabled(true);
            try {
                int[] res = get();
                if (res[0] == -1) {
                    JOptionPane.showMessageDialog(MayPanel.this, "Máy này không có khách!");
                    return;
                }
                int soMonChuaXN = res[1];
                if (soMonChuaXN == 0) {
                    JOptionPane.showMessageDialog(MayPanel.this,
                        "Không có dịch vụ mới cần xác nhận cho " + khResult.getTenKH(),
                        "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(MayPanel.this,
                    "Xác nhận " + soMonChuaXN + " dịch vụ cho " + khResult.getTenKH() + "?",
                    "Xác nhận dịch vụ", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;

                // Update DB trên luồng nền
                final KhachHang khFinal = khResult;
                final int soMonFinal = soMonChuaXN;
                new SwingWorker<Boolean, Void>() {
                    @Override
                    protected Boolean doInBackground() {
                        String sqlXN = "UPDATE CT SET CT.DaXacNhan = 1 " +
                                       "FROM CHITIETDICHVU CT " +
                                       "JOIN PHIENCHOI PC ON CT.MaPhien = PC.MaPhien " +
                                       "WHERE PC.MaKH = ? AND PC.ThoiGianKetThuc IS NULL " +
                                       "AND CT.DaXacNhan = 0";
                        try (Connection conn = DBConnection.getConnection();
                             PreparedStatement ps = conn.prepareStatement(sqlXN)) {
                            ps.setInt(1, khFinal.getMaKH());
                            ps.executeUpdate();
                            return true;
                        } catch (Exception ex) { ex.printStackTrace(); return false; }
                    }

                    @Override
                    protected void done() {
                        try {
                            if (get()) {
                                JOptionPane.showMessageDialog(MayPanel.this,
                                    "Đã xác nhận " + soMonFinal + " dịch vụ cho " + khFinal.getTenKH() + "!",
                                    "Thành công", JOptionPane.INFORMATION_MESSAGE);
                                hienThiHoaDon(mayDangChon, khFinal);
                            } else {
                                JOptionPane.showMessageDialog(MayPanel.this, "Lỗi xác nhận!");
                            }
                        } catch (Exception ex) { ex.printStackTrace(); }
                    }
                }.execute();
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }.execute();
});

        // Auto refresh lưới máy mỗi 10 giây — dùng SwingWorker tránh block EDT
        Timer autoRefresh = new Timer(10000, e -> {
            new SwingWorker<List<Integer>, Void>() {
                @Override
                protected List<Integer> doInBackground() {
                    return getMayDangDungTuSQL();
                }
                @Override
                protected void done() {
                    loadMay(); // loadMay() vẫn cần chạy trên EDT để cập nhật UI
                }
            }.execute();
        });
        autoRefresh.start();

        // Refresh bảng dịch vụ bên phải mỗi 5 giây — dùng SwingWorker tránh lag khi gõ chữ
        Timer autoRefreshHoaDon = new Timer(5000, e -> {
            if (mayDangChon == null) return;
            final int soMay = mayDangChon.getSoMay();
            new SwingWorker<KhachHang, Void>() {
                @Override
                protected KhachHang doInBackground() {
                    return getKhachCuaMayTuSQL(soMay);
                }
                @Override
                protected void done() {
                    try {
                        if (mayDangChon != null && mayDangChon.getSoMay() == soMay) {
                            hienThiHoaDon(mayDangChon, get());
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                }
            }.execute();
        });
        autoRefreshHoaDon.start();
    }

    // ===== LẤY DANH SÁCH MÁY ĐANG DÙNG TỪ SQL =====
    private List<Integer> getMayDangDungTuSQL() {
        List<Integer> list = new ArrayList<>();
        String sql = "SELECT MaMay FROM PHIENCHOI WHERE ThoiGianKetThuc IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getInt("MaMay"));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    // ===== LẤY THÔNG TIN KHÁCH CỦA MÁY TỪ SQL =====
    private KhachHang getKhachCuaMayTuSQL(int maMay) {
        String sql = "SELECT KH.*, PC.MaPhien FROM KHACHHANG KH " +
                     "JOIN PHIENCHOI PC ON KH.MaKH = PC.MaKH " +
                     "WHERE PC.MaMay = ? AND PC.ThoiGianKetThuc IS NULL AND KH.IsDeleted = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maMay);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                KhachHang kh = new KhachHang(
                    rs.getInt("MaKH"),
                    rs.getString("TenKH"),
                    maMay,
                    rs.getString("SoDienThoai"),
                    rs.getString("TenDangNhap"),
                    rs.getString("MatKhau"),
                    rs.getDouble("SoDu")
                );
                kh.setEmail(rs.getString("Email"));
                return kh;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
    // ===== LOAD LƯỚI MÁY =====
    public void loadMay() {
        gridPanel.removeAll();
        gridPanel.setLayout(new GridLayout(0, 4, 15, 15));

        // Load từ SQL — nhận biết cả khách đăng nhập từ user app
        List<Integer> mayDangDung = getMayDangDungTuSQL();

        for (MayTinh may : ql.getDanhSachMay()) {

            boolean dangDung = mayDangDung.contains(may.getSoMay());

            JButton btn = new JButton();
            btn.setLayout(new BoxLayout(btn, BoxLayout.Y_AXIS));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Arial", Font.BOLD, 14));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel lbTen = new JLabel(may.getTenMay(), SwingConstants.CENTER);
            lbTen.setForeground(Color.WHITE);
            lbTen.setFont(new Font("Arial", Font.BOLD, 14));
            lbTen.setAlignmentX(Component.CENTER_ALIGNMENT);

            if (dangDung) {
                btn.setBackground(new Color(200, 0, 0));
                // Lấy tên khách từ SQL để hiện lên nút
                KhachHang kh = getKhachCuaMayTuSQL(may.getSoMay());
                JLabel lbKhach = new JLabel(kh != null ? kh.getTenKH() : "Đang dùng", SwingConstants.CENTER);
                lbKhach.setForeground(new Color(255, 200, 200));
                lbKhach.setFont(new Font("Arial", Font.ITALIC, 11));
                lbKhach.setAlignmentX(Component.CENTER_ALIGNMENT);
                btn.add(Box.createVerticalGlue());
                btn.add(lbTen);
                btn.add(lbKhach);
                btn.add(Box.createVerticalGlue());
            } else {
                btn.setBackground(new Color(0, 180, 0));
                btn.add(Box.createVerticalGlue());
                btn.add(lbTen);
                btn.add(Box.createVerticalGlue());
            }

            btn.addActionListener(e -> {
                mayDangChon = may;
                KhachHang kh = getKhachCuaMayTuSQL(may.getSoMay());
                hienThiHoaDon(may, kh);
            });

            gridPanel.add(btn);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    // ===== HIỂN THỊ HÓA ĐƠN =====
    private void hienThiHoaDon(MayTinh may, KhachHang kh) {
        billModel.setRowCount(0);

        if (kh == null) {
            lblTenMay.setText(may.getTenMay() + " — Trống");
            lblKhachInfo.setText(" ");
            lblTong.setText("Tổng: 0 VNĐ");
            lblGiamGia.setText("KM: 0 VNĐ");
            lblThanhTien.setText("Thanh toán: 0 VNĐ");
            return;
        }

        lblTenMay.setText(may.getTenMay() + " — Đang sử dụng");
        lblKhachInfo.setText("KH: " + kh.getMaKH() + "  |  " + kh.getTenKH() +
                             "  |  SĐT: " + kh.getSoDienThoai());

        // Dùng SwingWorker để đọc DB ở luồng nền, tránh block UI
        final int maKH = kh.getMaKH();
        new SwingWorker<double[], Void>() {
            @Override
            protected double[] doInBackground() {
                double tongDoAn = 0;
                String sql = "SELECT DV.TenDV, CT.SoLuong, CT.ThanhTien " +
                             "FROM CHITIETDICHVU CT " +
                             "JOIN DICHVU DV ON CT.MaDV = DV.MaDV " +
                             "JOIN PHIENCHOI PC ON CT.MaPhien = PC.MaPhien " +
                             "WHERE PC.MaKH = ? AND PC.ThoiGianKetThuc IS NULL";
                java.util.List<Object[]> rows = new java.util.ArrayList<>();
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, maKH);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        String ten = rs.getString("TenDV");
                        int sl = rs.getInt("SoLuong");
                        double tt = rs.getDouble("ThanhTien") * sl;
                        tongDoAn += tt;
                        rowsCache.add(new Object[]{ten, sl, String.format("%,.0f đ", tt)});
                    }
                } catch (Exception e) { e.printStackTrace(); }

                double tienGio = getTienGioTuDB(maKH);
                double tongTien = tienGio + tongDoAn;

                // Tính khuyến mãi
                double giam = 0;
                KhuyenMai km = ql.getKhuyenMai();
                if (km != null && km.dangApDung()) {
                    giam = tongTien * (km.getPhanTram() / 100.0);
                }
                return new double[]{tongTien, giam};
            }

            private java.util.List<Object[]> rowsCache = new java.util.ArrayList<>();

            @Override
            protected void done() {
                try {
                    double[] result = get();
                    double tongTien = result[0];
                    double giam     = result[1];

                    billModel.setRowCount(0);
                    for (Object[] row : rowsCache) billModel.addRow(row);

                    lblTong.setText(String.format("Tổng: %,.0f VNĐ", tongTien));
                    if (giam > 0) {
                        KhuyenMai km = ql.getKhuyenMai();
                        lblGiamGia.setText(String.format("KM -%.0f%%: -%,.0f VNĐ",
                            km.getPhanTram(), giam));
                        lblGiamGia.setForeground(new Color(0, 140, 0));
                    } else {
                        lblGiamGia.setText("KM: 0 VNĐ");
                        lblGiamGia.setForeground(Color.BLACK);
                    }
                    lblThanhTien.setText(String.format("Thanh toán: %,.0f VNĐ", tongTien - giam));
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        }.execute();
    }

    // ===== THANH TOÁN =====
    private void thanhToan(KhachHang kh) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xác nhận thanh toán cho " + kh.getTenKH() + "?",
                "Thanh toán", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // Đóng phiên chơi trong SQL
            String sql = "UPDATE PHIENCHOI SET ThoiGianKetThuc = ? " +
                         "WHERE MaKH = ? AND MaMay = ? AND ThoiGianKetThuc IS NULL";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
                ps.setInt(2, kh.getMaKH());
                ps.setInt(3, mayDangChon.getSoMay());
                ps.executeUpdate();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi thanh toán!");
                return;
            }

            // Cập nhật RAM nếu có
            ql.getDanhSachKhachDangChoi().removeIf(k -> k.getMaKH() == kh.getMaKH());
            mayDangChon.setDangSuDung(false);

            JOptionPane.showMessageDialog(this, "Thanh toán thành công!");
            refresh();
        }
    }

    // ===== IN HÓA ĐƠN PDF =====
private void xuatPDF(KhachHang kh) {
    try {
        String filePath = "HoaDon_" + kh.getTenKH().replaceAll("\\s+", "_") 
                        + "_" + System.currentTimeMillis() + ".pdf";
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(filePath));
        document.open();

        Paragraph title = new Paragraph("HOA DON QUAN NET");
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(new Paragraph(" "));
        document.add(new Paragraph("Ma KH : " + kh.getMaKH()));
        document.add(new Paragraph("Khach : " + kh.getTenKH()));
        // SỬA: lấy tên máy từ mayDangChon thay vì kh.getSoMay()
        document.add(new Paragraph("May   : " + 
            (mayDangChon != null ? mayDangChon.getTenMay() : "May " + kh.getSoMay())));
        document.add(new Paragraph("Thoi gian: " + java.time.LocalDateTime.now()));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.addCell("STT");
        table.addCell("Dich vu");
        table.addCell("SL");
        table.addCell("Thanh tien");

        // SỬA: đọc từ DB thay vì RAM
        int stt = 1;
        double tongDoAn = 0;
        String sql = "SELECT DV.TenDV, CT.SoLuong, CT.ThanhTien " +
                     "FROM CHITIETDICHVU CT " +
                     "JOIN DICHVU DV ON CT.MaDV = DV.MaDV " +
                     "JOIN PHIENCHOI PC ON CT.MaPhien = PC.MaPhien " +
                     "WHERE PC.MaKH = ? AND PC.ThoiGianKetThuc IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, kh.getMaKH());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String ten = rs.getString("TenDV");
                int sl    = rs.getInt("SoLuong");
                double tt = rs.getDouble("ThanhTien") * sl;
                tongDoAn += tt;
                table.addCell(String.valueOf(stt++));
                table.addCell(ten);
                table.addCell(String.valueOf(sl));
                table.addCell(String.format("%,.0f", tt));
            }
        }

        document.add(table);
        document.add(new Paragraph(" "));
        document.add(new Paragraph(String.format("Tien dich vu : %,.0f", tongDoAn)));
        double tienGio = getTienGioTuDB(kh.getMaKH());
        document.add(new Paragraph(String.format("Tien gio     : %,.0f", tienGio)));
        double tongTruocGiam = tongDoAn + tienGio;

        // Áp dụng khuyến mãi nếu đang có
        double giam = 0;
        KhuyenMai km = ql.getKhuyenMai();
        if (km != null && km.dangApDung()) {
            giam = tongTruocGiam * (km.getPhanTram() / 100.0);
            document.add(new Paragraph(String.format("Khuyen mai   : -%.0f%% (-%.0f)", km.getPhanTram(), giam)));
        }
        double tongCuoi = tongTruocGiam - giam;
        document.add(new Paragraph(String.format("TONG TIEN    : %,.0f", tongCuoi)));
        document.close();

        // Ghi hóa đơn vào DB để Doanh thu có dữ liệu
        try (Connection conn = DBConnection.getConnection()) {
            String sqlHD = "INSERT INTO HOADON (MaPhien, MaTK, TongTien, ThoiDiemThanhToan, TrangThai) " +
                           "SELECT PC.MaPhien, ?, ?, GETDATE(), N'DaThanhToan' " +
                           "FROM PHIENCHOI PC WHERE PC.MaKH = ? AND PC.ThoiGianKetThuc IS NULL";
            try (PreparedStatement ps = conn.prepareStatement(sqlHD)) {
                ps.setInt(1, DBConnection.currentMaTK);
                ps.setDouble(2, tongCuoi);
                ps.setInt(3, kh.getMaKH());
                ps.executeUpdate();
            }
        } catch (Exception ex) {
            ex.printStackTrace(); // Không block in PDF nếu insert thất bại
        }

        Desktop.getDesktop().open(new File(filePath));
        JOptionPane.showMessageDialog(null, "In hoa don thanh cong!");
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null, "Loi in hoa don!");
    }
}

// Helper tính tiền giờ từ DB
private double getTienGioTuDB(int maKH) {
    String sql = "SELECT DATEDIFF(MINUTE, ThoiGianBatDau, GETDATE()) " +
                 "FROM PHIENCHOI WHERE MaKH = ? AND ThoiGianKetThuc IS NULL";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, maKH);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            long phut = rs.getLong(1);
            long gio  = phut / 60 + (phut % 60 > 0 ? 1 : 0);
            return gio * DBConnection.getGiaGio();
        }
    } catch (Exception e) { e.printStackTrace(); }
    return 0;
}

    // ===== CHUYỂN MÁY =====
    private void chuyenMay() {
        if (mayDangChon == null) {
            JOptionPane.showMessageDialog(this, "Chọn máy trước!");
            return;
        }

        List<Integer> mayDangDung = getMayDangDungTuSQL();
        JComboBox<String> cbMay = new JComboBox<>();
        for (MayTinh m : ql.getDanhSachMay()) {
            if (!mayDangDung.contains(m.getSoMay()) && m.getSoMay() != mayDangChon.getSoMay()) {
                cbMay.addItem(m.getTenMay());
            }
        }

        if (cbMay.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Không có máy trống để chuyển!");
            return;
        }

        JDialog dialog = new JDialog((Frame) null, "Chuyển máy", true);
        dialog.setSize(300, 150);
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(this);

        JPanel p = new JPanel();
        p.add(new JLabel("Chuyển sang:"));
        p.add(cbMay);
        dialog.add(p, BorderLayout.CENTER);

        JButton btnOK = new JButton("Chuyển");
        Style.styleButtonRed(btnOK);
        dialog.add(btnOK, BorderLayout.SOUTH);

        btnOK.addActionListener(e -> {
            String tenMayChon = (String) cbMay.getSelectedItem();
            for (MayTinh m : ql.getDanhSachMay()) {
                if (m.getTenMay().equals(tenMayChon)) {
                    KhachHang kh = getKhachCuaMayTuSQL(mayDangChon.getSoMay());
                    if (kh == null) {
                        JOptionPane.showMessageDialog(dialog, "Máy này chưa có khách!");
                        return;
                    }
                    // Cập nhật MaMay trong PHIENCHOI
                    String sql = "UPDATE PHIENCHOI SET MaMay = ? " +
                                 "WHERE MaKH = ? AND MaMay = ? AND ThoiGianKetThuc IS NULL";
                    try (Connection conn = DBConnection.getConnection();
                         PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, m.getSoMay());
                        ps.setInt(2, kh.getMaKH());
                        ps.setInt(3, mayDangChon.getSoMay());
                        ps.executeUpdate();
                        JOptionPane.showMessageDialog(dialog, "Chuyển máy thành công!");
                        dialog.dispose();
                        refresh();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(dialog, "Lỗi chuyển máy!");
                    }
                    return;
                }
            }
        });

        dialog.setVisible(true);
    }

    // ===== THÊM MÁY =====
    private void themMay() {
    // Đếm số máy đang active (không phải MAX identity)
    int soMayMoi = 1;
    String sqlCount = "SELECT COUNT(*) + 1 FROM MAY WHERE IsDeleted = 0";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sqlCount);
         ResultSet rs = ps.executeQuery()) {
        if (rs.next()) soMayMoi = rs.getInt(1);
    } catch (Exception e) { e.printStackTrace(); }

    String tenMay = "Máy " + soMayMoi;

    int confirm = JOptionPane.showConfirmDialog(this,
        "Tự động thêm \"" + tenMay + "\"?",
        "Thêm máy", JOptionPane.YES_NO_OPTION);
    if (confirm != JOptionPane.YES_OPTION) return;

    // Insert thẳng vào DB với tên đúng
    String sql = "INSERT INTO MAY (TenMay, TrangThai, IsDeleted) VALUES (?, N'Trong', 0)";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, tenMay);
        ps.executeUpdate();
        ql.loadMayFromDB();
        JOptionPane.showMessageDialog(this, "Đã thêm \"" + tenMay + "\" thành công!");
        refresh();
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi thêm máy!");
    }
}

// THÊM method xoaMay() mới:
private void xoaMay() {
    if (mayDangChon == null) {
        JOptionPane.showMessageDialog(this, "Chọn máy trước!");
        return;
    }
    // Không cho xóa máy đang có khách
    List<Integer> dangDung = getMayDangDungTuSQL();
    if (dangDung.contains(mayDangChon.getSoMay())) {
        JOptionPane.showMessageDialog(this, "Không thể xóa máy đang có khách!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        return;
    }
    int confirm = JOptionPane.showConfirmDialog(this,
        "Xóa \"" + mayDangChon.getTenMay() + "\"?",
        "Xóa máy", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
    if (confirm != JOptionPane.YES_OPTION) return;

    String sql = "UPDATE MAY SET IsDeleted = 1 WHERE MaMay = ?";
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, mayDangChon.getSoMay());
        ps.executeUpdate();
        ql.loadMayFromDB();
        mayDangChon = null;
        lblTenMay.setText("Chọn máy");
        lblKhachInfo.setText(" ");
        JOptionPane.showMessageDialog(this, "Đã xóa máy thành công!");
        refresh();
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Lỗi xóa máy!");
    }
    }

    public void refresh() {
        loadMay();
    }
}