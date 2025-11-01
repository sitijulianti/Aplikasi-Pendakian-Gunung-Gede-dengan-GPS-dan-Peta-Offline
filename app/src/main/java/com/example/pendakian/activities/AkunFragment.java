package com.example.pendakian.activities;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.example.pendakian.R;
import com.example.pendakian.utils.DatabaseHelper;

public class AkunFragment extends Fragment {

    private TextView tvUsername, tvEmail;
    private Button btnLogout;
    SharedPreferences sharedPreferences;

    // Konstanta session
    public static final String PREF_NAME = "UserSession";

    public AkunFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_akun, container, false);

        // Inisialisasi view
        tvUsername = view.findViewById(R.id.tvUsername);
        tvEmail = view.findViewById(R.id.tvEmail);
        btnLogout = view.findViewById(R.id.btnLogout);

        sharedPreferences = requireActivity().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String inputEmail = sharedPreferences.getString("EMAIL", "");


        // Ambil data user dari SQLite
        DatabaseHelper dbHelper = new DatabaseHelper(getContext());
        Cursor cursor = dbHelper.getReadableDatabase().rawQuery("SELECT username FROM users WHERE email = ?", new String[]{inputEmail});


        if (cursor != null && cursor.moveToFirst()) {
            String username = cursor.getString(cursor.getColumnIndexOrThrow("username"));

            tvUsername.setText(username);
            tvEmail.setText(inputEmail);

            cursor.close();
        }

        // Logout dengan konfirmasi dan reset session
        btnLogout.setOnClickListener(view1 -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("Konfirmasi Logout")
                    .setMessage("Apakah Anda yakin ingin logout?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        SharedPreferences prefs = requireContext().getSharedPreferences("UserSession", getContext().MODE_PRIVATE);
                        SharedPreferences.Editor editor = prefs.edit();
                        editor.putBoolean("isLoggedIn", false);
                        editor.apply();

                        // Pindah ke halaman login
                        startActivity(new Intent(getContext(), LoginActivity.class));
                        requireActivity().finish();
                    })
                    .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        return view;
    }
}