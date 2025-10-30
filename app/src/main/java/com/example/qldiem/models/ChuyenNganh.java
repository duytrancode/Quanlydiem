package com.example.qldiem.models;

/**
 * Model class cho bảng CHUYENNGANH (Chuyên ngành)
 */
public class ChuyenNganh {
    private int id;
    private String maChuyenNganh;
    private String tenChuyenNganh;
    private int tongSoTinChi; // Tổng số tín chỉ yêu cầu để tốt nghiệp

    public ChuyenNganh() {
        this.tongSoTinChi = 0;
    }

    public ChuyenNganh(int id, String maChuyenNganh, String tenChuyenNganh) {
        this.id = id;
        this.maChuyenNganh = maChuyenNganh;
        this.tenChuyenNganh = tenChuyenNganh;
        this.tongSoTinChi = 0;
    }

    public ChuyenNganh(String maChuyenNganh, String tenChuyenNganh) {
        this.maChuyenNganh = maChuyenNganh;
        this.tenChuyenNganh = tenChuyenNganh;
        this.tongSoTinChi = 0;
    }
    
    public ChuyenNganh(int id, String maChuyenNganh, String tenChuyenNganh, int tongSoTinChi) {
        this.id = id;
        this.maChuyenNganh = maChuyenNganh;
        this.tenChuyenNganh = tenChuyenNganh;
        this.tongSoTinChi = tongSoTinChi;
    }
    
    public ChuyenNganh(String maChuyenNganh, String tenChuyenNganh, int tongSoTinChi) {
        this.maChuyenNganh = maChuyenNganh;
        this.tenChuyenNganh = tenChuyenNganh;
        this.tongSoTinChi = tongSoTinChi;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaChuyenNganh() {
        return maChuyenNganh;
    }

    public void setMaChuyenNganh(String maChuyenNganh) {
        this.maChuyenNganh = maChuyenNganh;
    }

    public String getTenChuyenNganh() {
        return tenChuyenNganh;
    }

    public void setTenChuyenNganh(String tenChuyenNganh) {
        this.tenChuyenNganh = tenChuyenNganh;
    }

    public int getTongSoTinChi() {
        return tongSoTinChi;
    }

    public void setTongSoTinChi(int tongSoTinChi) {
        this.tongSoTinChi = tongSoTinChi;
    }

    @Override
    public String toString() {
        return tenChuyenNganh;
    }
}
