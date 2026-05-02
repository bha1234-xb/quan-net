package UI;

import QuanLyQuanNetB.DBConnection;
import QuanLyQuanNetB.QuanLyQuanNet;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.time.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import javax.swing.Timer;

public class DoanhThuPanel extends JPanel {

    private DefaultTableModel modelLS;
    private JTextField txtTenKhach;
    private JSpinner spNgay;
    private JLabel lblTong;

    // Biểu đồ
    private TimeSeries seriesGioTuan, seriesDVTuan;
    private TimeSeries seriesGioThang, seriesDVThang;
    private JSpinner spinnerTuan, spinnerNamTuan;
    private JSpinner spinnerThang, spinnerNamThang;

    public DoanhThuPanel(QuanLyQuanNet ql) {
        setLayout(new BorderLayout(0, 5));

        // ===== TOP — THANH LỌC + TỔNG =====
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(new Color(245, 245, 245));
        top.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JPanel filterLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterLeft.setOpaque(false);

        txtTenKhach = new JTextField(14);
        spNgay = new JSpinner(new SpinnerDateModel());
        spNgay.setEditor(new JSpinner.DateEditor(spNgay, "yyyy-MM-dd"));
        spNgay.setPreferredSize(new Dimension(120, 28));

        JButton btnLoc = new JButton("🔍 Lọc ngày");
        btnLoc.setBackground(new Color(200, 0, 0));
        btnLoc.setForeground(Color.WHITE);
        btnLoc.setFocusPainted(false);
        btnLoc.setBorderPainted(false);

        JButton btnTatCa = new JButton("Tất cả");
        btnTatCa.setFocusPainted(false);

        lblTong = new JLabel("Tổng dịch vụ: 0 đ");
        lblTong.setFont(new Font("Arial", Font.BOLD, 14));
        lblTong.setForeground(new Color(200, 0, 0));

        filterLeft.add(new JLabel("Khách:"));   filterLeft.add(txtTenKhach);
        filterLeft.add(new JLabel("Ngày:"));     filterLeft.add(spNgay);
        filterLeft.add(btnLoc);
        filterLeft.add(btnTatCa);
        filterLeft.add(Box.createHorizontalStrut(20));
        filterLeft.add(lblTong);

        top.add(filterLeft, BorderLayout.WEST);
        add(top, BorderLayout.NORTH);

        // ===== CENTER — LỊCH SỬ DỊCH VỤ (inline) =====
        modelLS = new DefaultTableModel(new String[]{
            "Mã CT", "Khách hàng", "Dịch vụ", "SL", "Thành tiền", "Thời gian", "Xác nhận"
        }, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tableLS = new JTable(modelLS);
        tableLS.setRowHeight(26);
        tableLS.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tableLS.setFont(new Font("Arial", Font.PLAIN, 12));

        // Tô màu cột "Xác nhận"
        tableLS.getColumnModel().getColumn(6).setCellRenderer(
            new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object val,
                        boolean sel, boolean foc, int row, int col) {
                    super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                    if ("Đã xác nhận".equals(val)) {
                        setForeground(new Color(0, 130, 0));
                        setFont(getFont().deriveFont(Font.BOLD));
                    } else {
                        setForeground(new Color(200, 100, 0));
                        setFont(getFont().deriveFont(Font.PLAIN));
                    }
                    setHorizontalAlignment(CENTER);
                    return this;
                }
            }
        );

        JScrollPane scrollLS = new JScrollPane(tableLS);
        scrollLS.setPreferredSize(new Dimension(0, 220));

        // ===== BOTTOM — BIỂU ĐỒ =====
        JPanel chartArea = new JPanel(new GridLayout(1, 2, 10, 0));
        chartArea.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Biểu đồ TUẦN
        JPanel weekPanel = new JPanel(new BorderLayout());
        weekPanel.setBorder(BorderFactory.createTitledBorder("Doanh thu theo tuần"));
        JPanel weekCtrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        spinnerTuan = new JSpinner(new SpinnerNumberModel(getCurrentWeek(), 1, 53, 1));
        spinnerNamTuan = new JSpinner(new SpinnerNumberModel(
            Calendar.getInstance().get(Calendar.YEAR), 2020, 2100, 1));
        spinnerTuan.setPreferredSize(new Dimension(55, 25));
        spinnerNamTuan.setPreferredSize(new Dimension(70, 25));
        JButton btnVeTuan = new JButton("Xem");
        btnVeTuan.setBackground(new Color(200, 0, 0));
        btnVeTuan.setForeground(Color.WHITE);
        btnVeTuan.setFocusPainted(false);
        btnVeTuan.setBorderPainted(false);
        weekCtrl.add(new JLabel("Tuần:")); weekCtrl.add(spinnerTuan);
        weekCtrl.add(new JLabel("Năm:"));  weekCtrl.add(spinnerNamTuan);
        weekCtrl.add(btnVeTuan);
        weekPanel.add(weekCtrl, BorderLayout.NORTH);

        TimeSeriesCollection dsTuan = new TimeSeriesCollection();
        seriesGioTuan = new TimeSeries("Tiền giờ");
        seriesDVTuan  = new TimeSeries("Tiền dịch vụ");
        dsTuan.addSeries(seriesGioTuan);
        dsTuan.addSeries(seriesDVTuan);
        JFreeChart chartTuan = ChartFactory.createTimeSeriesChart(
            null, "Ngày", "VNĐ", dsTuan, true, true, false);
        styleChart(chartTuan);
        weekPanel.add(new ChartPanel(chartTuan), BorderLayout.CENTER);

        // Biểu đồ THÁNG
        JPanel monthPanel = new JPanel(new BorderLayout());
        monthPanel.setBorder(BorderFactory.createTitledBorder("Doanh thu theo tháng"));
        JPanel monthCtrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 3));
        spinnerThang = new JSpinner(new SpinnerNumberModel(
            Calendar.getInstance().get(Calendar.MONTH) + 1, 1, 12, 1));
        spinnerNamThang = new JSpinner(new SpinnerNumberModel(
            Calendar.getInstance().get(Calendar.YEAR), 2020, 2100, 1));
        spinnerThang.setPreferredSize(new Dimension(50, 25));
        spinnerNamThang.setPreferredSize(new Dimension(70, 25));
        JButton btnVeThang = new JButton("Xem");
        btnVeThang.setBackground(new Color(200, 0, 0));
        btnVeThang.setForeground(Color.WHITE);
        btnVeThang.setFocusPainted(false);
        btnVeThang.setBorderPainted(false);
        monthCtrl.add(new JLabel("Tháng:")); monthCtrl.add(spinnerThang);
        monthCtrl.add(new JLabel("Năm:"));   monthCtrl.add(spinnerNamThang);
        monthCtrl.add(btnVeThang);
        monthPanel.add(monthCtrl, BorderLayout.NORTH);

        TimeSeriesCollection dsThang = new TimeSeriesCollection();
        seriesGioThang = new TimeSeries("Tiền giờ");
        seriesDVThang  = new TimeSeries("Tiền dịch vụ");
        dsThang.addSeries(seriesGioThang);
        dsThang.addSeries(seriesDVThang);
        JFreeChart chartThang = ChartFactory.createTimeSeriesChart(
            null, "Ngày", "VNĐ", dsThang, true, true, false);
        styleChart(chartThang);
        monthPanel.add(new ChartPanel(chartThang), BorderLayout.CENTER);

        chartArea.add(weekPanel);
        chartArea.add(monthPanel);

        // Ghép bảng + biểu đồ
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, scrollLS, chartArea);
        split.setDividerLocation(220);
        split.setResizeWeight(0.35);
        add(split, BorderLayout.CENTER);

        // ===== EVENTS =====
        btnLoc.addActionListener(e -> loadLichSuTheoNgay());
        btnTatCa.addActionListener(e -> loadTatCa());
        btnVeTuan.addActionListener(e -> veDoTuan());
        btnVeThang.addActionListener(e -> veDoThang());

        // Load mặc định
        loadTatCa();
        veDoTuan();
        veDoThang();

        // Auto refresh biểu đồ mỗi 30 giây
        Timer autoChart = new Timer(30000, e -> { veDoTuan(); veDoThang(); });
        autoChart.start();
    }

    // ===== LOAD TẤT CẢ LỊCH SỬ (SwingWorker) =====
    private void loadTatCa() {
        final String tenFilter = txtTenKhach.getText().trim();

        new SwingWorker<List<Object[]>, Void>() {
            double tongDV = 0;

            @Override
            protected List<Object[]> doInBackground() {
                List<Object[]> rows = new ArrayList<>();
                String sql = "SELECT CT.MaCTDV, KH.TenKH, DV.TenDV, CT.SoLuong, " +
                             "CT.ThanhTien * CT.SoLuong AS TongTien, " +
                             "PC.ThoiGianBatDau, CT.DaXacNhan " +
                             "FROM CHITIETDICHVU CT " +
                             "JOIN PHIENCHOI PC ON CT.MaPhien = PC.MaPhien " +
                             "JOIN KHACHHANG KH ON PC.MaKH = KH.MaKH " +
                             "JOIN DICHVU DV ON CT.MaDV = DV.MaDV " +
                             "WHERE CT.DaXacNhan = 1 " +
                             "AND (? = '' OR KH.TenKH LIKE ?) " +
                             "ORDER BY PC.ThoiGianBatDau DESC";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, tenFilter);
                    ps.setString(2, "%" + tenFilter + "%");
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        double tt = rs.getDouble("TongTien");
                        tongDV += tt;
                        rows.add(buildRow(rs));
                    }
                } catch (Exception e) { e.printStackTrace(); }
                return rows;
            }

            @Override
            protected void done() {
                try {
                    modelLS.setRowCount(0);
                    for (Object[] row : get()) modelLS.addRow(row);
                    lblTong.setText(String.format("Tổng dịch vụ: %,.0f đ", tongDV));
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    // ===== LỌC THEO NGÀY (SwingWorker) =====
    private void loadLichSuTheoNgay() {
        final String tenFilter = txtTenKhach.getText().trim();
        final java.sql.Date sqlNgay = new java.sql.Date(
            ((java.util.Date) spNgay.getValue()).getTime());

        new SwingWorker<List<Object[]>, Void>() {
            double tongDV = 0;

            @Override
            protected List<Object[]> doInBackground() {
                List<Object[]> rows = new ArrayList<>();
                String sql = "SELECT CT.MaCTDV, KH.TenKH, DV.TenDV, CT.SoLuong, " +
                             "CT.ThanhTien * CT.SoLuong AS TongTien, " +
                             "PC.ThoiGianBatDau, CT.DaXacNhan " +
                             "FROM CHITIETDICHVU CT " +
                             "JOIN PHIENCHOI PC ON CT.MaPhien = PC.MaPhien " +
                             "JOIN KHACHHANG KH ON PC.MaKH = KH.MaKH " +
                             "JOIN DICHVU DV ON CT.MaDV = DV.MaDV " +
                             "WHERE CT.DaXacNhan = 1 " +
                             "AND (? = '' OR KH.TenKH LIKE ?) " +
                             "AND CAST(PC.ThoiGianBatDau AS DATE) = ? " +
                             "ORDER BY PC.ThoiGianBatDau DESC";
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, tenFilter);
                    ps.setString(2, "%" + tenFilter + "%");
                    ps.setDate(3, sqlNgay);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        double tt = rs.getDouble("TongTien");
                        tongDV += tt;
                        rows.add(buildRow(rs));
                    }
                } catch (Exception e) { e.printStackTrace(); }
                return rows;
            }

            @Override
            protected void done() {
                try {
                    modelLS.setRowCount(0);
                    for (Object[] row : get()) modelLS.addRow(row);
                    lblTong.setText(String.format("Tổng dịch vụ: %,.0f đ", tongDV));
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    // ===== VẼ BIỂU ĐỒ TUẦN =====
    private void veDoTuan() {
        int tuan = (int) spinnerTuan.getValue();
        int nam  = (int) spinnerNamTuan.getValue();
        Calendar cal = Calendar.getInstance();
        cal.setMinimalDaysInFirstWeek(1);
        cal.set(Calendar.YEAR, nam);
        cal.set(Calendar.WEEK_OF_YEAR, tuan);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0);
        final java.sql.Date ngayDau = new java.sql.Date(cal.getTimeInMillis());
        cal.add(Calendar.DAY_OF_MONTH, 6);
        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59);
        final java.sql.Date ngayCuoi = new java.sql.Date(cal.getTimeInMillis());

        new SwingWorker<Map<String, double[]>, Void>() {
            @Override
            protected Map<String, double[]> doInBackground() {
                return queryDoanhThuTheoKhoang(ngayDau, ngayCuoi);
            }
            @Override
            protected void done() {
                try {
                    Map<String, double[]> data = get();
                    seriesGioTuan.clear(); seriesDVTuan.clear();
                    Calendar c = Calendar.getInstance(); c.setTime(ngayDau);
                    for (int i = 0; i < 7; i++) {
                        String key = String.format("%04d-%02d-%02d",
                            c.get(Calendar.YEAR), c.get(Calendar.MONTH)+1, c.get(Calendar.DAY_OF_MONTH));
                        double[] v = data.getOrDefault(key, new double[]{0, 0});
                        Day day = new Day(c.getTime());
                        seriesGioTuan.addOrUpdate(day, v[0]);
                        seriesDVTuan.addOrUpdate(day, v[1]);
                        c.add(Calendar.DAY_OF_MONTH, 1);
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    // ===== VẼ BIỂU ĐỒ THÁNG =====
    private void veDoThang() {
        int thang = (int) spinnerThang.getValue();
        int nam   = (int) spinnerNamThang.getValue();
        Calendar cal = Calendar.getInstance();
        cal.set(nam, thang - 1, 1, 0, 0, 0);
        final java.sql.Date ngayDau = new java.sql.Date(cal.getTimeInMillis());
        final int soNgay = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        cal.set(Calendar.DAY_OF_MONTH, soNgay);
        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 59);
        final java.sql.Date ngayCuoi = new java.sql.Date(cal.getTimeInMillis());

        new SwingWorker<Map<String, double[]>, Void>() {
            @Override
            protected Map<String, double[]> doInBackground() {
                return queryDoanhThuTheoKhoang(ngayDau, ngayCuoi);
            }
            @Override
            protected void done() {
                try {
                    Map<String, double[]> data = get();
                    seriesGioThang.clear(); seriesDVThang.clear();
                    Calendar c = Calendar.getInstance(); c.set(nam, thang - 1, 1, 0, 0, 0);
                    for (int i = 1; i <= soNgay; i++) {
                        c.set(Calendar.DAY_OF_MONTH, i);
                        String key = String.format("%04d-%02d-%02d", nam, thang, i);
                        double[] v = data.getOrDefault(key, new double[]{0, 0});
                        Day day = new Day(c.getTime());
                        seriesGioThang.addOrUpdate(day, v[0]);
                        seriesDVThang.addOrUpdate(day, v[1]);
                    }
                } catch (Exception e) { e.printStackTrace(); }
            }
        }.execute();
    }

    /** 2 query GROUP BY thay vì N×2 query */
    private Map<String, double[]> queryDoanhThuTheoKhoang(java.sql.Date ngayDau, java.sql.Date ngayCuoi) {
        Map<String, double[]> result = new HashMap<>();

        String sqlGio = "SELECT CONVERT(varchar(10), ThoiGian, 120) AS Ngay, " +
                        "ABS(ISNULL(SUM(SoTien), 0)) AS TongGio " +
                        "FROM NAPTIEN WHERE CAST(ThoiGian AS DATE) BETWEEN ? AND ? AND SoTien < 0 " +
                        "GROUP BY CONVERT(varchar(10), ThoiGian, 120)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlGio)) {
            ps.setDate(1, ngayDau); ps.setDate(2, ngayCuoi);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                result.computeIfAbsent(rs.getString("Ngay"), k -> new double[]{0,0})[0]
                    = rs.getDouble("TongGio") / 1000.0;
        } catch (Exception e) { e.printStackTrace(); }

        String sqlDV = "SELECT CONVERT(varchar(10), PC.ThoiGianBatDau, 120) AS Ngay, " +
                       "ISNULL(SUM(CT.ThanhTien * CT.SoLuong), 0) AS TongDV " +
                       "FROM CHITIETDICHVU CT " +
                       "JOIN PHIENCHOI PC ON CT.MaPhien = PC.MaPhien " +
                       "WHERE CAST(PC.ThoiGianBatDau AS DATE) BETWEEN ? AND ? AND CT.DaXacNhan = 1 " +
                       "GROUP BY CONVERT(varchar(10), PC.ThoiGianBatDau, 120)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlDV)) {
            ps.setDate(1, ngayDau); ps.setDate(2, ngayCuoi);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                result.computeIfAbsent(rs.getString("Ngay"), k -> new double[]{0,0})[1]
                    = rs.getDouble("TongDV") / 1000.0;
        } catch (Exception e) { e.printStackTrace(); }

        return result;
    }

    private Object[] buildRow(ResultSet rs) throws SQLException {
        return new Object[]{
            rs.getInt("MaCTDV"), rs.getString("TenKH"), rs.getString("TenDV"),
            rs.getInt("SoLuong"), String.format("%,.0f đ", rs.getDouble("TongTien")),
            rs.getTimestamp("ThoiGianBatDau"),
            rs.getBoolean("DaXacNhan") ? "Đã xác nhận" : "Chờ xác nhận"
        };
    }

    private void styleChart(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(new Color(250, 250, 250));
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        org.jfree.chart.axis.DateAxis domainAxis = new org.jfree.chart.axis.DateAxis("Ngay");
        domainAxis.setDateFormatOverride(new java.text.SimpleDateFormat("dd/MM"));
        plot.setDomainAxis(domainAxis);
        org.jfree.chart.axis.NumberAxis rangeAxis = new org.jfree.chart.axis.NumberAxis("Nghin dong");
        rangeAxis.setNumberFormatOverride(new java.text.DecimalFormat("#,##0"));
        rangeAxis.setLabel("Nghin VND");
        plot.setRangeAxis(rangeAxis);
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesPaint(0, new Color(200, 0, 0));
        renderer.setSeriesPaint(1, new Color(0, 120, 200));
        renderer.setSeriesShapesVisible(0, true);
        renderer.setSeriesShapesVisible(1, true);
        renderer.setSeriesStroke(0, new java.awt.BasicStroke(2f));
        renderer.setSeriesStroke(1, new java.awt.BasicStroke(2f));
        plot.setRenderer(renderer);
    }

    private int getCurrentWeek() {
        return Calendar.getInstance().get(Calendar.WEEK_OF_YEAR);
    }
}
