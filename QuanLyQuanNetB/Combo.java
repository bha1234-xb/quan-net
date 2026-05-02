package QuanLyQuanNetB;

public class Combo {

    private int ma;
    private String ten;
    private double gia;
    private String anh;
    private String moTa;
    private int gioChoi; // số giờ chơi kèm theo combo

    // Constructor cũ (tương thích ngược)
    public Combo(int ma, String ten, double gia, String anh, String moTa) {
        this.ma      = ma;
        this.ten     = ten;
        this.gia     = gia;
        this.anh     = anh;
        this.moTa    = moTa;
        this.gioChoi = 0;
    }

    // Constructor mới với giờ chơi
    public Combo(int ma, String ten, double gia, String anh, String moTa, int gioChoi) {
        this.ma      = ma;
        this.ten     = ten;
        this.gia     = gia;
        this.anh     = anh;
        this.moTa    = moTa;
        this.gioChoi = gioChoi;
    }

    public int    getMa()       { return ma; }
    public int    getMaCombo()  { return ma; }
    public String getTen()      { return ten; }
    public double getGia()      { return gia; }
    public String getAnh()      { return anh; }
    public String getMoTa()     { return moTa; }
    public int    getGioChoi()  { return gioChoi; }

    public void setTen(String ten)       { this.ten     = ten; }
    public void setGia(double gia)       { this.gia     = gia; }
    public void setAnh(String anh)       { this.anh     = anh; }
    public void setMoTa(String moTa)     { this.moTa    = moTa; }
    public void setGioChoi(int gioChoi)  { this.gioChoi = gioChoi; }
}
