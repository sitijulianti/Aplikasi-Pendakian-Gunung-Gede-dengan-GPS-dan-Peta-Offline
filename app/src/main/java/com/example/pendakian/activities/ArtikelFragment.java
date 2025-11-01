package com.example.pendakian.activities;


import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pendakian.R;
import com.example.pendakian.adapters.ArtikelAdapter;
import com.example.pendakian.models.Artikel;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class ArtikelFragment extends Fragment {

    private RecyclerView recyclerArtikel;
    private ArrayList<Artikel> artikelList = new ArrayList<>();

    public ArtikelFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_artikel, container, false);



        recyclerArtikel = view.findViewById(R.id.recyclerArtikel);
        recyclerArtikel.setLayoutManager(new LinearLayoutManager(getContext()));

        loadArtikelFromJson();

        ArtikelAdapter adapter = new ArtikelAdapter(getContext(), artikelList);
        recyclerArtikel.setAdapter(adapter);

        return view;
    }

    private void loadArtikelFromJson() {
        artikelList.clear(); // Hindari data ganda
        try {
            InputStream is = getContext().getAssets().open("artikel.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            String json = new String(buffer, StandardCharsets.UTF_8);
            JSONArray jsonArray = new JSONArray(json);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                String judul = obj.getString("judul");
                String isi = obj.getString("isi");
                String sumber = obj.getString("sumber");
                String image = obj.getString("image");
                String id = obj.getString("id");

                artikelList.add(new Artikel(id, judul, isi, sumber, image));
            }

            Log.d("ArtikelCheck", "Jumlah artikel dimuat: " + artikelList.size());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}