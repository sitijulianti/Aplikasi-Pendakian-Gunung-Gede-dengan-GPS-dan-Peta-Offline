package com.example.pendakian.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.pendakian.R;
import com.example.pendakian.utils.DatabaseHelper;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RencanaActivity extends AppCompatActivity {

    private EditText etTanggal;
    private Spinner spinnerJalur;
    private Button btnSimpan;
    private Button btnBatal;
    private DatabaseHelper dbHelper;
    SharedPreferences sharedPreferences;
    public static final String PREF_NAME = "UserSession";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rencana);



        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        etTanggal = findViewById(R.id.etTanggal);
        spinnerJalur = findViewById(R.id.spinnerJalur);
        btnSimpan = findViewById(R.id.btnSimpan);
        btnBatal = findViewById(R.id.btnBatal);

        // Inisialisasi database
        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        // Tampilkan date picker saat klik input tanggal
        etTanggal.setOnClickListener(v -> showDatePicker());

        // Isi spinner jalur dengan pilihan jalur pendakian
        String[] jalurList = {"Pilih Jalur Pendakian","Cibodas", "Gunung Putri", "Salabintana"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, jalurList);
        spinnerJalur.setAdapter(adapter);

        // Simpan data saat tombol ditekan
        btnSimpan.setOnClickListener(v -> simpanRencana());

        btnBatal.setOnClickListener(v -> finish());
    }

    private void showDatePicker() {
        Calendar minDate = Calendar.getInstance();
        minDate.add(Calendar.DAY_OF_MONTH, 1); // H+1

        Calendar maxDate = (Calendar) minDate.clone();
        maxDate.add(Calendar.DAY_OF_MONTH, 89); // Total H+90 dari hari ini

        int tahun = minDate.get(Calendar.YEAR);
        int bulan = minDate.get(Calendar.MONTH);
        int hari = minDate.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedCalendar = Calendar.getInstance();
                    selectedCalendar.set(year, month, dayOfMonth);

                    // Format tanggal ke dalam bentuk: Kamis, 17 Juli 2025
                    SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID"));
                    String formattedDate = sdf.format(selectedCalendar.getTime());

                    etTanggal.setText(formattedDate);

                    // Hapus error setelah tanggal dipilih (jika ada)
                }, tahun, bulan, hari);

        datePickerDialog.getDatePicker().setMinDate(minDate.getTimeInMillis());
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());

        datePickerDialog.show();
    }




    private void simpanRencana() {
        String inputEmail = sharedPreferences.getString("EMAIL", "");
        String tanggal = etTanggal.getText().toString();
        String jalur = spinnerJalur.getSelectedItem() != null
                ? spinnerJalur.getSelectedItem().toString().trim()
                : "";

        // Validasi tanggal kosong
        if (TextUtils.isEmpty(tanggal)) {
            Toast.makeText(this, "Tanggal tidak boleh kosong", Toast.LENGTH_SHORT).show();

            etTanggal.setError("Tanggal tidak boleh kosong");
            etTanggal.requestFocus();
            return;
        } else {
            etTanggal.setError(null);

        }

        // Validasi jalur kosong (jika perlu)
        if (TextUtils.isEmpty(jalur) || jalur.equalsIgnoreCase("Pilih Jalur Pendakian")) {
            Toast.makeText(this, "Silakan pilih jalur pendakian", Toast.LENGTH_SHORT).show();
            spinnerJalur.requestFocus();
            return;
        }

        // Reset atau navigasi
        etTanggal.setText("");
        spinnerJalur.setSelection(0);

    boolean isInserted = dbHelper.insertRencana(tanggal, "Jalur "+jalur, inputEmail);
        if (isInserted) {
            Toast.makeText(this, "Rencana berhasil disimpan", Toast.LENGTH_SHORT).show();
            finish(); // kembali ke activity sebelumnya
        } else {
            Toast.makeText(this, "Gagal menyimpan rencana", Toast.LENGTH_SHORT).show();
        }
    }




}
