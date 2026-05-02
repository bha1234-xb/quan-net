package UIUser;

import QuanLyQuanNetB.*;
import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.sql.*;

public class UserThongTinPanel extends JPanel {

    public UserThongTinPanel(KhachHang kh) {
        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblAvatar = new JLabel("👤", SwingConstants.CENTER);
        lblAvatar.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(lblAvatar, gbc);

        JLabel lblTieuDe = new JLabel("THÔNG TIN TÀI KHOẢN", SwingConstants.CENTER);
        lblTieuDe.setFont(new Font("Arial", Font.BOLD, 18));
        lblTieuDe.setForeground(new Color(200, 0, 0));
        gbc.gridy = 1;
        card.add(lblTieuDe, gbc);

        JSeparator sep = new JSeparator();
        gbc.gridy = 2;
        card.add(sep, gbc);

        // Lấy dữ liệu realtime từ DB
        double   soDuDB      = getSoDuTuDB(kh.getMaKH());
        String   tenMayThuc  = getTenMayTuDB(kh.getMaKH());
        int      gioConLai   = getGioConLaiTuDB(kh.getMaKH()); // đơn vị: phút

        gbc.gridwidth = 1;
        String[][] info = {
            {"Họ tên:",        kh.getTenKH()},
            {"Tài khoản:",     kh.getTaiKhoan()},
            {"SĐT:",           kh.getSoDienThoai() != null ? kh.getSoDienThoai() : "-"},
            {"Email:",         kh.getEmail() != null ? kh.getEmail() : "-"},
            {"Số dư:",         String.format("%,.0f đ", soDuDB)},
            {"Máy đang dùng:", tenMayThuc},
        };

        for (int i = 0; i < info.length; i++) {
            gbc.gridy = 3 + i;
            gbc.gridx = 0; gbc.weightx = 0;
            JLabel lbl = new JLabel(info[i][0]);
            lbl.setFont(new Font("Arial", Font.BOLD, 14));
            card.add(lbl, gbc);

            gbc.gridx = 1; gbc.weightx = 1;
            JLabel val = new JLabel(info[i][1]);
            val.setFont(new Font("Arial", Font.PLAIN, 14));
            if (info[i][0].equals("Số dư:")) val.setForeground(new Color(200, 0, 0));
            card.add(val, gbc);
        }

        // ===== GIỜ CHƠI CÒN LẠI TỪ COMBO =====
        int nextRow = 3 + info.length;

        JSeparator sep2 = new JSeparator();
        gbc.gridx = 0; gbc.gridy = nextRow; gbc.gridwidth = 2;
        card.add(sep2, gbc);

        JLabel lblComboTitle = new JLabel("GIỜ CHƠI COMBO", SwingConstants.CENTER);
        lblComboTitle.setFont(new Font("Arial", Font.BOLD, 14));
        lblComboTitle.setForeground(new Color(200, 0, 0));
        gbc.gridy = nextRow + 1;
        card.add(lblComboTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = nextRow + 2;
        JLabel lblGioKey = new JLabel("Giờ chơi còn lại:");
        lblGioKey.setFont(new Font("Arial", Font.BOLD, 14));
        card.add(lblGioKey, gbc);

        gbc.gridx = 1;
        if (gioConLai > 0) {
            // Hiển thị X giờ Y phút với đếm ngược realtime theo giây
            JLabel lblGioVal = new JLabel();
            lblGioVal.setFont(new Font("Arial", Font.BOLD, 14));
            lblGioVal.setForeground(new Color(0, 130, 0));
            card.add(lblGioVal, gbc);

            // Chuyển phút sang giây để đếm ngược
            long[] giayConLai = { (long) gioConLai * 60 };

            // Cập nhật ngay lần đầu
            capNhatNhan(lblGioVal, giayConLai[0]);

            Timer dem = new Timer(1000, e -> {
                giayConLai[0]--;
                if (giayConLai[0] <= 0) {
                    lblGioVal.setText("Hết giờ combo!");
                    lblGioVal.setForeground(Color.RED);
                    ((Timer) e.getSource()).stop();
                } else {
                    capNhatNhan(lblGioVal, giayConLai[0]);
                }
            });
            dem.start();
        } else {
            JLabel lblNoGio = new JLabel("Chưa có giờ chơi combo");
            lblNoGio.setFont(new Font("Arial", Font.ITALIC, 13));
            lblNoGio.setForeground(Color.GRAY);
            card.add(lblNoGio, gbc);
        }

        add(card);
    }

    /** Cập nhật text label theo số giây còn lại */
    private void capNhatNhan(JLabel lbl, long giay) {
        long h = giay / 3600;
        long m = (giay % 3600) / 60;
        long s = giay % 60;
        if (h > 0)
            lbl.setText(String.format("%d giờ %02d phút %02d giây", h, m, s));
        else
            lbl.setText(String.format("%d phút %02d giây", m, s));
    }

    private double getSoDuTuDB(int maKH) {
        String sql = "SELECT SoDu FROM KHACHHANG WHERE MaKH = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKH);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    private String getTenMayTuDB(int maKH) {
        String sql = "SELECT M.TenMay FROM PHIENCHOI PC " +
                     "JOIN MAY M ON PC.MaMay = M.MaMay " +
                     "WHERE PC.MaKH = ? AND PC.ThoiGianKetThuc IS NULL";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKH);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("TenMay");
        } catch (Exception e) { e.printStackTrace(); }
        return "Chưa vào máy";
    }

    /** Lấy giờ combo còn lại từ DB (đơn vị: phút) */
    private int getGioConLaiTuDB(int maKH) {
        String sql = "SELECT GioConLai FROM KHACHHANG WHERE MaKH = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, maKH);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) {
            // Cột GioConLai chưa tồn tại (chưa chạy migration) → trả về 0
        }
        return 0;
    }
}
