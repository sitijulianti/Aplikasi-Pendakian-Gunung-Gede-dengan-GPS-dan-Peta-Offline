package com.example.pendakian.models;

import java.util.Map;

public class Ketentuan {
    private int id;
    private String teks;
    private Map<String, String> detail; // untuk sub poin a, b, c, ...

    public Ketentuan(int id, String teks, Map<String, String> detail) {
        this.id = id;
        this.teks = teks;
        this.detail = detail;
    }

    public int getId() {
        return id;
    }

    public String getTeks() {
        return teks;
    }

    public Map<String, String> getDetail() {
        return detail;
    }

}
