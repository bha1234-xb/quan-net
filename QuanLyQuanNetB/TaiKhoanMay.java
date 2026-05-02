package QuanLyQuanNetB;

public class TaiKhoanMay {

    private String username;
    private String password;
    private int soMay;

    public TaiKhoanMay(String username, String password, int soMay) {
        this.username = username;
        this.password = password;
        this.soMay = soMay;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public int getSoMay() {
        return soMay;
    }
}