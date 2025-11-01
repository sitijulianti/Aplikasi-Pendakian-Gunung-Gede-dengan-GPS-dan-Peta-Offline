package com.example.pendakian.models;

public class Artikel {
    private String id;
    private String judul;
    private String isi;
    private String sumber;
    private String image;

    public Artikel(String id, String judul, String isi, String sumber, String image) {
        this.id = id;
        this.judul = judul;
        this.isi = isi;
        this.sumber = sumber;
        this.image = image;
    }

    public String getId() {
        return id
                ;
    }

    public String getJudul() {
        return judul;
    }

    public String getIsi() {
        return isi;
    }

    public String getSumber() {
        return sumber;
    }

    public String getImage() {
        return image;
    }
}
