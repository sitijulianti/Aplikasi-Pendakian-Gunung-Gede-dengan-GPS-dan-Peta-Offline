package com.example.pendakian.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.pendakian.PerlengkapanItem;
import com.mapbox.geojson.LineString;
import com.mapbox.geojson.Point;
import com.mapbox.mapboxsdk.camera.CameraPosition;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "gununggede.db";
    public static final int DATABASE_VERSION = 33;

    // Tabel user
    public static final String TABLE_USER = "users";
    public static final String COL_ID = "id";
    public static final String COL_USERNAME = "username";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";

    // Tabel rencana
    public static final String TABLE_RENCANA = "rencana";
    public static final String COL_RENCANA_ID = "id";
    public static final String COL_TANGGAL = "tanggal";
    public static final String COL_JALUR = "jalur";
    public static final String COL_JALUR_JSON = "jalurjson";
    public static final String COL_JARAK = "jarak";
    public static final String COL_WAKTU = "waktu";
    public static final String COL_STATUS_PERSIAPAN = "status_persiapan";
    public static final String COL_STATUS_PENDAKIAN = "status_pendakian";

    // Tabel perlengkapan
    public static final String TABLE_PERLENGKAPAN = "perlengkapan";
    public static final String COL_PERLENGKAPAN_ID = "id";
    public static final String COL_NAMA = "nama";
    public static final String COL_JENIS = "jenis";
    public static final String COL_IS_CHECKED = "isChecked";
    public static final String COL_IS_OPSIONAL = "isOpsional";
    public static final String COL_RENCANA_ID_FK = "rencana_id";

    // Tabel history_pendakian
    public static final String TABLE_HISTORY = "history_pendakian";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USER + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_USERNAME + " TEXT," +
                COL_EMAIL + " TEXT UNIQUE," +
                COL_PASSWORD + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_RENCANA + " (" +
                COL_RENCANA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_TANGGAL + " TEXT," +
                COL_JALUR + " TEXT," +
                COL_EMAIL + " TEXT," +
                COL_STATUS_PERSIAPAN + " TEXT," +
                COL_STATUS_PENDAKIAN + " TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_PERLENGKAPAN + " (" +
                COL_PERLENGKAPAN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_NAMA + " TEXT," +
                COL_JENIS + " TEXT," +
                COL_IS_CHECKED + " INTEGER," +
                COL_IS_OPSIONAL + " INTEGER," +
                COL_RENCANA_ID_FK + " INTEGER," +
                "FOREIGN KEY(" + COL_RENCANA_ID_FK + ") REFERENCES " + TABLE_RENCANA + "(" + COL_RENCANA_ID + "))");

        db.execSQL("CREATE TABLE " + TABLE_HISTORY + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                COL_TANGGAL + " TEXT," +
                COL_JALUR + " TEXT," +
                COL_JARAK + " TEXT," +
                COL_WAKTU + " TEXT," +
                COL_EMAIL + " TEXT," +
                COL_JALUR_JSON + " TEXT," +
                COL_STATUS_PERSIAPAN + " TEXT," +
                COL_STATUS_PENDAKIAN + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("PRAGMA foreign_keys=OFF;");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PERLENGKAPAN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RENCANA);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORY);
        db.execSQL("PRAGMA foreign_keys=ON;");
        onCreate(db);
    }

    public boolean registerUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_EMAIL, email);
        values.put(COL_PASSWORD, password);
        long result = db.insert(TABLE_USER, null, values);
        db.close();
        return result != -1;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PASSWORD, newPassword);

        // Update row dimana email sama
        int rowsUpdated = db.update(TABLE_USER, values, COL_EMAIL + " = ?", new String[]{email});
        db.close();

        // Jika rowsUpdated > 0 berarti berhasil update
        return rowsUpdated > 0;
    }

    public Cursor getUser() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USER + " LIMIT 1", null);
    }

    public Cursor cekLogin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE " +
                COL_EMAIL + " = ? AND " + COL_PASSWORD + " = ?", new String[]{email, password});
    }

    public boolean insertRencana(String tanggal, String jalur, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TANGGAL, tanggal);
        values.put(COL_JALUR, jalur);
        values.put(COL_EMAIL, email);
        values.put(COL_STATUS_PERSIAPAN, "Lengkapi Persiapan");
        values.put(COL_STATUS_PENDAKIAN, "Lakukan Pendakian");
        long result = db.insert(TABLE_RENCANA, null, values);
        db.close();
        return result != -1;
    }

    public Cursor getAllRencana(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_RENCANA + " WHERE email = ?", new String[]{email});

    }

    public boolean insertPerlengkapan(String nama, String jenis, boolean isChecked, boolean isOpsional, int rencanaId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAMA, nama);
        values.put(COL_JENIS, jenis);
        values.put(COL_IS_CHECKED, isChecked ? 1 : 0);
        values.put(COL_IS_OPSIONAL, isOpsional ? 1 : 0);
        values.put(COL_RENCANA_ID_FK, rencanaId);
        long result = db.insert(TABLE_PERLENGKAPAN, null, values);
        db.close();
        return result != -1;
    }

    public List<PerlengkapanItem> getAllPerlengkapanByRencanaAndJenis(int rencanaId, String jenisFilter) {
        List<PerlengkapanItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PERLENGKAPAN, null,
                COL_RENCANA_ID_FK + " = ? AND " + COL_JENIS + " = ?",
                new String[]{String.valueOf(rencanaId), jenisFilter}, null, null, "id ASC");

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String nama = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA));
                String jenis = cursor.getString(cursor.getColumnIndexOrThrow(COL_JENIS));
                boolean isChecked = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_CHECKED)) == 1;
                boolean isOpsional = cursor.getInt(cursor.getColumnIndexOrThrow(COL_IS_OPSIONAL)) == 1;
                int rencanaIdDb = cursor.getInt(cursor.getColumnIndexOrThrow(COL_RENCANA_ID_FK));

                list.add(new PerlengkapanItem(id, nama, jenis, isChecked, isOpsional, rencanaIdDb));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return list;
    }

    public void updatePerlengkapanCheck(int perlengkapanId, boolean isChecked) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IS_CHECKED, isChecked ? 1 : 0);
        db.update(TABLE_PERLENGKAPAN, values, COL_PERLENGKAPAN_ID + "=?", new String[]{String.valueOf(perlengkapanId)});
        db.close();
    }

    public void updateStatusPersiapan(int rencanaId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("status_persiapan", status);
        db.update(TABLE_RENCANA, values, "id = ?", new String[]{String.valueOf(rencanaId)});
        db.close();
    }

    public void moveRencanaToHistory(
            String jarak,
            String waktu,
            String email,
            List<Point> routeCoordinates) {
        SQLiteDatabase db = this.getWritableDatabase();

        try {
            db.execSQL("PRAGMA foreign_keys=OFF;"); // Matikan sementara FK check

            db.beginTransaction();

            Cursor cursor = db.rawQuery("SELECT tanggal, jalur FROM " + TABLE_RENCANA, null);
            if (cursor.moveToFirst()) {
                do {
                    String tanggal = cursor.getString(cursor.getColumnIndexOrThrow("tanggal"));
                    String jalur = cursor.getString(cursor.getColumnIndexOrThrow("jalur"));

                    // Convert polyline ke JSON
                    String jalurJson = LineString.fromLngLats(routeCoordinates).toJson();

                    ContentValues values = new ContentValues();
                    values.put(COL_TANGGAL, tanggal);
                    values.put(COL_JALUR, jalur);
                    values.put(COL_JARAK, jarak);
                    values.put(COL_WAKTU, waktu);
                    values.put(COL_EMAIL, email);
                    values.put(COL_JALUR_JSON, jalurJson);
                    values.put(COL_STATUS_PERSIAPAN, "Persiapan Selesai");
                    values.put(COL_STATUS_PENDAKIAN, "Pendakian Selesai");

                    // created_at akan otomatis terisi kalau di schema kamu pakai:
                    // created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    db.insert(TABLE_HISTORY, null, values);
                } while (cursor.moveToNext());
            }

            cursor.close();

            // Hapus data dari tabel rencana setelah dipindahkan
            db.delete(TABLE_RENCANA, null, null);

            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace(); // Debug: cetak error
        } finally {
            db.endTransaction();
            db.execSQL("PRAGMA foreign_keys=ON;"); // Hidupkan kembali FK check
            db.close();
        }
    }


    public Cursor getAllHistoryPendakian(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_HISTORY + " WHERE email = ?", new String[]{email});
    }

}
