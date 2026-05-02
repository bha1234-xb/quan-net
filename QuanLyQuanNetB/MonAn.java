package QuanLyQuanNetB;

public class MonAn {

    private int ma;
    private String ten;
    private double gia;
    private String anh;
    private String loai;

    public MonAn(int ma, String ten, double gia, String anh) {
        this.ma = ma;
        this.ten = ten;
        this.gia = gia;
        this.anh = anh;
        this.loai = "MonAn";
    }

    public MonAn(int ma, String ten, double gia, String anh, String loai) {
        this.ma = ma;
        this.ten = ten;
        this.gia = gia;
        this.anh = anh;
        this.loai = loai;
    }

    public int getMa() { return ma; }
    public String getTen() { return ten; }
    public double getGia() { return gia; }
    public String getAnh() { return anh; }
    public String getLoai() { return loai; }

    public void setTen(String ten) { this.ten = ten; }
    public void setGia(double gia) { this.gia = gia; }
    public void setAnh(String anh) { this.anh = anh; }
    public void setLoai(String loai) { this.loai = loai; }

    public Object getTenMon() { return ten; }
}