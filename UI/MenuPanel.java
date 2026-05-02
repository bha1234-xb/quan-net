package UI;

import QuanLyQuanNetB.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.List;

public class MenuPanel extends JPanel {

    private MonAnDAO dao = new MonAnDAO();
    private MonAn monDangChon = null;

    private JLabel lblImage;
    private JLabel lblTenMon;
    private JLabel lblGia;
    private JLabel lblLoai;
    private JPanel gridPanel;

    public MenuPanel(QuanLyQuanNet ql) {

        setLayout(new BorderLayout());

        // ===== TOP TOOLBAR =====
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBackground(new Color(245, 245, 245));

        JButton btnThem = new JButton("+ Thêm món");
        JButton btnSua  = new JButton("✏ Sửa món");
        JButton btnXoa  = new JButton("🗑 Xóa món");

        Style.styleButtonRed(btnThem);
        Style.styleButtonRed(btnSua);

        btnXoa.setBackground(new Color(100, 100, 100));
        btnXoa.setForeground(Color.WHITE);
        btnXoa.setFocusPainted(false);
        btnXoa.setBorderPainted(false);
        btnXoa.setCursor(new Cursor(Cursor.HAND_CURSOR));

        top.add(btnThem);
        top.add(btnSua);
        top.add(btnXoa);
        add(top, BorderLayout.NORTH);

        // ===== SPLIT =====
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(700);
        add(split, BorderLayout.CENTER);

        // ===== LEFT — LƯỚI MÓN =====
        gridPanel = new JPanel();
        gridPanel.setBackground(Color.WHITE);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        split.setLeftComponent(new JScrollPane(gridPanel));

        // ===== RIGHT — CHI TIẾT =====
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ===== ẢNH PREVIEW =====
        lblImage = new JLabel();
        lblImage.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblImage.setHorizontalAlignment(SwingConstants.CENTER);
        lblImage.setText("← Chọn món để xem ảnh");
        lblImage.setForeground(Color.LIGHT_GRAY);
        lblImage.setFont(new Font("Arial", Font.ITALIC, 14));

        lblTenMon = new JLabel("Tên món");
        lblTenMon.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTenMon.setFont(new Font("Arial", Font.BOLD, 22));

        lblGia = new JLabel("Giá");
        lblGia.setForeground(Color.RED);
        lblGia.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblGia.setFont(new Font("Arial", Font.PLAIN, 18));

        lblLoai = new JLabel("Loại");
        lblLoai.setForeground(new Color(0, 120, 0));
        lblLoai.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblLoai.setFont(new Font("Arial", Font.ITALIC, 14));

        centerPanel.add(lblImage);
        centerPanel.add(Box.createVerticalStrut(16));
        centerPanel.add(lblTenMon);
        centerPanel.add(Box.createVerticalStrut(8));
        centerPanel.add(lblGia);
        centerPanel.add(Box.createVerticalStrut(6));
        centerPanel.add(lblLoai);

        right.add(centerPanel, BorderLayout.CENTER);
        split.setRightComponent(right);

        loadMenu();

        // ===== EVENTS =====
        btnThem.addActionListener(e -> themMon());
        btnSua.addActionListener(e -> suaMon());
        btnXoa.addActionListener(e -> xoaMon());
    }

    // ===== LOAD LƯỚI =====
    private void loadMenu() {
        gridPanel.removeAll();
        List<MonAn> ds = dao.getAll();
        gridPanel.setLayout(new GridLayout(0, 3, 20, 20));

        for (MonAn mon : ds) {
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
            card.setBackground(Color.WHITE);
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel imgLabel = new JLabel();
            imgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            imgLabel.setPreferredSize(new Dimension(100, 100));
            imgLabel.setHorizontalAlignment(SwingConstants.CENTER);

            if (mon.getAnh() != null && !mon.getAnh().isEmpty()) {
                File f = new File("img/" + mon.getAnh());
                if (f.exists()) {
                    ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                    Image img = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
                    imgLabel.setIcon(new ImageIcon(img));
                } else {
                    imgLabel.setText("🍽");
                    imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
                }
            } else {
                imgLabel.setText("🍽");
                imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
            }

            JLabel ten = new JLabel(mon.getTen());
            ten.setAlignmentX(Component.CENTER_ALIGNMENT);
            ten.setFont(new Font("Arial", Font.BOLD, 13));

            JLabel gia = new JLabel(String.format("%,.0f đ", mon.getGia()));
            gia.setForeground(Color.RED);
            gia.setAlignmentX(Component.CENTER_ALIGNMENT);

            String loaiHienThi = mon.getLoai().equals("MonAn") ? "Đồ ăn" : "Đồ uống";
            JLabel loai = new JLabel(loaiHienThi);
            loai.setForeground(new Color(0, 120, 0));
            loai.setAlignmentX(Component.CENTER_ALIGNMENT);
            loai.setFont(new Font("Arial", Font.ITALIC, 11));

            card.add(Box.createVerticalStrut(8));
            card.add(imgLabel);
            card.add(Box.createVerticalStrut(5));
            card.add(ten);
            card.add(gia);
            card.add(loai);
            card.add(Box.createVerticalStrut(8));

            card.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    hienThi(mon);
                    for (Component c : gridPanel.getComponents())
                        c.setBackground(Color.WHITE);
                    card.setBackground(new Color(255, 230, 230));
                }
                public void mouseEntered(MouseEvent e) {
                    if (monDangChon == null || monDangChon.getMa() != mon.getMa())
                        card.setBackground(new Color(255, 245, 245));
                }
                public void mouseExited(MouseEvent e) {
                    if (monDangChon == null || monDangChon.getMa() != mon.getMa())
                        card.setBackground(Color.WHITE);
                }
            });

            gridPanel.add(card);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
    }

    // ===== HIỂN THỊ CHI TIẾT =====
    private void hienThi(MonAn mon) {
        monDangChon = mon;
        lblTenMon.setText(mon.getTen());
        lblGia.setText(String.format("%,.0f đ", mon.getGia()));
        lblLoai.setText(mon.getLoai().equals("MonAn") ? "Đồ ăn" : "Đồ uống");

        if (mon.getAnh() != null && !mon.getAnh().isEmpty()) {
            File f = new File("img/" + mon.getAnh());
            if (f.exists()) {
                // Scale ảnh theo độ rộng thực của khung phải
                int w = lblImage.getParent().getWidth() - 40;
                int h = (int)(w * 0.75);
                if (w <= 0) { w = 400; h = 300; }
                ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
                lblImage.setIcon(new ImageIcon(img));
                lblImage.setText("");
                return;
            }
        }
        lblImage.setIcon(null);
        lblImage.setText("Không có ảnh");
    }

    // ===== THÊM MÓN =====
    private void themMon() {
        showDialog(null);
    }

    // ===== SỬA MÓN =====
    private void suaMon() {
        if (monDangChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn món trước!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        showDialog(monDangChon);
    }

    // ===== XÓA MÓN =====
    private void xoaMon() {
        if (monDangChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn món trước!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Xóa món \"" + monDangChon.getTen() + "\"?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            dao.delete(monDangChon.getMa());
            monDangChon = null;
            lblTenMon.setText("Tên món");
            lblGia.setText("Giá");
            lblLoai.setText("Loại");
            lblImage.setIcon(null);
            lblImage.setText("← Chọn món để xem ảnh");
            loadMenu();
            JOptionPane.showMessageDialog(this, "Xóa thành công!");
        }
    }

    // ===== DIALOG THÊM / SỬA =====
    private void showDialog(MonAn monSua) {
        boolean isEdit = (monSua != null);

        JDialog dialog = new JDialog((Frame) null, isEdit ? "Sửa món" : "Thêm món mới", true);
        dialog.setSize(420, 450);
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        form.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Tên món
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Tên món:"), gbc);
        JTextField txtTen = new JTextField(isEdit ? monSua.getTen() : "", 20);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(txtTen, gbc);

        // Giá
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Giá (VNĐ):"), gbc);
        JTextField txtGia = new JTextField(isEdit ? String.valueOf((int) monSua.getGia()) : "", 20);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(txtGia, gbc);

        // Loại
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(new JLabel("Loại:"), gbc);
        JComboBox<String> cboLoai = new JComboBox<>(new String[]{"Đồ ăn", "Đồ uống"});
        if (isEdit) {
            cboLoai.setSelectedItem(monSua.getLoai().equals("MonAn") ? "Đồ ăn" : "Đồ uống");
        }
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cboLoai, gbc);

        // Ảnh
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        form.add(new JLabel("Ảnh món:"), gbc);

        JPanel anhPanel = new JPanel(new BorderLayout(5, 0));
        anhPanel.setBackground(Color.WHITE);
        JTextField txtAnh = new JTextField(isEdit && monSua.getAnh() != null ? monSua.getAnh() : "");
        txtAnh.setEditable(false);
        txtAnh.setBackground(new Color(245, 245, 245));
        JButton btnChonAnh = new JButton("Chọn ảnh...");
        anhPanel.add(txtAnh, BorderLayout.CENTER);
        anhPanel.add(btnChonAnh, BorderLayout.EAST);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(anhPanel, gbc);

        // Preview ảnh
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.weightx = 1;
        JLabel previewAnh = new JLabel("", SwingConstants.CENTER);
        previewAnh.setPreferredSize(new Dimension(150, 150));
        previewAnh.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        final String[] anhDuongDan = {isEdit && monSua.getAnh() != null ? "img/" + monSua.getAnh() : null};
        if (isEdit && monSua.getAnh() != null && !monSua.getAnh().isEmpty()) {
            File f = new File("img/" + monSua.getAnh());
            if (f.exists()) {
                ImageIcon ic = new ImageIcon(f.getAbsolutePath());
                previewAnh.setIcon(new ImageIcon(ic.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH)));
            }
        }
        form.add(previewAnh, gbc);

        btnChonAnh.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Ảnh (jpg, png, jpeg)", "jpg", "png", "jpeg"));
            fc.setDialogTitle("Chọn ảnh món ăn");
            if (fc.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                File selected = fc.getSelectedFile();
                txtAnh.setText(selected.getName());
                anhDuongDan[0] = selected.getAbsolutePath();
                ImageIcon ic = new ImageIcon(selected.getAbsolutePath());
                previewAnh.setIcon(new ImageIcon(ic.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH)));
                previewAnh.setText("");
            }
        });

        dialog.add(form, BorderLayout.CENTER);

        // Nút lưu / hủy
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(Color.WHITE);

        JButton btnLuu = new JButton("💾 Lưu");
        JButton btnHuy = new JButton("Hủy");

        btnLuu.setBackground(new Color(200, 0, 0));
        btnLuu.setForeground(Color.WHITE);
        btnLuu.setFocusPainted(false);

        btnPanel.add(btnHuy);
        btnPanel.add(btnLuu);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        btnHuy.addActionListener(e -> dialog.dispose());

        btnLuu.addActionListener(e -> {
            String ten = txtTen.getText().trim();
            String giaStr = txtGia.getText().trim();

            if (ten.isEmpty() || giaStr.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Vui lòng nhập đủ tên và giá!", "Thiếu thông tin", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double gia;
            try {
                gia = Double.parseDouble(giaStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Giá phải là số!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String loaiDB = cboLoai.getSelectedItem().equals("Đồ ăn") ? "MonAn" : "NuocUong";

            // Copy ảnh vào thư mục img/
            String tenAnh = isEdit ? monSua.getAnh() : null;
            if (anhDuongDan[0] != null && !anhDuongDan[0].isEmpty()) {
                File src = new File(anhDuongDan[0]);
                if (src.exists() && !anhDuongDan[0].startsWith("img/")) {
                    File imgDir = new File("img");
                    if (!imgDir.exists()) imgDir.mkdirs();
                    tenAnh = src.getName();
                    File dest = new File("img/" + tenAnh);
                    try {
                        Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                }
            }

            if (isEdit) {
                monSua.setTen(ten);
                monSua.setGia(gia);
                monSua.setLoai(loaiDB);
                if (tenAnh != null) monSua.setAnh(tenAnh);
                dao.update(monSua);
                JOptionPane.showMessageDialog(dialog, "Cập nhật thành công!");
            } else {
                MonAn moi = new MonAn(0, ten, gia, tenAnh, loaiDB);
                dao.insert(moi);
                JOptionPane.showMessageDialog(dialog, "Thêm món thành công!");
            }

            dialog.dispose();
            loadMenu();
        });

        dialog.setBackground(Color.WHITE);
        dialog.setVisible(true);
    }
}