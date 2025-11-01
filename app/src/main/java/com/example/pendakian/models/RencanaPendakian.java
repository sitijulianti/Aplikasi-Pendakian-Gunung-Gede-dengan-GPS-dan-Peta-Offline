package com.example.pendakian.models;

import com.mapbox.geojson.LineString;
import com.mapbox.geojson.Point;

import java.util.List;

public class RencanaPendakian {
    private int id;
    private String tanggal;
    private String jalur;
    private String status_persiapan;
    private String status_pendakian;
    private String jarak;
    private String waktu;
    private List<Point> jalurjson;

    public RencanaPendakian(int id, String tanggal, String jalur, String status_persiapan,
                            String status_pendakian, String jarak, String waktu, List<Point> jalurjson) {
        this.id = id;
        this.tanggal = tanggal;
        this.jalur = jalur;
        this.status_persiapan = status_persiapan;
        this.status_pendakian = status_pendakian;
        this.jarak = jarak;
        this.waktu = waktu;
        this.jalurjson = jalurjson;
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

    public String getJarak() {
        return jarak;
    }

    public String getWaktu() {
        return waktu;
    }

    public String getJalurjson() {
        LineString lineString = LineString.fromLngLats(jalurjson);
        return lineString.toJson();
    }


    @Override
    public String toString() {
        return "Tanggal: " + tanggal + "\nJalur: " + jalur + "\nStatus Persiapan: " + getStatus_persiapan()+ "\nStatus Pendakian: " + getStatus_pendakian();
    }
}
