package com.example.pendakian.models;

import java.util.List;

public class Jadwal {
    private String mingguKe;
    private List<Hari> hari;

    public Jadwal(String mingguKe, List<Hari> hari) {
        this.mingguKe = mingguKe;
        this.hari = hari;
    }

    public String getMingguKe() {
        return mingguKe;
    }

    public void setMingguKe(String mingguKe) {
        this.mingguKe = mingguKe;
    }

    public List<Hari> getHari() {
        return hari;
    }

    public void setHari(List<Hari> hari) {
        this.hari = hari;
    }

    // ===== Inner Class Hari =====
    public static class Hari {
        private String nama;
        private List<Kegiatan> kegiatan;

        public Hari(String nama, List<Kegiatan> kegiatan) {
            this.nama = nama;
            this.kegiatan = kegiatan;
        }

        public String getNama() {
            return nama;
        }

        public void setNama(String nama) {
            this.nama = nama;
        }

        public List<Kegiatan> getKegiatan() {
            return kegiatan;
        }

        public void setKegiatan(List<Kegiatan> kegiatan) {
            this.kegiatan = kegiatan;
        }
    }

    // ===== Inner Class Kegiatan =====
    public static class Kegiatan {
        private String nama;
        private String durasi;

        public Kegiatan(String nama, String durasi) {
            this.nama = nama;
            this.durasi = durasi;
        }

        public String getNama() {
            return nama;
        }

        public void setNama(String nama) {
            this.nama = nama;
        }

        public String getDurasi() {
            return durasi;
        }

        public void setDurasi(String durasi) {
            this.durasi = durasi;
        }
    }
}