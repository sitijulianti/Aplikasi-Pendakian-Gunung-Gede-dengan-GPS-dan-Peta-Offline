package com.example.pendakian.models;

public class LatihanFisik {
    private String nama;
    private String isi;

    public LatihanFisik(String nama, String isi) {
        this.nama = nama;
        this.isi = isi;
    }

    public String getNama() {
        return nama;
    }

    public String getIsi() {
        return isi;
    }
}
