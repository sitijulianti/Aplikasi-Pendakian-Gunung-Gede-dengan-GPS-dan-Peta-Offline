package com.example.pendakian.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;

import com.example.pendakian.R;
import com.example.pendakian.adapters.LatihanAdapter;
import com.example.pendakian.models.LatihanFisik;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class LatihanActivity extends AppCompatActivity {

    private RecyclerView rvLatihan;
    private LatihanAdapter adapter;
    private List<LatihanFisik> latihanList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_latihan);

        rvLatihan = findViewById(R.id.rvLatihan);
        rvLatihan.setLayoutManager(new LinearLayoutManager(this));

        // load json
        latihanList = loadLatihanFromJson();

        if (latihanList != null && !latihanList.isEmpty()) {
            adapter = new LatihanAdapter(this, latihanList);
            rvLatihan.setAdapter(adapter);
        } else {
            Log.w("LatihanActivity", "Data latihan kosong atau gagal dimuat");
        }
    }

    private List<LatihanFisik> loadLatihanFromJson() {
        String json;
        try {
            InputStream is = getAssets().open("fisik.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            int readBytes = is.read(buffer);
            is.close();

            if (readBytes <= 0) {
                Log.e("LatihanActivity", "File fisik.json kosong");
                return null;
            }

            json = new String(buffer, StandardCharsets.UTF_8);

        } catch (IOException ex) {
            Log.e("LatihanActivity", "Error membaca fisik.json", ex);
            return null;
        }

        try {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<LatihanFisik>>() {}.getType();
            return gson.fromJson(json, listType);
        } catch (JsonSyntaxException e) {
            Log.e("LatihanActivity", "Error parsing JSON fisik.json", e);
            return null;
        }
    }
}
