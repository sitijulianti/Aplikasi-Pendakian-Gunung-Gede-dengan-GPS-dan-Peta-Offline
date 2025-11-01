package com.example.pendakian.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.example.pendakian.DetailHistoryActivity;
import com.example.pendakian.R;
import com.example.pendakian.models.RencanaPendakian;
import com.example.pendakian.utils.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.mapbox.geojson.LineString;
import com.mapbox.geojson.Point;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class HistoryFragment extends Fragment {

    private ListView listView;
    private TextView tvMessage;
    private DatabaseHelper db;
    private ArrayList<RencanaPendakian> dataList;
    private ArrayAdapter<RencanaPendakian> adapter;

    SharedPreferences sharedPreferences;

    // Konstanta session
    public static final String PREF_NAME = "UserSession";

    public HistoryFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_history, container, false);

        // Inisialisasi View
        tvMessage = view.findViewById(R.id.tvMessage);
        listView = view.findViewById(R.id.listhistory);
        db = new DatabaseHelper(getContext());
        dataList = new ArrayList<>();
        sharedPreferences = requireActivity().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);


        // Adapter
        adapter = new ArrayAdapter<RencanaPendakian>(requireActivity(), R.layout.list_item_history, dataList) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                LayoutInflater inflater = LayoutInflater.from(getContext());
                View view = convertView != null ? convertView : inflater.inflate(R.layout.list_item_history, parent, false);

                RencanaPendakian item = getItem(position);

                TextView textDate = view.findViewById(R.id.textDate);
                TextView textRoute = view.findViewById(R.id.textRoute);
                CardView cardHistory = view.findViewById(R.id.cardHistory);
                MaterialButton btnPreparation = view.findViewById(R.id.btnPreparatioan);
                MaterialButton btnStart = view.findViewById(R.id.btnStart);

                btnPreparation.setText("Persiapan Selesai");
                btnStart.setText("Pendakian Selesai");

                cardHistory.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(getContext(), DetailHistoryActivity.class);
                        intent.putExtra("TANGGAL", item.getTanggal());
                        intent.putExtra("JALUR", item.getJalur());
                        intent.putExtra("JALUR_JSON", item.getJalurjson());
                        intent.putExtra("JARAK", item.getJarak());
                        intent.putExtra("WAKTU", item.getWaktu());
                        startActivity(intent);
                    }
                });

                if (item != null) {
                    textDate.setText(item.getTanggal());
                    textRoute.setText(item.getJalur());
                }

                return view;
            }
        };

        listView.setAdapter(adapter);


        loadHistoryRencanaData();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistoryRencanaData();
        adapter.notifyDataSetChanged();
    }

    private void loadHistoryRencanaData() {
        String inputEmail = sharedPreferences.getString("EMAIL", "");

        dataList.clear();
        Cursor cursor = db.getAllHistoryPendakian(inputEmail);

        if (cursor != null && cursor.moveToFirst()) {
            tvMessage.setVisibility(View.GONE);
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String tanggal = cursor.getString(cursor.getColumnIndexOrThrow("tanggal"));
                String jalur = cursor.getString(cursor.getColumnIndexOrThrow("jalur"));
                String status_persiapan = cursor.getString(cursor.getColumnIndexOrThrow("status_persiapan"));
                String status_pendakian = cursor.getString(cursor.getColumnIndexOrThrow("status_pendakian"));
                String jarak = cursor.getString(cursor.getColumnIndexOrThrow("jarak"));
                String waktu = cursor.getString(cursor.getColumnIndexOrThrow("waktu"));
                String jalurJson = cursor.getString(cursor.getColumnIndexOrThrow("jalurjson")); // pastikan nama kolom sesuai di DB

                // ✅ Parse polyline dari GeoJSON ke List<Point>
                List<Point> routePoints = new ArrayList<>();
                if (jalurJson != null && !jalurJson.isEmpty()) {
                    try {
                        LineString lineString = LineString.fromJson(jalurJson);
                        routePoints = lineString.coordinates();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }

                // ✅ Masukkan ke model
                RencanaPendakian item = new RencanaPendakian(
                        id,
                        tanggal,
                        jalur,
                        status_persiapan,
                        status_pendakian,
                        jarak,
                        waktu,
                        routePoints
                );

                dataList.add(item);

            } while (cursor.moveToNext());
            cursor.close();
            Collections.reverse(dataList);
        } else {
            tvMessage.setVisibility(View.VISIBLE);
        }
    }
}