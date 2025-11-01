package com.example.pendakian;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;

import android.content.Intent;

import android.os.Handler;

import com.example.pendakian.activities.LoginActivity;


public class FlashScreenActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2000 ms = 2 detik

    SharedPreferences sharedPreferences;

    // Konstanta session
    public static final String PREF_NAME = "UserSession";
    public static final String KEY_IS_LOGGED_IN = "isLoggedIn";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSupportActionBar().hide();
        setContentView(R.layout.activity_flash_screen);

        // Handler untuk delay selama 2 detik
        new Handler().postDelayed(() -> {
            // ✅ Cek session login
            sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
            if (sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)) {
                // Jika sudah login → langsung ke dashboard
                startActivity(new Intent(FlashScreenActivity.this, MainActivity.class));
                finish();
            } else {
                startActivity(new Intent(FlashScreenActivity.this, LoginActivity.class));
                finish();
            }

        }, SPLASH_DELAY);
}

}