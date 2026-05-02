package QuanLyQuanNetB;

import java.time.*;
import java.util.*;
import QuanLyQuanNetB.DBConnection;

public class KhachHang {

    private double soDu;
    private int maKH;        // SỬA: String → int
    private String tenKH;
    private int soMay;
    private String soDT;
    private String email = "";
    private String taiKhoan;
    private String matKhau;
    private String tenCombo = "";

    private LocalDateTime thoiGianBatDau;
    private LocalDateTime thoiGianKetThuc;
    private List<MonAn> danhSachMonDaGoi = new ArrayList<>();

    private int gioCombo = 0;
    private double giaCombo = 0;

    // ===== CONSTRUCTOR FULL (dùng cho DAO load từ DB) =====
    public KhachHang(int maKH, String tenKH, int soMay,
                     String sdt, String tk, String mk, double soDu) {
        this.maKH   = maKH;
        this.tenKH  = tenKH;
        this.soMay  = soMay;
        this.soDT   = sdt;
        this.taiKhoan = tk;
        this.matKhau  = mk;
        this.soDu   = soDu;
        this.thoiGianBatDau = LocalDateTime.now();
    }

    // ===== CONSTRUCTOR KHI THÊM MỚI (maKH = 0, DB tự sinh IDENTITY) =====
    public KhachHang(String tenKH, int soMay,
                     String sdt, String tk, String mk) {
        this.maKH   = 0; // chưa có, DB sẽ tự cấp
        this.tenKH  = tenKH;
        this.soMay  = soMay;
        this.soDT   = sdt;
        this.taiKhoan = tk;
        this.matKhau  = mk;
        this.thoiGianBatDau = LocalDateTime.now();
    }

    // ===== GETTER =====
    public int getMaKH()      { return maKH; }
    public void setMaKH(int maKH) { this.maKH = maKH; }

    public String getTenKH()  { return tenKH; }
    public String getHoTen()  { return tenKH; }
    public String getTen()    { return tenKH; }
    public int getSoMay()     { return soMay; }
    public void setSoMay(int soMay) { this.soMay = soMay; }

    public String getSoDienThoai() { return soDT; }
    public String getSoDT()        { return soDT; }
    public void setSoDT(String soDT) { this.soDT = soDT; }

    public String getEmail()         { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTaiKhoan()          { return taiKhoan; }
    public void setTaiKhoan(String tk)   { this.taiKhoan = tk; }

    public String getMatKhau()           { return matKhau; }
    public void setMatKhau(String mk)    { this.matKhau = mk; }

    public double getSoDu()              { return soDu; }
    public void setSoDu(double soDu)     { this.soDu = soDu; }

    public LocalDateTime getThoiGianBatDau() { return thoiGianBatDau; }

    // ===== GỌI MÓN =====
    public void themMon(MonAn mon) { danhSachMonDaGoi.add(mon); }
    public List<MonAn> getDanhSachMonDaGoi() { return danhSachMonDaGoi; }
    public List<MonAn> getDanhSachMon()      { return danhSachMonDaGoi; }

    // ===== TÍNH TIỀN =====
    public double getTienDoAn() {
        double tong = 0;
        for (MonAn mon : danhSachMonDaGoi) tong += mon.getGia();
        return tong;
    }

    public void ketThuc() { thoiGianKetThuc = LocalDateTime.now(); }

    public long tinhSoGioChoi() {
        LocalDateTime ketThuc = (thoiGianKetThuc == null)
                ? LocalDateTime.now() : thoiGianKetThuc;
        long phut = Duration.between(thoiGianBatDau, ketThuc).toMinutes();
        long gio  = phut / 60;
        if (phut % 60 != 0) gio++;
        return gio;
    }

    public double getTienGioChoi() {
        if (gioCombo > 0) return giaCombo;
        return tinhSoGioChoi() * DBConnection.getGiaGio(); // đọc từ DB
    }

    public double getTongTien() { return getTienGioChoi() + getTienDoAn(); }

    // ===== COMBO =====
    public void setCombo(String ten, double gia) { this.tenCombo = ten; this.giaCombo = gia; }
    public void setCombo(int gio, double gia)    { this.gioCombo = gio; this.giaCombo = gia; }
    public int    getGioCombo()  { return gioCombo; }
    public double getGiaCombo()  { return giaCombo; }
    public String getTenCombo()  { return tenCombo; }
    public void setTenCombo(String tenCombo) { this.tenCombo = tenCombo; }

    // ===== UNUSED (giữ để không vỡ chỗ khác) =====
    public boolean conHanTheThang()   { return false; }
    public void kichHoatTheThang()    {}
}