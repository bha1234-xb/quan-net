package QuanLyQuanNetB;

import java.util.List;

public interface QuanLyService {

    boolean themKhach(KhachHang kh);

    boolean chuyenMay(int maKH, int mayMoi);

    boolean goiMon(int maKH, int soMon);

    List<KhachHang> getDanhSachKhachDangChoi();

    List<MayTinh> getDanhSachMay();

    List<MonAn> getMenu();

}