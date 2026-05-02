package UI;

import QuanLyQuanNetB.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.List;

public class ComboPanel extends JPanel {

    private ComboDAO dao = new ComboDAO();
    private JPanel gridPanel;
    private JLabel lblPreviewAnh;
    private JLabel lblTen;
    private JLabel lblGia;
    private JLabel lblGio;
    private Combo comboDangChon = null;

    public ComboPanel() {

        setLayout(new BorderLayout());

        // ===== TOP TOOLBAR =====
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBackground(new Color(245, 245, 245));

        JButton btnThem = new JButton("+ Thêm combo");
        JButton btnSua  = new JButton("✏ Sửa combo");
        JButton btnXoa  = new JButton("🗑 Xóa combo");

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

        // ===== LEFT — LƯỚI COMBO =====
        gridPanel = new JPanel();
        gridPanel.setBackground(Color.WHITE);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        split.setLeftComponent(new JScrollPane(gridPanel));

        // ===== RIGHT — CHI TIẾT =====
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Color.WHITE);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        lblPreviewAnh = new JLabel();
        lblPreviewAnh.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblPreviewAnh.setHorizontalAlignment(SwingConstants.CENTER);
        lblPreviewAnh.setText("← Chọn combo để xem ảnh");
        lblPreviewAnh.setForeground(Color.LIGHT_GRAY);
        lblPreviewAnh.setFont(new Font("Arial", Font.ITALIC, 14));

        lblTen = new JLabel("Tên combo");
        lblTen.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTen.setFont(new Font("Arial", Font.BOLD, 22));

        lblGia = new JLabel("Giá");
        lblGia.setForeground(Color.RED);
        lblGia.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblGia.setFont(new Font("Arial", Font.PLAIN, 18));

        lblGio = new JLabel("");
        lblGio.setForeground(new Color(0, 120, 0));
        lblGio.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblGio.setFont(new Font("Arial", Font.BOLD, 15));

        centerPanel.add(lblPreviewAnh);
        centerPanel.add(Box.createVerticalStrut(16));
        centerPanel.add(lblTen);
        centerPanel.add(Box.createVerticalStrut(8));
        centerPanel.add(lblGia);
        centerPanel.add(Box.createVerticalStrut(4));
        centerPanel.add(lblGio);

        right.add(centerPanel, BorderLayout.CENTER);
        split.setRightComponent(right);

        load();

        // ===== EVENTS =====
        btnThem.addActionListener(e -> showDialog(null));
        btnSua.addActionListener(e -> {
            if (comboDangChon == null) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn combo trước!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }
            showDialog(comboDangChon);
        });
        btnXoa.addActionListener(e -> xoaCombo());
    }

    // ===== LOAD LƯỚI =====
    private void load() {
        gridPanel.removeAll();
        List<Combo> ds = dao.getAll();
        gridPanel.setLayout(new GridLayout(0, 3, 20, 20));

        for (Combo c : ds) {
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));

            JLabel imgLabel = new JLabel();
            imgLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            imgLabel.setPreferredSize(new Dimension(90, 150)); // tỉ lệ 3:5
            imgLabel.setHorizontalAlignment(SwingConstants.CENTER);

            if (c.getAnh() != null && !c.getAnh().isEmpty()) {
                File f = new File("img/" + c.getAnh());
                if (f.exists()) {
                    ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                    imgLabel.setIcon(new ImageIcon(icon.getImage().getScaledInstance(90, 150, Image.SCALE_SMOOTH)));
                } else {
                    imgLabel.setText("🎁");
                    imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
                }
            } else {
                imgLabel.setText("🎁");
                imgLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
            }

            JLabel ten = new JLabel(c.getTen());
            ten.setAlignmentX(Component.CENTER_ALIGNMENT);
            ten.setFont(new Font("Arial", Font.BOLD, 13));

            JLabel gia = new JLabel(String.format("%,.0f đ", c.getGia()));
            gia.setForeground(Color.RED);
            gia.setAlignmentX(Component.CENTER_ALIGNMENT);

            // Hiển thị giờ chơi trên card
            JLabel gio = new JLabel(c.getGioChoi() > 0 ? "⏱ " + c.getGioChoi() + " giờ chơi" : "");
            gio.setForeground(new Color(0, 120, 0));
            gio.setAlignmentX(Component.CENTER_ALIGNMENT);
            gio.setFont(new Font("Arial", Font.BOLD, 12));

            card.add(Box.createVerticalStrut(10));
            card.add(imgLabel);
            card.add(Box.createVerticalStrut(6));
            card.add(ten);
            card.add(gia);
            if (c.getGioChoi() > 0) card.add(gio);
            card.add(Box.createVerticalStrut(10));

            card.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    comboDangChon = c;
                    hienThi(c);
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

    // ===== HIỂN THỊ CHI TIẾT =====
    private void hienThi(Combo c) {
        lblTen.setText(c.getTen());
        lblGia.setText(String.format("%,.0f đ", c.getGia()));
        lblGio.setText(c.getGioChoi() > 0 ? "⏱ " + c.getGioChoi() + " giờ chơi miễn phí" : "");

        if (c.getAnh() != null && !c.getAnh().isEmpty()) {
            File f = new File("img/" + c.getAnh());
            if (f.exists()) {
                // Tỉ lệ 3:5 (portrait): giới hạn chiều cao tối đa 400px
                int h = Math.min(lblPreviewAnh.getParent().getHeight() - 40, 400);
                int w = (int)(h * 3.0 / 5.0);
                if (h <= 40) { h = 350; w = 210; }
                ImageIcon icon = new ImageIcon(f.getAbsolutePath());
                lblPreviewAnh.setIcon(new ImageIcon(icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH)));
                lblPreviewAnh.setText("");
                return;
            }
        }
        lblPreviewAnh.setIcon(null);
        lblPreviewAnh.setText("Không có ảnh");
    }

    // ===== DIALOG THÊM / SỬA =====
    private void showDialog(Combo comboSua) {
        boolean isEdit = (comboSua != null);

        JDialog dialog = new JDialog((Frame) null, isEdit ? "Sửa combo" : "Thêm combo mới", true);
        dialog.setSize(420, 470);
        dialog.setLayout(new BorderLayout());
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        form.setBackground(Color.WHITE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Tên
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Tên combo:"), gbc);
        JTextField txtTen = new JTextField(isEdit ? comboSua.getTen() : "", 20);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(txtTen, gbc);

        // Giá
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Giá (VNĐ):"), gbc);
        JTextField txtGia = new JTextField(isEdit ? String.valueOf((int) comboSua.getGia()) : "", 20);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(txtGia, gbc);

        // Giờ chơi
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        JLabel lblGioChoi = new JLabel("Giờ chơi kèm:");
        lblGioChoi.setToolTipText("Số giờ chơi miễn phí đi kèm combo (ví dụ: 3)");
        form.add(lblGioChoi, gbc);

        JPanel gioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        gioPanel.setBackground(Color.WHITE);
        SpinnerNumberModel spinModel = new SpinnerNumberModel(
                isEdit ? comboSua.getGioChoi() : 0, 0, 24, 1);
        JSpinner spnGio = new JSpinner(spinModel);
        spnGio.setPreferredSize(new Dimension(70, 28));
        JLabel lblGioNote = new JLabel("  giờ");
        lblGioNote.setForeground(Color.GRAY);
        gioPanel.add(spnGio);
        gioPanel.add(lblGioNote);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(gioPanel, gbc);

        // Ảnh
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        form.add(new JLabel("Ảnh combo:"), gbc);

        JPanel anhPanel = new JPanel(new BorderLayout(5, 0));
        anhPanel.setBackground(Color.WHITE);
        JTextField txtAnh = new JTextField(isEdit && comboSua.getAnh() != null ? comboSua.getAnh() : "");
        txtAnh.setEditable(false);
        txtAnh.setBackground(new Color(245, 245, 245));
        JButton btnChonAnh = new JButton("Chọn ảnh...");
        anhPanel.add(txtAnh, BorderLayout.CENTER);
        anhPanel.add(btnChonAnh, BorderLayout.EAST);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(anhPanel, gbc);

        // Preview
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JLabel previewAnh = new JLabel("", SwingConstants.CENTER);
        previewAnh.setPreferredSize(new Dimension(90, 150)); // tỉ lệ 3:5
        previewAnh.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        final String[] anhDuongDan = {null};
        if (isEdit && comboSua.getAnh() != null && !comboSua.getAnh().isEmpty()) {
            File f = new File("img/" + comboSua.getAnh());
            if (f.exists()) {
                ImageIcon ic = new ImageIcon(f.getAbsolutePath());
                previewAnh.setIcon(new ImageIcon(ic.getImage().getScaledInstance(90, 150, Image.SCALE_SMOOTH)));
            }
            anhDuongDan[0] = "img/" + comboSua.getAnh();
        }
        form.add(previewAnh, gbc);

        btnChonAnh.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Ảnh (jpg, png, jpeg)", "jpg", "png", "jpeg"));
            if (fc.showOpenDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                File selected = fc.getSelectedFile();
                txtAnh.setText(selected.getName());
                anhDuongDan[0] = selected.getAbsolutePath();
                ImageIcon ic = new ImageIcon(selected.getAbsolutePath());
                previewAnh.setIcon(new ImageIcon(ic.getImage().getScaledInstance(90, 150, Image.SCALE_SMOOTH)));
            }
        });

        dialog.add(form, BorderLayout.CENTER);

        // Nút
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
            int gioChoi = (Integer) spnGio.getValue();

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

            String tenAnh = isEdit ? comboSua.getAnh() : null;
            if (anhDuongDan[0] != null) {
                File src = new File(anhDuongDan[0]);
                if (src.exists() && !anhDuongDan[0].startsWith("img/")) {
                    File imgDir = new File("img");
                    if (!imgDir.exists()) imgDir.mkdirs();
                    tenAnh = System.currentTimeMillis() + "_" + src.getName();
                    try {
                        Files.copy(src.toPath(), new File("img/" + tenAnh).toPath(), StandardCopyOption.REPLACE_EXISTING);
                    } catch (IOException ex) { ex.printStackTrace(); }
                }
            }

            if (isEdit) {
                comboSua.setTen(ten);
                comboSua.setGia(gia);
                comboSua.setGioChoi(gioChoi);
                if (tenAnh != null) comboSua.setAnh(tenAnh);
                dao.update(comboSua);
                JOptionPane.showMessageDialog(dialog, "Cập nhật thành công!");
            } else {
                dao.insert(new Combo(0, ten, gia, tenAnh, null, gioChoi));
                JOptionPane.showMessageDialog(dialog, "Thêm combo thành công!");
            }

            dialog.dispose();
            load();
        });

        dialog.setVisible(true);
    }

    // ===== XÓA =====
    private void xoaCombo() {
        if (comboDangChon == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn combo trước!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Xóa combo \"" + comboDangChon.getTen() + "\"?",
                "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            dao.delete(comboDangChon.getMa());
            comboDangChon = null;
            lblTen.setText("Tên combo");
            lblGia.setText("Giá");
            lblGio.setText("");
            lblPreviewAnh.setIcon(null);
            lblPreviewAnh.setText("← Chọn combo để xem ảnh");
            load();
            JOptionPane.showMessageDialog(this, "Xóa thành công!");
        }
    }
}
