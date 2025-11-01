package com.example.pendakian.activities;

import android.os.Bundle;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pendakian.R;

public class DetailArtikelActivity extends AppCompatActivity {

    WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSupportActionBar().hide();
        setContentView(R.layout.activity_detail_artikel);

        webView = findViewById(R.id.wvArtikel);
        webView.getSettings().setJavaScriptEnabled(true);

        // Ambil data dari Intent
        String id = getIntent().getStringExtra("id");
        switch (id){
            case "1":
                webView.loadUrl("file:///android_asset/artikel1.html");

                break;
        }
        switch (id){
            case "2":
                webView.loadUrl("file:///android_asset/artikel2.html");
                break;
        }
        switch (id){
            case "3":
                webView.loadUrl("file:///android_asset/artikel3.html");
                break;
        }
        switch (id){
            case "4":
                webView.loadUrl("file:///android_asset/artikel4.html");
                break;
        }
        switch (id){
            case "5":
                webView.loadUrl("file:///android_asset/artikel5.html");
                break;
        }
        switch (id){
            case "6":
                webView.loadUrl("file:///android_asset/artikel6.html");
                break;
        }
        switch (id){
            case "7":
                webView.loadUrl("file:///android_asset/artikel7.html");
                break;
        }
        switch (id){
            case "8":
                webView.loadUrl("file:///android_asset/artikel8.html");
                break;
        }
    }
}
