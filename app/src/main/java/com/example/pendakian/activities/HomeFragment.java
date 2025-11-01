package com.example.pendakian.activities;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.pendakian.FisikActivity;
import com.example.pendakian.KetentuanActivity;
import com.example.pendakian.R;
import com.example.pendakian.models.RencanaPendakian;
import com.example.pendakian.models.RencanaPendakianHome;
import com.example.pendakian.utils.DatabaseHelper;
import com.google.android.material.button.MaterialButton;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.single.PermissionListener;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    private ListView listView;
    private TextView tvMessage;
    private TextView tvGreeting;
    private LinearLayout btnBuatRencana;
    private DatabaseHelper db;
    private ArrayList<RencanaPendakianHome> dataList;
    private ArrayAdapter<RencanaPendakianHome> adapter;
    SharedPreferences sharedPreferences;

    // Konstanta session
    public static final String PREF_NAME = "UserSession";

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);


        tvMessage = view.findViewById(R.id.tvMessage);
        tvGreeting = view.findViewById(R.id.tvGreeting);
        btnBuatRencana = view.findViewById(R.id.btnBuatRencana);
        listView = view.findViewById(R.id.listRencana);
        db = new DatabaseHelper(getContext());
        dataList = new ArrayList<>();
        sharedPreferences = requireActivity().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);


        // Adapter
        adapter = new ArrayAdapter<RencanaPendakianHome>(requireActivity(), R.layout.list_item_home, dataList) {
            @NonNull
            @Override
            public View getView(int position, View convertView, @NonNull ViewGroup parent) {
                LayoutInflater inflater = LayoutInflater.from(getContext());
                View view = convertView != null ? convertView : inflater.inflate(R.layout.list_item_home, parent, false);

                RencanaPendakianHome item = getItem(position);

                TextView textDate = view.findViewById(R.id.textDate);
                TextView textRoute = view.findViewById(R.id.textRoute);
//                MaterialButton btnFisik = view.findViewById(R.id.btnFisik);

                MaterialButton btnPreparation = view.findViewById(R.id.btnPreparatioan);
                MaterialButton btnStart = view.findViewById(R.id.btnStart);

                RencanaPendakianHome selected = dataList.get(position);
                if (selected.getStatus_persiapan().equalsIgnoreCase("Lengkapi Persiapan")) {
                    btnPreparation.setEnabled(true);
                    btnPreparation.setClickable(true);
                    btnPreparation.setBackgroundColor(Color.parseColor("#000000"));       // hitam
                    btnStart.setEnabled(false);
                    btnStart.setClickable(false);
                    btnStart.setBackgroundColor(Color.parseColor("#BDBDBD")); // abu-abu (grey 400)
                } else if (selected.getStatus_persiapan().equalsIgnoreCase("Persiapan Selesai")) {
                    btnPreparation.setText("Persiapan Selesai");
                    btnPreparation.setEnabled(false);
                    btnPreparation.setClickable(false);
                    btnPreparation.setBackgroundColor(Color.parseColor("#BDBDBD")); // abu-abu (grey 400)
                    btnStart.setEnabled(true);
                    btnStart.setClickable(true);
                    btnStart.setBackgroundColor(Color.parseColor("#000000"));       // hitam
                }

                if (item != null) {
                    textDate.setText(item.getTanggal());
                    textRoute.setText(item.getJalur());

                    btnPreparation.setOnClickListener(view1 -> {
                        Intent intent = new Intent(getContext(), PrepareActivity.class);
                        intent.putExtra("RENCANA_ID", selected.getId());
                        intent.putExtra("TANGGAL", selected.getTanggal());
                        intent.putExtra("JALUR", selected.getJalur());
                        startActivity(intent);
                    });
//                    btnFisik.setOnClickListener(view1 -> {
//                        Intent intent = new Intent(getContext(), FisikActivity.class);
//                        startActivity(intent);
//                    });


                    btnStart.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            RencanaPendakianHome selected = dataList.get(position);
                            checkLocationPermission(selected.getId(), selected.getTanggal(), selected.getJalur());
                        }
                    });
                }

                return view;
            }
        };

        listView.setAdapter(adapter);


        btnBuatRencana.setOnClickListener(v -> {
            if (!dataList.isEmpty()) {
                Toast.makeText(getContext(), "Selesaikan pendakian terlebih dahulu", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(getContext(), RencanaActivity.class));
            }
        });

        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        String inputEmail = sharedPreferences.getString("EMAIL", "");

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT username FROM users WHERE email = ?", new String[]{inputEmail});

        if (cursor != null && cursor.moveToFirst()) {
            String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));

            tvGreeting.setText("Hallo, " + username);
        }

        if (cursor != null) {
            cursor.close();
        }

        loadRencanaData();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRencanaData();
        adapter.notifyDataSetChanged();
    }

    private void checkLocationPermission(int selectedId, String tanggal, String jalur) {
        Dexter.withContext(getContext())
                .withPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                .withListener(new PermissionListener() {
                    @Override
                    public void onPermissionGranted(PermissionGrantedResponse response) {
                        Intent intent = new Intent(getContext(), MapActivity.class);
                        intent.putExtra("RENCANA_ID", selectedId);
                        intent.putExtra("TANGGAL", tanggal);
                        intent.putExtra("JALUR", jalur);
                        startActivity(intent);
                    }

                    @Override
                    public void onPermissionDenied(PermissionDeniedResponse response) {
                        Toast.makeText(getContext(), "Izin lokasi ditolak", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onPermissionRationaleShouldBeShown(PermissionRequest permission, PermissionToken token) {
                        token.continuePermissionRequest();
                    }
                })
                .check();
    }

    private void loadRencanaData() {
        String inputEmail = sharedPreferences.getString("EMAIL", "");

        dataList.clear();
        Cursor cursor = db.getAllRencana(inputEmail);

        if (cursor != null && cursor.moveToFirst()) {
            tvMessage.setVisibility(View.GONE);
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String tanggal = cursor.getString(cursor.getColumnIndexOrThrow("tanggal"));
                String jalur = cursor.getString(cursor.getColumnIndexOrThrow("jalur"));
                String status_persiapan = cursor.getString(cursor.getColumnIndexOrThrow("status_persiapan"));
                String status_pendakian = cursor.getString(cursor.getColumnIndexOrThrow("status_pendakian"));

                dataList.add(new RencanaPendakianHome(id, tanggal, jalur, status_persiapan, status_pendakian));
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            tvMessage.setVisibility(View.VISIBLE);
        }
    }
}
