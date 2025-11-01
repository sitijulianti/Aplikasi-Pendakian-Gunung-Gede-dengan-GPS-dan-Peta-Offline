package com.example.pendakian.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.pendakian.R;
import com.example.pendakian.utils.DatabaseHelper;

public class ResetPasswordActivity extends AppCompatActivity {

    private TextView etEmail, etPassword, etkonfirPassword;
    private Button btnResetPassword;

    DatabaseHelper db;
    SharedPreferences sharedPreferences;

    public static final String PREF_NAME = "UserSession";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSupportActionBar().hide();
        setContentView(R.layout.activity_reset_password);

        db = new DatabaseHelper(this);

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etkonfirPassword = findViewById(R.id.etkonfirPassword);
        btnResetPassword = findViewById(R.id.btnResetPassword);

        btnResetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = etEmail.getText().toString();
                String password = etPassword.getText().toString();
                String confirmPassword = etkonfirPassword.getText().toString();
                if (password.equals(confirmPassword)) {
                    boolean success = db.updatePassword(email, password);

                    if (success) {
                        Toast.makeText(ResetPasswordActivity.this, "Password berhasil diupdate", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(ResetPasswordActivity.this, "Email belum terdaftar", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ResetPasswordActivity.this, "Password yang dimasukan tidak sama", Toast.LENGTH_SHORT).show();
                }

            }
        });
    }
}