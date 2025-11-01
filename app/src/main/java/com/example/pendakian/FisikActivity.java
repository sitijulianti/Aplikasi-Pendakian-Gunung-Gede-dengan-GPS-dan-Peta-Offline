package com.example.pendakian;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pendakian.adapters.JadwalAdapter;
import com.example.pendakian.models.Jadwal;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FisikActivity extends AppCompatActivity {

    private RecyclerView rvMinggu;
    private JadwalAdapter jadwalAdapter;
    private List<Jadwal> jadwalList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSupportActionBar().hide();
        setContentView(R.layout.activity_fisik);

        rvMinggu = findViewById(R.id.rvMinggu);
        rvMinggu.setLayoutManager(new LinearLayoutManager(this));

        jadwalList = loadJadwalFromJson();

        jadwalAdapter = new JadwalAdapter(this, jadwalList);
        rvMinggu.setAdapter(jadwalAdapter);
    }

//    private String loadJSONFromAsset() {
//        String json = null;
//        try {
//            InputStream is = getAssets().open("latihan.json"); // nama file di folder assets
//            int size = is.available();
//            byte[] buffer = new byte[size];
//            is.read(buffer);
//            is.close();
//            json = new String(buffer, "UTF-8");
//        } catch (IOException ex) {
//            ex.printStackTrace();
//            return null;
//        }
//        return json;
//    }


    private List<Jadwal> loadJadwalFromJson() {
        List<Jadwal> list = new ArrayList<>();
        try {
            String jsonString = loadJSONFromAsset("fisik.json");
            JSONArray jsonArray = new JSONArray(jsonString);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject mingguObj = jsonArray.getJSONObject(i);
                String mingguKe = mingguObj.getString("minggu_ke");

                JSONObject hariObj = mingguObj.getJSONObject("hari");
                List<Jadwal.Hari> hariList = new ArrayList<>();

                Iterator<String> keys = hariObj.keys();
                while (keys.hasNext()) {
                    String hariNama = keys.next();
                    JSONArray kegiatanArray = hariObj.getJSONArray(hariNama);
                    List<Jadwal.Kegiatan> kegiatanList = new ArrayList<>();

                    for (int k = 0; k < kegiatanArray.length(); k++) {
                        JSONObject kegiatanObj = kegiatanArray.getJSONObject(k);
                        String nama = kegiatanObj.getString("nama");
                        String durasi = kegiatanObj.isNull("durasi") ? "" : kegiatanObj.getString("durasi");
                        kegiatanList.add(new Jadwal.Kegiatan(nama, durasi));
                    }
                    hariList.add(new Jadwal.Hari(hariNama, kegiatanList));
                }

                list.add(new Jadwal(mingguKe, hariList));
            }

        } catch (JSONException e) {
            Log.e("JSON_ERROR", "Error parsing JSON", e);
        }
        return list;
    }

    private String loadJSONFromAsset(String filename) {
        String json;
        try {
            InputStream is = getAssets().open(filename);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }
}