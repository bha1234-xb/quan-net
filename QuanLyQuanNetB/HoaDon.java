package QuanLyQuanNetB;

import java.time.LocalDateTime;

public class HoaDon {

    private int maKH;           // SỬA: String → int (nhất quán với KhachHang)
    private String soDienThoai;
    private String email;
    private LocalDateTime ngayLap;
    private double soTien;

    // Constructor đầy đủ
    public HoaDon(int maKH, String soDienThoai, String email, double soTien) {
        this.maKH = maKH;
        this.soDienThoai = soDienThoai;
        this.email = email;
        this.soTien = soTien;
        this.ngayLap = LocalDateTime.now();
    }

    // Constructor rút gọn
    public HoaDon(int maKH, double soTien) {
        this.maKH = maKH;
        this.soTien = soTien;
        this.soDienThoai = "";
        this.email = "";
        this.ngayLap = LocalDateTime.now();
    }

    public int getMaKH() {
        return maKH;
    }

    public String getSoDienThoai() {
        return soDienThoai;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getNgayLap() {
        return ngayLap;
    }

    public double getSoTien() {
        return soTien;
    }

    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "MaKH: " + maKH +
               " | SĐT: " + soDienThoai +
               " | Email: " + email +
               " | Ngay: " + ngayLap +
               " | So tien: " + soTien;
    }
}
