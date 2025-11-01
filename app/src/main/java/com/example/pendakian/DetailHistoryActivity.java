package com.example.pendakian;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.mapbox.geojson.Feature;
import com.mapbox.geojson.FeatureCollection;
import com.mapbox.geojson.LineString;
import com.mapbox.geojson.Point;
import com.mapbox.mapboxsdk.Mapbox;
import com.mapbox.mapboxsdk.annotations.PolylineOptions;
import com.mapbox.mapboxsdk.camera.CameraUpdateFactory;
import com.mapbox.mapboxsdk.geometry.LatLng;
import com.mapbox.mapboxsdk.geometry.LatLngBounds;
import com.mapbox.mapboxsdk.maps.MapView;
import com.mapbox.mapboxsdk.maps.MapboxMap;
import com.mapbox.mapboxsdk.maps.Style;
import com.mapbox.mapboxsdk.style.layers.LineLayer;
import com.mapbox.mapboxsdk.style.layers.Property;
import com.mapbox.mapboxsdk.style.layers.PropertyFactory;
import com.mapbox.mapboxsdk.style.sources.GeoJsonSource;

import java.util.List;

public class DetailHistoryActivity extends AppCompatActivity {

    TextView textTanggal, textJarak, textWaktu, textJalur, tvMessage;
    MapView mapView;
    MapboxMap mapboxMapGlobal;

    private static final String ROUTE_SOURCE_ID = "route-source-id";
    private static final String ROUTE_LAYER_ID = "route-layer-id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSupportActionBar().hide();
        Mapbox.getInstance(this, getString(R.string.mapbox_access_token));
        setContentView(R.layout.activity_detail_history);

        textTanggal = findViewById(R.id.textDate);
        textJarak = findViewById(R.id.tvJarakValue);
        textJalur = findViewById(R.id.textRoute);
        textWaktu = findViewById(R.id.tvWaktuValue);
        tvMessage = findViewById(R.id.tvMessage);
        MaterialButton btnClose = findViewById(R.id.btnClose);

        btnClose.setOnClickListener(v -> finish());

        // Ambil data dari Intent
        String Tanggal = getIntent().getStringExtra("TANGGAL");
        String jalurJson = getIntent().getStringExtra("JALUR_JSON");
        LineString lineString = LineString.fromJson(jalurJson);
        List<Point> jalurPointList = lineString.coordinates(); // sudah dapat list Point
        String Jarak = getIntent().getStringExtra("JARAK");
        String jalur = getIntent().getStringExtra("JALUR");
        String Waktu = getIntent().getStringExtra("WAKTU");

        // Tampilkan ke TextView
        textTanggal.setText(Tanggal);
        textJarak.setText(Jarak);
        textJalur.setText(jalur);
        textWaktu.setText(Waktu);

        // MapView
        mapView = findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);

        if(!jalurPointList.isEmpty() && jalurPointList.size() > 11){
            mapView.getMapAsync(mapboxMap -> {
                mapboxMapGlobal = mapboxMap;

                // Disable semua gesture (supaya tidak bisa swipe, zoom, rotate)
                mapboxMap.getUiSettings().setAllGesturesEnabled(false);

                mapboxMap.setStyle(Style.MAPBOX_STREETS, style -> {
                    // 1️⃣ Tambahkan source
                    GeoJsonSource geoJsonSource = new GeoJsonSource(
                            ROUTE_SOURCE_ID,
                            LineString.fromLngLats(jalurPointList) // hasil dari getIntent tadi
                    );
                    style.addSource(geoJsonSource);

                    // --- Tambahkan LineLayer ---
                    LineLayer lineLayer = new LineLayer(ROUTE_LAYER_ID, ROUTE_SOURCE_ID);
                    lineLayer.setProperties(
                            PropertyFactory.lineColor(Color.parseColor("#ee4e8b")),
                            PropertyFactory.lineWidth(5f),
                            PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND), // biar halus di tikungan
                            PropertyFactory.lineCap(Property.LINE_CAP_ROUND)    // ujung garis membulat
                    );
                    style.addLayer(lineLayer);

                    // --- Atur kamera ---
                    // 3️⃣ Fokus kamera ke jalur (fit bounds)
                    LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
                    for (Point point : jalurPointList) {
                        boundsBuilder.include(new LatLng(point.latitude(), point.longitude()));
                    }

                    LatLngBounds bounds = boundsBuilder.build();
                    mapboxMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100));
                });
            });
        }else {
            tvMessage.setVisibility(View.VISIBLE);
        }
    }

    // Lifecycle MapView
    @Override
    public void onStart() {
        super.onStart();
        mapView.onStart();
    }

    @Override
    public void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    public void onStop() {
        super.onStop();
        mapView.onStop();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
    }
}