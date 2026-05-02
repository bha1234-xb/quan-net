package QuanLyQuanNetB;

public class MayTinh {

    private int soMay;
    private String tenMay;
    private boolean dangSuDung;

    public MayTinh(int soMay) {
        this.soMay = soMay;
        this.tenMay = "Máy " + soMay;
        this.dangSuDung = false;
    }

    public MayTinh(int soMay, String tenMay) {
        this.soMay = soMay;
        this.tenMay = tenMay;
        this.dangSuDung = false;
    }

    public int getSoMay() { return soMay; }
    public String getTenMay() { return tenMay; }
    public boolean isDangSuDung() { return dangSuDung; }
    public void setDangSuDung(boolean dangSuDung) { this.dangSuDung = dangSuDung; }
}