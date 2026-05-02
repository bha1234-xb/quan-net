package QuanLyQuanNetB;

import java.time.LocalDate;

public class KhuyenMai {

    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private double phanTram;

    public KhuyenMai(LocalDate bd, LocalDate kt, double pt){
        this.ngayBatDau = bd;
        this.ngayKetThuc = kt;
        this.phanTram = pt;
    }

    public KhuyenMai(int ngayBD, int thangBD, int namBD, int ngayKT, int thangKT, int namKT, double phanTram) {
        this.ngayBatDau  = LocalDate.of(namBD, thangBD, ngayBD);
        this.ngayKetThuc = LocalDate.of(namKT, thangKT, ngayKT);
        this.phanTram    = phanTram;
    }

    public boolean dangApDung(){
        LocalDate now = LocalDate.now();
        return (now.isEqual(ngayBatDau) || now.isAfter(ngayBatDau)) &&
               (now.isEqual(ngayKetThuc) || now.isBefore(ngayKetThuc));
    }

    public double getPhanTram(){
        return phanTram;
    }
}