package com.example.pendakian.models;

public class RencanaPendakianHome {
    private int id;
    private String tanggal;
    private String jalur;
    private String status_persiapan;
    private String status_pendakian;

    public RencanaPendakianHome(int id, String tanggal, String jalur, String status_persiapan,
                                String status_pendakian) {
        this.id = id;
        this.tanggal = tanggal;
        this.jalur = jalur;
        this.status_persiapan = status_persiapan;
        this.status_pendakian = status_pendakian;
    }

    // Getter
    public int getId() {
        return id;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getJalur() {
        return jalur;
    }

    public String getStatus_persiapan() {
        return status_persiapan;
    }

    public String getStatus_pendakian() {
        return status_pendakian;
    }

    @Override
    public String toString() {
        return "Tanggal: " + tanggal + "\nJalur: " + jalur + "\nStatus Persiapan: " + getStatus_persiapan()+ "\nStatus Pendakian: " + getStatus_pendakian();
    }
}
