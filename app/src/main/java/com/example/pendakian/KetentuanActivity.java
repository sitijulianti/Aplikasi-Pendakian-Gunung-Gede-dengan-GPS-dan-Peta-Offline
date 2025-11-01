package com.example.pendakian;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;

import com.example.pendakian.adapters.KetentuanAdapter;
import com.example.pendakian.models.Ketentuan;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KetentuanActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    KetentuanAdapter adapter;
    List<Ketentuan> ketentuanList;
    MaterialButton btnSetuju;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSupportActionBar().hide();
        setContentView(R.layout.activity_ketentuan);

        recyclerView = findViewById(R.id.recyclerKetentuan);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        ketentuanList = loadKetentuanFromJson();
        adapter = new KetentuanAdapter(this, ketentuanList);
        recyclerView.setAdapter(adapter);


    }

    private List<Ketentuan> loadKetentuanFromJson() {
        List<Ketentuan> list = new ArrayList<>();
        try {
            InputStream is = getAssets().open("ketentuan.html");
            byte[] buffer = new byte[is.available()];
            is.read(buffer);
            is.close();

            String json = new String(buffer, StandardCharsets.UTF_8);
            JSONObject jsonObject = new JSONObject(json);
            JSONArray jsonArray = jsonObject.getJSONArray("ketentuan");

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);

                int id = obj.getInt("id");
                String teks = obj.getString("teks");
                Map<String, String> detailMap = null;

                if (obj.has("detail")) {
                    JSONObject detailObj = obj.getJSONObject("detail");
                    detailMap = new HashMap<>();
                    JSONArray keys = detailObj.names();
                    for (int j = 0; j < keys.length(); j++) {
                        String key = keys.getString(j);
                        detailMap.put(key, detailObj.getString(key));
                    }
                }

                list.add(new Ketentuan(id, teks, detailMap));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
