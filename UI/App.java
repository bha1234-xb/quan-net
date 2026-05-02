package UI;

public class App {
    public static void main(String[] args) {
        java.sql.Connection conn = QuanLyQuanNetB.DBConnection.getConnection();
        System.out.println("Ket noi: " + (conn != null ? "THANH CONG" : "THAT BAI"));

        new DangNhapUI().setVisible(true);
    }
}