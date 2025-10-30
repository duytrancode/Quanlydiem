package com.example.qldiem.models;

public class DiemDanh {
    private int id;
    private String maSv;
    private String tenSV;
    private String maLop;
    private String tenLop;
    private String maMH;
    private String tenMonHoc;
    private String ngayDiemDanh;
    private String trangThai; // "Có mặt", "Vắng có phép", "Vắng không phép"
    private String ghiChu;

    public DiemDanh() {
    }

    public DiemDanh(int id, String maSv, String tenSV, String maLop, String tenLop, 
                    String maMH, String tenMonHoc, String ngayDiemDanh, String trangThai, String ghiChu) {
        this.id = id;
        this.maSv = maSv;
        this.tenSV = tenSV;
        this.maLop = maLop;
        this.tenLop = tenLop;
        this.maMH = maMH;
        this.tenMonHoc = tenMonHoc;
        this.ngayDiemDanh = ngayDiemDanh;
        this.trangThai = trangThai;
        this.ghiChu = ghiChu;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaSv() {
        return maSv;
    }

    public void setMaSv(String maSv) {
        this.maSv = maSv;
    }

    public String getTenSV() {
        return tenSV;
    }

    public void setTenSV(String tenSV) {
        this.tenSV = tenSV;
    }

    public String getMaLop() {
        return maLop;
    }

    public void setMaLop(String maLop) {
        this.maLop = maLop;
    }

    public String getTenLop() {
        return tenLop;
    }

    public void setTenLop(String tenLop) {
        this.tenLop = tenLop;
    }

    public String getMaMH() {
        return maMH;
    }

    public void setMaMH(String maMH) {
        this.maMH = maMH;
    }

    public String getTenMonHoc() {
        return tenMonHoc;
    }

    public void setTenMonHoc(String tenMonHoc) {
        this.tenMonHoc = tenMonHoc;
    }

    public String getNgayDiemDanh() {
        return ngayDiemDanh;
    }

    public void setNgayDiemDanh(String ngayDiemDanh) {
        this.ngayDiemDanh = ngayDiemDanh;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public String getGhiChu() {
        return ghiChu;
    }

    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
