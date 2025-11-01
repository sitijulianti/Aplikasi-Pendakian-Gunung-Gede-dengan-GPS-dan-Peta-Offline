package com.example.pendakian;

public class PerlengkapanItem {
    private int id;
    private String nama;
    private String jenis;        // "pribadi" atau "kelompok"
    private boolean checked;
    private boolean opsional;
    private int rencanaId;       // ID dari rencana pendakian

    // Konstruktor sederhana
    public PerlengkapanItem(String nama) {
        this.nama = nama;
        this.checked = false;
    }

    // Konstruktor lengkap
    public PerlengkapanItem(int id, String nama, String jenis, boolean checked, boolean opsional, int rencanaId) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
        this.checked = checked;
        this.opsional = opsional;
        this.rencanaId = rencanaId;
    }

    // Getter & Setter ID
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Getter & Setter Nama
    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    // Getter & Setter Jenis
    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    // Getter & Setter Checked
    public boolean isChecked() {
        return checked;
    }
    public boolean isOpsional() {
        return opsional;
    }

    public void setChecked(boolean checked) {
        this.checked = checked;
    }

    // Getter & Setter Rencana ID
    public int getRencanaId() {
        return rencanaId;
    }

    public void setRencanaId(int rencanaId) {
        this.rencanaId = rencanaId;
    }
}
