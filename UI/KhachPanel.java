package UI;
 
import java.sql.*;
import QuanLyQuanNetB.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
 
public class KhachPanel extends JPanel {
 
    private static final long serialVersionUID = 1L;
 
    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel model;
 
    private QuanLyQuanNet ql;
    private MayPanel mayPanel;
    private KhachHangDAO dao = new KhachHangDAO();
 
    public KhachPanel(QuanLyQuanNet ql, MayPanel mayPanel) {
        this.ql = ql;
        this.mayPanel = mayPanel;
 
        setLayout(new BorderLayout());
 
        // ===== TOP =====
        JPanel top = new JPanel();
        txtSearch = new JTextField(15);
 
        JButton btnSearch    = new JButton("Tim SDT");
        JButton btnAdd       = new JButton("Them khach");
        JButton btnRefresh   = new JButton("Lam moi");
        JButton btnXoaKhach  = new JButton("Xoa khach");
        JButton btnKhoiPhuc  = new JButton("Khoi phuc");
 
        Style.styleButtonRed(btnSearch);
        Style.styleButtonRed(btnAdd);
        btnRefresh.setFocusPainted(false);
 
        btnXoaKhach.setBackground(new Color(100, 100, 100));
        btnXoaKhach.setForeground(Color.WHITE);
        btnXoaKhach.setFocusPainted(false);
        btnXoaKhach.setBorderPainted(false);
 
        btnKhoiPhuc.setBackground(new Color(0, 120, 0));
        btnKhoiPhuc.setForeground(Color.WHITE);
        btnKhoiPhuc.setFocusPainted(false);
        btnKhoiPhuc.setBorderPainted(false);
 
        top.add(txtSearch);
        top.add(btnSearch);
        top.add(btnAdd);
        top.add(btnRefresh);
        top.add(btnXoaKhach);
        top.add(btnKhoiPhuc);
        add(top, BorderLayout.NORTH);
 
        // ===== TABLE =====
        model = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        model.setColumnIdentifiers(new String[]{
            "Ma KH", "Ho ten", "SDT", "Email", "Tai khoan", "Mat khau", "Trang thai", "May so"
        });
 
        table = new JTable(model);
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setFont(new Font("Arial", Font.PLAIN, 13));
 
        // Trang thai o cot index 6
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                if ("Online".equals(value)) {
                    setForeground(new Color(0, 150, 0));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    setForeground(Color.GRAY);
                    setFont(getFont().deriveFont(Font.PLAIN));
                }
                setHorizontalAlignment(SwingConstants.CENTER);
                return this;
            }
        });
 
        // Mat khau o cot index 5
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (value != null && !value.toString().equals("-")) {
                    setForeground(new Color(180, 0, 0));
                    setFont(getFont().deriveFont(Font.BOLD));
                } else {
                    setForeground(Color.GRAY);
                }
                return this;
            }
        });
 
        add(new JScrollPane(table), BorderLayout.CENTER);
 
        loadData();
 
        // ===== EVENTS =====
        btnSearch.addActionListener(e -> timKhach());
        btnAdd.addActionListener(e -> themKhach());
        btnRefresh.addActionListener(e -> loadData());
        btnXoaKhach.addActionListener(e -> xoaKhach());
        btnKhoiPhuc.addActionListener(e -> khoiPhucKhach());
 
        // ===== AUTO REFRESH 15 GIAY =====
        Timer autoRefresh = new Timer(15000, e -> loadData());
        autoRefresh.start();
    }
 
    // ===== LOAD DATA =====
    public void loadData() {
        model.setRowCount(0);
        List<KhachHang> tatCa = dao.getAll();
        List<Integer> maKHOnline = getMaKHDangChoi();
 
        for (KhachHang kh : tatCa) {
            String trangThai = maKHOnline.contains(kh.getMaKH()) ? "Online" : "Offline";
            String soMay = "-";
            if (maKHOnline.contains(kh.getMaKH())) {
                soMay = getSoMayCuaKhach(kh.getMaKH());
            }
            model.addRow(new Object[]{
                kh.getMaKH(), kh.getHoTen(), kh.getSoDienThoai(),
                kh.getEmail(), kh.getTaiKhoan(), kh.getMatKhau(),
                trangThai, soMay
            });
        }
    }
 
    // ===== TIM KHACH =====
    private void timKhach() {
        model.setRowCount(0);
        String key = txtSearch.getText().trim();
        List<Integer> maKHOnline = getMaKHDangChoi();
 
        for (KhachHang kh : dao.timTheoSDT(key)) {
            String trangThai = maKHOnline.contains(kh.getMaKH()) ? "Online" : "Offline";
            String soMay = "-";
            if (maKHOnline.contains(kh.getMaKH())) {
                soMay = getSoMayCuaKhach(kh.getMaKH());
            }
            model.addRow(new Object[]{
                kh.getMaKH(), kh.getHoTen(), kh.getSoDienThoai(),
                kh.getEmail(), kh.getTaiKhoan(), kh.getMatKhau(),
                trangThai, soMay
            });
        }
    }
 
    // ===== THEM KHACH =====
    private void themKhach() {
        JDialog dialog = new JDialog((Frame) null, "Them khach hang", true);
        dialog.setSize(420, 380);
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(this);
 
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        form.setBackground(Color.WHITE);
 
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
 
        JTextField txtTen    = new JTextField(20);
        JTextField txtSDT    = new JTextField(20);
        JTextField txtEmail  = new JTextField(20);
        JTextField txtTK     = new JTextField(20);
        JPasswordField txtMK = new JPasswordField(20);
 
        String[] labels = {"Ho ten:", "SDT:", "Email:", "Tai khoan:", "Mat khau:"};
        JComponent[] fields = {txtTen, txtSDT, txtEmail, txtTK, txtMK};
 
        for (int i = 0; i < fields.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            form.add(new JLabel(labels[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            form.add(fields[i], gbc);
        }
 
        gbc.gridx = 0; gbc.gridy = fields.length; gbc.weightx = 0;
        form.add(new JLabel("Chon may:"), gbc);
 
        JComboBox<String> cbMay = new JComboBox<>();
        cbMay.addItem("-- Khong chon may --");
        for (MayTinh m : ql.getDanhSachMay()) {
            if (!m.isDangSuDung()) {
                cbMay.addItem(m.getTenMay() + " (Trong)");
            } else {
                cbMay.addItem(m.getTenMay() + " (Dang dung)");
            }
        }
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cbMay, gbc);
        dialog.add(form, BorderLayout.CENTER);
 
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);
        JButton btnLuu = new JButton("Luu");
        JButton btnHuy = new JButton("Huy");
        btnLuu.setBackground(new Color(200, 0, 0));
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setFocusPainted(false);
        btnPanel.add(btnHuy);
        btnPanel.add(btnLuu);
        dialog.add(btnPanel, BorderLayout.SOUTH);
 
        btnHuy.addActionListener(e -> dialog.dispose());
        btnLuu.addActionListener(e -> {
            String ten  = txtTen.getText().trim();
            String sdt  = txtSDT.getText().trim();
            String email = txtEmail.getText().trim();
            String tk   = txtTK.getText().trim();
            String mk   = new String(txtMK.getPassword()).trim();
 
            if (ten.isEmpty() || sdt.isEmpty() || tk.isEmpty() || mk.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui long nhap du thong tin!", "Thieu thong tin", JOptionPane.WARNING_MESSAGE);
                return;
            }
 
            int soMay = -1;
            String selected = (String) cbMay.getSelectedItem();
            if (selected != null && !selected.startsWith("--")) {
                if (selected.contains("Dang dung")) {
                    JOptionPane.showMessageDialog(dialog, "May nay dang ban!", "Loi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                for (MayTinh m : ql.getDanhSachMay()) {
                    if (selected.startsWith(m.getTenMay())) {
                        soMay = m.getSoMay();
                        break;
                    }
                }
            }
 
            KhachHang kh = new KhachHang(ten, soMay > 0 ? soMay : 0, sdt, tk, mk);
            kh.setEmail(email);
 
            if (dao.insert(kh)) {
                if (soMay > 0) ql.themKhach(kh);
                JOptionPane.showMessageDialog(dialog, "Them khach thanh cong!");
                loadData();
                mayPanel.refresh();
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Loi! SDT hoac tai khoan da ton tai.", "Loi", JOptionPane.ERROR_MESSAGE);
            }
        });
 
        dialog.setBackground(Color.WHITE);
        dialog.setVisible(true);
    }
 
    // ===== XOA KHACH =====
    private void xoaKhach() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Chon khach can xoa!");
            return;
        }
        int maKH = (int) model.getValueAt(row, 0);
        String tenKH = model.getValueAt(row, 1).toString();
 
        if ("Online".equals(model.getValueAt(row, 6))) {
            JOptionPane.showMessageDialog(this, "Khong the xoa khach dang su dung may!", "Loi", JOptionPane.ERROR_MESSAGE);
            return;
        }
 
        int confirm = JOptionPane.showConfirmDialog(this,
            "Xoa khach \"" + tenKH + "\"?\n(Co the khoi phuc sau)",
            "Xoa khach", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
 
        if (dao.delete(maKH)) {
            JOptionPane.showMessageDialog(this, "Da xoa khach thanh cong!");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Loi xoa khach!");
        }
    }
 
    // ===== KHOI PHUC KHACH =====
    private void khoiPhucKhach() {
        JDialog dialog = new JDialog((Frame) null, "Khoi phuc khach hang", true);
        dialog.setSize(500, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
 
        DefaultTableModel modelXoa = new DefaultTableModel(
            new String[]{"Ma KH", "Ho ten", "SDT", "Tai khoan"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
 
        String sql = "SELECT MaKH, TenKH, SoDienThoai, TenDangNhap FROM KHACHHANG WHERE IsDeleted = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                modelXoa.addRow(new Object[]{
                    rs.getInt("MaKH"), rs.getString("TenKH"),
                    rs.getString("SoDienThoai"), rs.getString("TenDangNhap")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
 
        JTable tableXoa = new JTable(modelXoa);
        tableXoa.setRowHeight(26);
        dialog.add(new JScrollPane(tableXoa), BorderLayout.CENTER);
 
        JButton btnKP = new JButton("Khoi phuc");
        btnKP.setBackground(new Color(0, 120, 0));
        btnKP.setForeground(Color.WHITE);
        btnKP.setFocusPainted(false);
        btnKP.addActionListener(ev -> {
            int row = tableXoa.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(dialog, "Chon khach can khoi phuc!"); return; }
            int maKH = (int) modelXoa.getValueAt(row, 0);
            String tenKH = modelXoa.getValueAt(row, 1).toString();
 
            String sqlKP = "UPDATE KHACHHANG SET IsDeleted = 0 WHERE MaKH = ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sqlKP)) {
                ps.setInt(1, maKH);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(dialog, "Da khoi phuc khach \"" + tenKH + "\"!");
                modelXoa.removeRow(row);
                loadData();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Loi khoi phuc!");
            }
        });
 
        dialog.add(btnKP, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
 
    // ===== HELPER =====
    private List<Integer> getMaKHDangChoi() {
        List<Integer> list = new ArrayList<>();
        String sql = "SELECT MaKH FROM PHIENCHOI WHERE ThoiGianKetThuc IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(rs.getInt("MaKH"));
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
 
    private String getSoMayCuaKhach(int maKH) {
        String sql = "SELECT M.TenMay FROM PHIENCHOI PC " +
                     "JOIN MAY M ON PC.MaMay = M.MaMay " +
                     "WHERE PC.MaKH = ? AND PC.ThoiGianKetThuc IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKH);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("TenMay");
        } catch (Exception e) { e.printStackTrace(); }
        return "-";
    }
}