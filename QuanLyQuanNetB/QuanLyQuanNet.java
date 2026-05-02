package QuanLyQuanNetB;

import java.util.*;
import java.sql.*;

public abstract class QuanLyQuanNet implements QuanLyService, ThanhToanService {

    private ComboDAO comboDAO = new ComboDAO();
    private MonAnDAO monAnDAO = new MonAnDAO();

    protected List<KhachHang> danhSachKhach = new ArrayList<>();
    protected List<MayTinh> danhSachMay = new ArrayList<>();
    private List<MonAn> danhSachMon = new ArrayList<>();
    private List<TaiKhoanMay> danhSachTaiKhoan = new ArrayList<>();

    private KhuyenMai khuyenMai = null;

    // ================= INIT =================
    public QuanLyQuanNet(int soLuongMay) {
        danhSachMay = new ArrayList<>();
        danhSachTaiKhoan = new ArrayList<>();
        loadMayFromDB();
        loadMenuFromDB();
    }

    public void loadMayFromDB() {
        danhSachMay.clear();
        // Lấy danh sách máy, kèm kiểm tra xem máy có phiên chơi đang mở không
        String sql = "SELECT M.MaMay, M.TenMay, " +
                     "  CASE WHEN EXISTS (" +
                     "    SELECT 1 FROM PHIENCHOI PC " +
                     "    WHERE PC.MaMay = M.MaMay AND PC.ThoiGianKetThuc IS NULL" +
                     "  ) THEN 1 ELSE 0 END AS DangSuDung " +
                     "FROM MAY M WHERE M.IsDeleted = 0 ORDER BY M.MaMay";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MayTinh may = new MayTinh(
                    rs.getInt("MaMay"),
                    rs.getString("TenMay")
                );
                may.setDangSuDung(rs.getInt("DangSuDung") == 1);
                danhSachMay.add(may);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= MENU =================
    public void loadMenuFromDB() {
        danhSachMon = monAnDAO.getAll();
    }

    @Override
    public List<MonAn> getMenu() {
        return danhSachMon;
    }

    // ================= COMBO =================
    public List<Combo> getDanhSachCombo() {
        return comboDAO.getAll();
    }

    // ================= KHÁCH =================
    @Override
    public boolean themKhach(KhachHang kh) {
        for (MayTinh may : danhSachMay) {
            if (may.getSoMay() == kh.getSoMay() && !may.isDangSuDung()) {
                may.setDangSuDung(true);
                danhSachKhach.add(kh);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean chuyenMay(int maKH, int mayMoi) {
        for (KhachHang kh : danhSachKhach) {
            if (kh.getMaKH() == maKH ) {
                for (MayTinh may : danhSachMay) {
                    if (may.getSoMay() == mayMoi && !may.isDangSuDung()) {
                        for (MayTinh m : danhSachMay) {
                            if (m.getSoMay() == kh.getSoMay()) {
                                m.setDangSuDung(false);
                            }
                        }
                        may.setDangSuDung(true);
                        kh.setSoMay(mayMoi);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public boolean goiMon(int maKH, int soMon) {
        for (KhachHang kh : danhSachKhach) {
            if (kh.getMaKH() == maKH) {
                if (soMon >= 1 && soMon <= danhSachMon.size()) {
                    kh.themMon(danhSachMon.get(soMon - 1));
                    return true;
                }
            }
        }
        return false;
    }

    // ================= THANH TOÁN =================
    @Override
    public String thanhToan(int maKH) {
        Iterator<KhachHang> it = danhSachKhach.iterator();
        while (it.hasNext()) {
            KhachHang kh = it.next();
            if (kh.getMaKH() == maKH ) {
                kh.ketThuc();
                long soGio = kh.tinhSoGioChoi();
                double tienGio = (kh.getGiaCombo() > 0) ? kh.getGiaCombo()
               : soGio * DBConnection.getGiaGio();
                double tong = tienGio + kh.getTienDoAn();
                double giam = 0;
                if (khuyenMai != null && khuyenMai.dangApDung()) {
                    giam = tong * (khuyenMai.getPhanTram() / 100);
                }
                tong -= giam;

                try (Connection conn = DBConnection.getConnection()) {
                    // 1. Ghi hóa đơn
                    String sqlHD = "INSERT INTO HOADON (MaPhien, MaTK, TongTien, ThoiDiemThanhToan, TrangThai) VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement psHD = conn.prepareStatement(sqlHD);
                    psHD.setNull(1, Types.INTEGER);
                    psHD.setInt(2, DBConnection.currentMaTK);
                    psHD.setDouble(3, tong);
                    psHD.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
                    psHD.setString(5, "DaThanhToan");
                    psHD.executeUpdate();

                    // 2. Trừ số dư của khách hàng trong DB
                    if (kh.getMaKH() > 0) {
                        String sqlSD = "UPDATE KHACHHANG SET SoDu = SoDu - ? WHERE MaKH = ? AND SoDu >= ?";
                        PreparedStatement psSD = conn.prepareStatement(sqlSD);
                        psSD.setDouble(1, tong);
                        psSD.setInt(2, kh.getMaKH());
                        psSD.setDouble(3, tong);
                        psSD.executeUpdate();
                        // Cập nhật object trong RAM
                        kh.setSoDu(Math.max(0, kh.getSoDu() - tong));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                for (MayTinh m : danhSachMay) {
                    if (m.getSoMay() == kh.getSoMay()) {
                        m.setDangSuDung(false);
                    }
                }
                it.remove();
                return "Tổng tiền: " + tong;
            }
        }
        return "Không tìm thấy khách!";
    }

    // ================= DOANH THU =================
    @Override
    public double tinhDoanhThuTheoThang(int thang, int nam) {
        double tong = 0;
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT SUM(TongTien) FROM HOADON WHERE MONTH(ThoiDiemThanhToan)=? AND YEAR(ThoiDiemThanhToan)=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) tong = rs.getDouble(1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tong;
    }

    // ================= KHÁC =================
    public List<TaiKhoanMay> getDanhSachTaiKhoan() {
        return danhSachTaiKhoan;
    }

    public boolean themMay(String username, String password) {
        int soMay = danhSachMay.isEmpty() ? 1 : danhSachMay.get(danhSachMay.size() - 1).getSoMay() + 1;
        String tenMay = "Máy " + soMay;

        // Lưu vào SQL
        String sql = "INSERT INTO MAY (TenMay, TrangThai, IsDeleted) VALUES (?, N'Trống', 0)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenMay);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }

        danhSachTaiKhoan.add(new TaiKhoanMay(username, password, soMay));
        danhSachMay.add(new MayTinh(soMay, tenMay));
        return true;
    }

    public void taoKhuyenMai(int ngayBD, int thangBD, int namBD,
                             int ngayKT, int thangKT, int namKT,
                             double phanTram) {
        this.khuyenMai = new KhuyenMai(ngayBD, thangBD, namBD, ngayKT, thangKT, namKT, phanTram);
    }

    /** Trả về khuyến mãi hiện tại (null nếu chưa có) */
    public KhuyenMai getKhuyenMai() {
        return khuyenMai;
    }

    @Override
    public void caiDatKhuyenMai(double phanTram) {}
}