package com.example.pendakian.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.pendakian.MainActivity;
import com.example.pendakian.PerlengkapanItem;
import com.example.pendakian.R;
import com.example.pendakian.adapters.PerlengkapanAdapter;
import com.example.pendakian.utils.DatabaseHelper;
import com.google.android.material.card.MaterialCardView;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.single.PermissionListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class PrepareActivity extends AppCompatActivity {

    private LinearLayout headerLayoutKetentuan;
    private WebView webViewKetentuan;
    private ImageView ivArrowKetentuan;
    private boolean cardExpandKetentuan = false;

    private LinearLayout headerLayoutLatihanFisik;
    private WebView webViewLatihanFisik;
    private ImageView ivArrowLatihanFisik;
    private boolean cardExpandLatihanFisik = false;

    private LinearLayout headerLayoutWajib;
    private MaterialCardView cardAlatWajib, cardAlatPelengkap, cardPakaian, cardKeselamatan, cardKebersihan, cardAlatDapur, cardKonsumsi;
    private ImageView ivArrowWajib;
    private boolean cardExpandWajib = false;

    private RecyclerView rvAlatWajib, rvAlatPelengkap, rvPakaian, rvKeselamatan, rvkebersihan, rvAlatDapur, rvKonsumsi;

    private List<PerlengkapanItem> alatwajibList = new ArrayList<>();
    private List<PerlengkapanItem> alatpelengkapList = new ArrayList<>();
    private List<PerlengkapanItem> pakaianList = new ArrayList<>();
    private List<PerlengkapanItem> keselamatanList = new ArrayList<>();
    private List<PerlengkapanItem> kebersihandiriList = new ArrayList<>();
    private List<PerlengkapanItem> alatdapurList = new ArrayList<>();
    private List<PerlengkapanItem> konsumsiList = new ArrayList<>();

    private DatabaseHelper dbHelper;

    private PerlengkapanAdapter adapterAlatWajib;
    private PerlengkapanAdapter adapterAlatPelengkap;
    private PerlengkapanAdapter adapterPakaian;
    private PerlengkapanAdapter adapterKeselamatan;
    private PerlengkapanAdapter adapterKebersihan;
    private PerlengkapanAdapter adapterAlatDapur;
    private PerlengkapanAdapter adapterKonsumsi;

    private SharedPreferences preferences;
    private static final String PREFS_NAME = "PerlengkapanPrefs";

    private TextView tvTanggal;
    private TextView tvJalur;

    private String tanggal;
    private String jalur;
    private int rencanaId; // diterima dari Intent

    private Button btnSimpan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getSupportActionBar().hide();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prepare);

        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Inisialisasi database helper
        dbHelper = new DatabaseHelper(this);

        // Ambil ID rencana dari intent
        rencanaId = getIntent().getIntExtra("RENCANA_ID", -1);
        jalur = getIntent().getStringExtra("JALUR");
        tanggal = getIntent().getStringExtra("TANGGAL");

        tvTanggal = findViewById(R.id.tvDate);
        tvJalur = findViewById(R.id.tvJalur);

        tvTanggal.setText(""+tanggal);
        tvJalur.setText(""+jalur);

        headerLayoutKetentuan = findViewById(R.id.headerLayoutKetentuan);
        webViewKetentuan = findViewById(R.id.webViewKetentuan);
        ivArrowKetentuan = findViewById(R.id.ivArrowKetentuan);

        headerLayoutLatihanFisik = findViewById(R.id.headerLayoutLatihanFisik);
        webViewLatihanFisik = findViewById(R.id.webViewLatihanFisik);
        ivArrowLatihanFisik = findViewById(R.id.ivArrowLatihanFisik);

        headerLayoutWajib = findViewById(R.id.headerLayoutWajib);
        cardAlatWajib = findViewById(R.id.cardAlatWajib);
        cardAlatPelengkap = findViewById(R.id.cardAlatPelengkap);
        cardPakaian = findViewById(R.id.cardPakaian);
        cardKeselamatan = findViewById(R.id.cardKeselamatan);
        cardKebersihan = findViewById(R.id.cardKebersihan);
        cardAlatDapur = findViewById(R.id.cardAlatDapur);
        cardKonsumsi = findViewById(R.id.cardKonsumsi);
        ivArrowWajib = findViewById(R.id.ivArrowWajib);

        // Load konten WebView
        webViewKetentuan.getSettings().setJavaScriptEnabled(true);
        webViewKetentuan.loadUrl("file:///android_asset/ketentuan.html");

        webViewLatihanFisik.getSettings().setJavaScriptEnabled(true);
        webViewLatihanFisik.loadUrl("file:///android_asset/latihan_fisik.html");


        headerLayoutKetentuan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cardExpandKetentuan = !cardExpandKetentuan;
                if (cardExpandKetentuan) {
                    webViewKetentuan.setVisibility(View.VISIBLE);
                    ivArrowKetentuan.setImageResource(R.drawable.ic_sharp_expand_less_24);
                } else {
                    webViewKetentuan.setVisibility(View.GONE);
                    ivArrowKetentuan.setImageResource(R.drawable.ic_baseline_expand_more_24);
                }
            }
        });

        headerLayoutLatihanFisik.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cardExpandLatihanFisik = !cardExpandLatihanFisik;
                if (cardExpandLatihanFisik) {
                    webViewLatihanFisik.setVisibility(View.VISIBLE);
                    ivArrowLatihanFisik.setImageResource(R.drawable.ic_sharp_expand_less_24);
                } else {
                    webViewLatihanFisik.setVisibility(View.GONE);
                    ivArrowLatihanFisik.setImageResource(R.drawable.ic_baseline_expand_more_24);
                }
            }
        });

        headerLayoutWajib.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cardExpandWajib = !cardExpandWajib;
                if (cardExpandWajib) {
                    cardAlatWajib.setVisibility(View.VISIBLE);
                    cardAlatPelengkap.setVisibility(View.VISIBLE);
                    cardPakaian.setVisibility(View.VISIBLE);
                    cardKeselamatan.setVisibility(View.VISIBLE);
                    cardKebersihan.setVisibility(View.VISIBLE);
                    cardAlatDapur.setVisibility(View.VISIBLE);
                    cardKonsumsi.setVisibility(View.VISIBLE);
                    ivArrowWajib.setImageResource(R.drawable.ic_sharp_expand_less_24);
                } else {
                    cardAlatWajib.setVisibility(View.GONE);
                    cardAlatPelengkap.setVisibility(View.GONE);
                    cardPakaian.setVisibility(View.GONE);
                    cardKeselamatan.setVisibility(View.GONE);
                    cardKebersihan.setVisibility(View.GONE);
                    cardAlatDapur.setVisibility(View.GONE);
                    cardKonsumsi.setVisibility(View.GONE);
                    ivArrowWajib.setImageResource(R.drawable.ic_baseline_expand_more_24);
                }
            }
        });

        // Inisialisasi tampilan
        rvAlatWajib = findViewById(R.id.rvAlatWajib);
        rvAlatPelengkap = findViewById(R.id.rvAlatPelengkap);
        rvPakaian = findViewById(R.id.rvPakaian);
        rvKeselamatan = findViewById(R.id.rvKeselamatan);
        rvkebersihan = findViewById(R.id.rvKebersihan);
        rvAlatDapur = findViewById(R.id.rvAlatDapur);
        rvKonsumsi = findViewById(R.id.rvKonsumsi);

        alatwajibList = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "alatwajib");
        alatpelengkapList = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "alatpelengkap");
        pakaianList = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "pakaian");
        keselamatanList = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "keselamatan");
        kebersihandiriList = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "kebersihandiri");
        alatdapurList = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "alatdapur");
        konsumsiList = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "konsumsi");

        if (alatwajibList.isEmpty()) {
            // Database kosong, maka isi dari JSON
            String jsonStr = loadJSONFromAssets("perlengkapan.json");
            if (jsonStr != null) {
                try {
                    JSONObject obj = new JSONObject(jsonStr);

                    // Daftar kategori baru dari JSON
                    String[] kategoriList = {
                            "alatwajib", "alatpelengkap", "pakaian", "keselamatan",
                            "kebersihandiri", "alatdapur",
                            "konsumsi"
                    };

                    // Loop setiap kategori
                    for (String kategori : kategoriList) {
                        if (obj.has(kategori)) {
                            JSONArray itemArray = obj.getJSONArray(kategori);
                            for (int i = 0; i < itemArray.length(); i++) {
                                JSONObject item = itemArray.getJSONObject(i);
                                String title = item.getString("title");
                                boolean checked = item.getBoolean("checked");
                                boolean opsional = item.getBoolean("optional");

                                dbHelper.insertPerlengkapan(title, kategori, checked, opsional, rencanaId);
                            }
                        }
                    }

                    // Setelah memasukkan semua, ambil kembali dari database jika perlu
                    alatwajibList       = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "alatwajib");
                    alatpelengkapList   = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "alatpelengkap");
                    pakaianList         = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "pakaian");
                    keselamatanList     = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "keselamatan");
                    kebersihandiriList  = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "kebersihandiri");
                    alatdapurList       = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "alatdapur");
                    konsumsiList        = dbHelper.getAllPerlengkapanByRencanaAndJenis(rencanaId, "konsumsi");

                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(this, e.getLocalizedMessage(), Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "File JSON tidak ditemukan!", Toast.LENGTH_SHORT).show();
            }
        }

        // Atur adapter dengan list yang sudah terisi
        adapterAlatWajib = new PerlengkapanAdapter(alatwajibList, dbHelper);

        adapterAlatPelengkap = new PerlengkapanAdapter(alatpelengkapList, dbHelper);

        adapterPakaian = new PerlengkapanAdapter(pakaianList, dbHelper);

        adapterKeselamatan = new PerlengkapanAdapter(keselamatanList, dbHelper);

        adapterKebersihan = new PerlengkapanAdapter(kebersihandiriList, dbHelper);

        adapterAlatDapur = new PerlengkapanAdapter(alatdapurList, dbHelper);

        adapterKonsumsi = new PerlengkapanAdapter(konsumsiList, dbHelper);

        rvAlatWajib.setLayoutManager(new LinearLayoutManager(this));
        rvAlatPelengkap.setLayoutManager(new LinearLayoutManager(this));
        rvPakaian.setLayoutManager(new LinearLayoutManager(this));
        rvKeselamatan.setLayoutManager(new LinearLayoutManager(this));
        rvkebersihan.setLayoutManager(new LinearLayoutManager(this));
        rvAlatDapur.setLayoutManager(new LinearLayoutManager(this));
        rvKonsumsi.setLayoutManager(new LinearLayoutManager(this));

        rvAlatWajib.setHasFixedSize(true);
        rvAlatPelengkap.setHasFixedSize(true);
        rvPakaian.setHasFixedSize(true);
        rvKeselamatan.setHasFixedSize(true);
        rvkebersihan.setHasFixedSize(true);
        rvAlatDapur.setHasFixedSize(true);
        rvKonsumsi.setHasFixedSize(true);

        rvAlatWajib.setAdapter(adapterAlatWajib);
        rvAlatPelengkap.setAdapter(adapterAlatPelengkap);
        rvPakaian.setAdapter(adapterPakaian);
        rvKeselamatan.setAdapter(adapterKeselamatan);
        rvkebersihan.setAdapter(adapterKebersihan);
        rvAlatDapur.setAdapter(adapterAlatDapur);
        rvKonsumsi.setAdapter(adapterKonsumsi);

        btnSimpan = findViewById(R.id.btnSimpan);

        btnSimpan.setOnClickListener(v -> {
            boolean alatWajibLengkap = semuaDiceklis(alatwajibList);
            boolean alatPelengkapLengkap = semuaDiceklis(alatpelengkapList);
            boolean pakaianLengkap = semuaDiceklis(pakaianList);
            boolean keselamatanLengkap = semuaDiceklis(keselamatanList);
            boolean kebersihanDiriLengkap = semuaDiceklis(kebersihandiriList);
            boolean alatDapurLengkap = semuaDiceklis(alatdapurList);
            boolean konsumsiLengkap = semuaDiceklis(konsumsiList);

            StringBuilder pesan = new StringBuilder("Checklist belum lengkap:\n");

            if (!alatWajibLengkap) pesan.append("- Alat Wajib\n");
            if (!alatPelengkapLengkap) pesan.append("- Alat Pelengkap\n");
            if (!pakaianLengkap) pesan.append("- Pakaian\n");
            if (!keselamatanLengkap) pesan.append("- Keselamatan\n");
            if (!kebersihanDiriLengkap) pesan.append("- Kebersihan Diri\n");
            if (!alatDapurLengkap) pesan.append("- Alat Dapur\n");
            if (!konsumsiLengkap) pesan.append("- Konsumsi\n");

            boolean semuaLengkap = alatWajibLengkap && alatPelengkapLengkap &&
                    pakaianLengkap && keselamatanLengkap &&
                    kebersihanDiriLengkap &&
                    alatDapurLengkap && konsumsiLengkap;

            if (semuaLengkap) {
                Toast.makeText(this, "Semua checklist berhasil disimpan!", Toast.LENGTH_SHORT).show();
                cekPersiapanSelesai(); // Lanjutkan ke fungsi berikutnya
            } else {
                Toast.makeText(this, pesan.toString().trim(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // Membaca file dari folder assets
    private String loadJSONFromAssets(String filename) {
        String json = null;
        try {
            InputStream is = getAssets().open(filename);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return json;
    }

    private boolean semuaDiceklis(List<PerlengkapanItem> list) {
        for (PerlengkapanItem item : list) {
            if (!item.isChecked()) return false;
        }
        return true;
    }

    private void cekPersiapanSelesai() {
        dbHelper.updateStatusPersiapan(rencanaId, "Persiapan Selesai");
        preferences.edit().clear().apply();
        Toast.makeText(this, "Semua persiapan selesai! Silakan akses rute.", Toast.LENGTH_LONG).show();
        // Arahkan ke activity rute jika perlu
        checkLocationPermission();
    }

    private void checkLocationPermission() {
        Dexter.withContext(this)
                .withPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                .withListener(new PermissionListener() {
                    @Override
                    public void onPermissionGranted(PermissionGrantedResponse response) {
                        Intent intent = new Intent(PrepareActivity.this, MainActivity.class);
                        startActivity(intent);
                        finishAffinity();
                    }

                    @Override
                    public void onPermissionDenied(PermissionDeniedResponse response) {

                    }

                    @Override
                    public void onPermissionRationaleShouldBeShown(PermissionRequest permission, PermissionToken token) {
                        token.continuePermissionRequest();
                    }
                })
                .check();
    }
}