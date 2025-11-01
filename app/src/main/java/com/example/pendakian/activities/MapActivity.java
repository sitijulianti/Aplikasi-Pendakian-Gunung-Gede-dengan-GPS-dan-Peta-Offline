package com.example.pendakian.activities;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.example.pendakian.LocationTrackingService;
import com.example.pendakian.MainActivity;
import com.example.pendakian.R;
import com.example.pendakian.utils.DatabaseHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.mapbox.android.core.location.LocationEngine;
import com.mapbox.android.core.location.LocationEngineCallback;
import com.mapbox.android.core.location.LocationEngineProvider;
import com.mapbox.android.core.location.LocationEngineRequest;
import com.mapbox.android.core.location.LocationEngineResult;
import com.mapbox.android.core.permissions.PermissionsManager;
import com.mapbox.geojson.Feature;
import com.mapbox.geojson.FeatureCollection;
import com.mapbox.geojson.LineString;
import com.mapbox.geojson.Point;
import com.mapbox.mapboxsdk.Mapbox;
import com.mapbox.mapboxsdk.annotations.IconFactory;
import com.mapbox.mapboxsdk.annotations.MarkerOptions;
import com.mapbox.mapboxsdk.annotations.PolylineOptions;
import com.mapbox.mapboxsdk.camera.CameraUpdateFactory;
import com.mapbox.mapboxsdk.geometry.LatLng;
import com.mapbox.mapboxsdk.geometry.LatLngBounds;
import com.mapbox.mapboxsdk.maps.MapView;
import com.mapbox.mapboxsdk.maps.Style;
import com.mapbox.mapboxsdk.maps.MapboxMap;
import com.mapbox.mapboxsdk.location.LocationComponent;
import com.mapbox.mapboxsdk.location.LocationComponentActivationOptions;
import com.mapbox.mapboxsdk.location.modes.CameraMode;
import com.mapbox.mapboxsdk.location.modes.RenderMode;
import com.mapbox.mapboxsdk.offline.OfflineManager;
import com.mapbox.mapboxsdk.offline.OfflineRegion;
import com.mapbox.mapboxsdk.offline.OfflineRegionError;
import com.mapbox.mapboxsdk.offline.OfflineRegionStatus;
import com.mapbox.mapboxsdk.offline.OfflineTilePyramidRegionDefinition;
import com.mapbox.mapboxsdk.style.layers.LineLayer;
import com.mapbox.mapboxsdk.style.layers.PropertyFactory;
import com.mapbox.mapboxsdk.style.sources.GeoJsonSource;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

public class MapActivity extends AppCompatActivity {

    private MapView mapView;
    private MapboxMap mapboxMap;
    private OfflineManager offlineManager;
    private static final String REGION_NAME = "gunung-gede-offline";
    private static final String PREF_KEY = "gede_downloaded";
    private static final int REQUEST_LOCATION_PERMISSION = 1;

    private double CENTER_LAT = -6.757591;
    private double CENTER_LON = 107.008544;
    private final double DISTANCE_KM = 20.0;
    private int rencanaId; // diterima dari Intent
    private DatabaseHelper dbHelper;
    private String tanggal;
    private String jalur;

    SharedPreferences sharedPreferences;
    public static final String PREF_NAME = "UserSession";

    private AlertDialog downloadDialog;
    private Button btnMulai;
    private ProgressBar progressBar;
    private TextView textProgress;
    private SharedPreferences prefs;

    private long waktuMulai = 0L;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnable;
    private TextView textWaktuAngka;
    private CardView cardWaktuTempuh;
    private TextView textJarakAngka;
    FloatingActionButton fabMyLocation;


    private List<Point> routeCoordinates = new ArrayList<>();
    private GeoJsonSource routeSource;
    private static final String ROUTE_SOURCE_ID = "route-source-id";
    private static final String ROUTE_LAYER_ID = "route-layer-id";

    // BroadcastReceiver untuk menerima lokasi dari service
    private final BroadcastReceiver locationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            double lat = intent.getDoubleExtra("lat", 0);
            double lng = intent.getDoubleExtra("lng", 0);

            // Tambahkan titik ke rute
            Point currentPoint = Point.fromLngLat(lng, lat);
            routeCoordinates.add(currentPoint);
            updateRouteLine();
        }
    };

    @Override
    public void onBackPressed() {
        if (!btnMulai.getText().equals("SELESAI")) {
            super.onBackPressed();
        }

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSupportActionBar().hide();
        Mapbox.getInstance(this, getString(R.string.mapbox_access_token));
        setContentView(R.layout.activity_map);
        rencanaId = getIntent().getIntExtra("RENCANA_ID", -1);
        jalur = getIntent().getStringExtra("JALUR");
        sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        fabMyLocation = findViewById(R.id.fabMyLocation);
        switch (jalur) {
            case "Jalur Gunung Putri":
                CENTER_LAT = -6.757591;
                CENTER_LON = 107.008544;
                break;
            case "Jalur Cibodas":
                CENTER_LAT = -6.740333;
                CENTER_LON = 107.00336801;
                break;
            case "Jalur Salabintana":
                CENTER_LAT = -6.8483605715379;
                CENTER_LON = 106.96142946482583;
                break;
        }

        tanggal = getIntent().getStringExtra("TANGGAL");
        prefs = getSharedPreferences("offline", MODE_PRIVATE);
        mapView = findViewById(R.id.mapView);
        btnMulai = findViewById(R.id.btnMulai);
        textJarakAngka = findViewById(R.id.textJarakAngka);
        cardWaktuTempuh = findViewById(R.id.cardWaktuTempuh);
        textWaktuAngka = findViewById(R.id.textWaktuAngka);
        mapView.onCreate(savedInstanceState);

        dbHelper = new DatabaseHelper(this);

        offlineManager = OfflineManager.getInstance(this);


        // Mulai tracking lokasi
        startLocationTrackingService();

        mapView.getMapAsync(mapboxMap -> {
            this.mapboxMap = mapboxMap;

            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                        REQUEST_LOCATION_PERMISSION
                );

            } else {
                mapboxMap.setStyle(Style.MAPBOX_STREETS, style -> {
                    enableLocationComponent();
                    checkJarak();

                    fabMyLocation.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            checkJarak();
                        }
                    });

                    // Tambahkan GeoJsonSource kosong dulu
                    routeSource = new GeoJsonSource(ROUTE_SOURCE_ID, FeatureCollection.fromFeatures(new Feature[]{}));
                    style.addSource(routeSource);

                    // Tambahkan LineLayer untuk jejak
                    LineLayer lineLayer = new LineLayer(ROUTE_LAYER_ID, ROUTE_SOURCE_ID);
                    lineLayer.setProperties(
                            PropertyFactory.lineColor(Color.parseColor("#ee4e8b")),
                            PropertyFactory.lineWidth(5f)
                    );
                    style.addLayer(lineLayer);

                    // ✅ Marker Pos Simaksi Gunung Putri
                    LatLng PutriPosSimaksi = new LatLng(-6.757591, 107.008544);
                    Drawable drawablePutriPosSimaksi = ContextCompat.getDrawable(MapActivity.this, R.drawable.start_32);
                    Bitmap bitmapPutriPosSimaksi = ((BitmapDrawable) drawablePutriPosSimaksi).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(PutriPosSimaksi)
                            .title("Pos Simaksi Via Gunung Putri (1.614 MDPL) \n Ke Pos Baru / Pemantauan ±0,48km ")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapPutriPosSimaksi)));

                    // ✅ Marker pos baru pemantauan
                    LatLng PutriPosBaru = new LatLng(-6.76080102, 107.00568401);
                    Drawable drawablePutriPosBaru = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapPutriPosBaru = ((BitmapDrawable) drawablePutriPosBaru).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(PutriPosBaru)
                            .title("Pos Baru / Pemantauan (1.697 MDPL) \n Ke Pos 1 Information Center ±1,13km ")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapPutriPosBaru)));

                    // ✅ Marker pos 1 Information Center
                    LatLng PutriPos1 = new LatLng(-6.76769597, 107.00135401);
                    Drawable drawablePutriPos1 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapPutriPos1 = ((BitmapDrawable) drawablePutriPos1).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(PutriPos1)
                            .title("Pos 1 Information Center (1.891 MDPL) \n Ke Pos 2 Legok Leunca ±0,43km ")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapPutriPos1)));

                    // ✅ Marker pos 2 legok Leunca
                    LatLng PutriPos2 = new LatLng(-6.76990301, 106.99866702);
                    Drawable drawablePutriPos2 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapPutriPos2 = ((BitmapDrawable) drawablePutriPos2).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(PutriPos2)
                            .title("Pos 2 Legok Leunca (1.994 MDPL) \n Ke Pos 3 Buntut Lutung ±1,01km ")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapPutriPos2)));

                    // ✅ Marker pos 3 Buntut Lutung
                    LatLng PutriPos3 = new LatLng(-6.77623001, 106.99324904);
                    Drawable drawablePutriPos3 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapPutriPos3 = ((BitmapDrawable) drawablePutriPos3).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(PutriPos3)
                            .title("Pos 3 Buntut Lutung (2.258 MDPL) \n Ke Pos Bayangan L.Saketeng ±0,54km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapPutriPos3)));

                    // ✅ Marker pos 3 Buntut Lutung
                    LatLng PutriPos3air = new LatLng(-6.77623000, 106.99329904);
                    Drawable drawablePutriPos3air = ContextCompat.getDrawable(MapActivity.this, R.drawable.sumber_air_24);
                    Bitmap bitmapPutriPos3air = ((BitmapDrawable) drawablePutriPos3air).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(PutriPos3air)
                            .title("Penampungan Mata Air")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapPutriPos3air)));

                    // ✅ Marker pos bayangan L.Saketeng
                    LatLng PutriPosBayangan = new LatLng(-6.78019498, 106.99192797);
                    Drawable drawablePutriPosBayangan = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapPutriPosBayangan = ((BitmapDrawable) drawablePutriPosBayangan).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(PutriPosBayangan)
                            .title("Pos Bayangan L.Saketeng (2.486 MDPL) \n Ke Pos 4 Simpang Maleber ±0,33km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapPutriPosBayangan)));

                    // ✅ Marker pos 4 Simpang Maleber
                    LatLng PutriPos4 = new LatLng(-6.78275499, 106.991747);
                    Drawable drawablePutriPos4 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapPutriPos4 = ((BitmapDrawable) drawablePutriPos4).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(PutriPos4)
                            .title("Pos 4 Simpang Maleber (2.620 MDPL) \n Ke Pos 5 Alun-Alun Timur ±0,52km ")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapPutriPos4)));

                    // ✅ Marker pos 5 alun-alun Timur
                    LatLng PutriPos5 = new LatLng(-6.78673103, 106.992307);
                    Drawable drawablePutriPos5 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapPutriPos5 = ((BitmapDrawable) drawablePutriPos5).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(PutriPos5)
                            .title("Pos 5 Alun-Alun Timur (2.752 MDPL) \n Ke Alun-Alun Barat ±1,60km ")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapPutriPos5)));

                    // ✅ Marker pos 6 alun-alun Barat
                    LatLng PutriPos6 = new LatLng(-6.79589102, 106.98450102);
                    Drawable drawablePutriPos6 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapPutriPos6 = ((BitmapDrawable) drawablePutriPos6).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(PutriPos6)
                            .title("Alun-Alun Barat (2.738 MDPL) \n Ke Puncak Gunung Gede ±0,70km ")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapPutriPos6)));

                    // ✅ Marker Puncak Gunung Gede
                    LatLng puncakgede = new LatLng(-6.78988304, 106.98311004);
                    Drawable drawablepuncakgede = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmappuncakgede = ((BitmapDrawable) drawablepuncakgede).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(puncakgede)
                            .title("Puncak Gunung Gede (2.984 MDPL)")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmappuncakgede)));


                    // ✅ Marker Pos Simaksi Cibodas via Cibodas (Jalur 2)
                    LatLng CibodasStart = new LatLng(-6.740333, 107.00336801);
                    Drawable drawCibodasStart = ContextCompat.getDrawable(MapActivity.this, R.drawable.start_32);
                    Bitmap bitmapCibodasStart = ((BitmapDrawable) drawCibodasStart).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasStart)
                            .title("Pos Simaksi Cibodas (1.384MDPL) \n ke Tarengtong ±0,65km ")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasStart)));


                    // ✅ Marker Pos 1 Tarengtong
                    LatLng CibodasPos2 = new LatLng(-6.743741, 106.998058);
                    Drawable drawCibodasPos2 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos2 = ((BitmapDrawable) drawCibodasPos2).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos2)
                            .title("Tarengtong (1.450MDPL)\n ke Telaga biru ±0,61km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos2)));

                    // ✅ Marker Lutung 1
                    LatLng CibodasPos14 = new LatLng(-6.74603303, 106.99720102);
                    Drawable drawCibodasPos14 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos14 = ((BitmapDrawable) drawCibodasPos14).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos14)
                            .title("Lutung 1")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos14)));

                    // ✅ Marker Talaga Biru
                    LatLng CibodasPos3 = new LatLng(-6.747910150606305, 106.9942611033299);
                    Drawable drawCibodasPos3 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos3 = ((BitmapDrawable) drawCibodasPos3).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos3)
                            .title("Telaga Biru (1.525 MDPL)\n ke  OWA JAWA RWGYGONG 4 ±0,48km ")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos3)));

                    // ✅ Marker OWA JAWA RWGYGONG 4
                    LatLng CibodasPos16 = new LatLng( -6.74855003,106.98992402);
                    Drawable drawCibodasPos16 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos16 = ((BitmapDrawable) drawCibodasPos16).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos16)
                            .title("OWA JAWA RWGYGONG 4 (1.580 MDPL)\n ke Panyancangan ±0,31km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos16)));

                    // ✅ Marker Pos 3 Panyangcangan
                    LatLng CibodasPos4 = new LatLng(-6.75110299, 106.98877);
                    Drawable drawCibodasPos4 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos4 = ((BitmapDrawable) drawCibodasPos4).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos4)
                            .title("Panyangcangan (1.625 MDPL)\n ke curug cibeurem ±0,44km\n ke Rawa Denok 1 ±0,66km  ")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos4)));

                    // ✅ Marker Curug Cibeureum
                    LatLng CibodasCurug = new LatLng(-6.754160683067067, 106.98612885734151);
                    Drawable drawCibodasCurug = ContextCompat.getDrawable(MapActivity.this, R.drawable.maki_waterfall_16);
                    Bitmap bitmapCibodasCurug = ((BitmapDrawable) drawCibodasCurug).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasCurug)
                            .title("Curug Cibeureum (1.675 MDPL)")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasCurug)));

                    // ✅ Marker Shelter Rawa Denok 1
                    LatLng CibodasPos5 = new LatLng(-6.75695197, 106.98689003);
                    Drawable drawCibodasPos5 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos5 = ((BitmapDrawable) drawCibodasPos5).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos5)
                            .title("Rawa Denok 1 (1.817 MDPL)\n ke Rawa Denok 2 ±0,42km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos5)));

                    // ✅ Marker Shelter Rawa Denok 2
                    LatLng CibodasPos6 = new LatLng(-6.76037899, 106.98522697);
                    Drawable drawCibodasPos6 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos6 = ((BitmapDrawable) drawCibodasPos6).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos6)
                            .title("Rawa Denok 2 (1.895 MDPL)\n ke Batu Kukus 1 ±0,11km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos6)));

                    // ✅ Marker Shelter Batu Kukus 1
                    LatLng CibodasPos7 = new LatLng(-6.76133696, 106.98540802);
                    Drawable drawCibodasPos7 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos7 = ((BitmapDrawable) drawCibodasPos7).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos7)
                            .title("Batu Kukus 1 (1.951 MDPL)\n ke Batu Kukus 2 ±0,45km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos7)));

                    // ✅ Marker Shelter Batu Kukus 2
                    LatLng CibodasPos8 = new LatLng(-6.76430801, 106.98282598);
                    Drawable drawCibodasPos8 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos8 = ((BitmapDrawable) drawCibodasPos8).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos8)
                            .title("Batu Kukus 2 (2.046 MDPL)\n ke Batu Kukus 3 ±0,09km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos8)));

                    // ✅ Marker Shelter Batu Kukus 3
                    LatLng CibodasPos9 = new LatLng(-6.76505199, 106.98317701);
                    Drawable drawCibodasPos9 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos9 = ((BitmapDrawable) drawCibodasPos9).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos9)
                            .title("Batu Kukus 3 (2.089 MDPL)\n ke Air Panas ±0,48km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos9)));

                    // ✅ Marker Air Terjun Panas
                    LatLng CibodasPos10 = new LatLng(-6.76791298, 106.97955896);
                    Drawable drawCibodasPos10 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maki_waterfall_16);
                    Bitmap bitmapCibodasPos10 = ((BitmapDrawable) drawCibodasPos10).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos10)
                            .title("Air Panas (2169 MDPL)\n ke Kandang Batu ±0,25km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos10)));


                    // ✅ Marker Kandang Batu
                    LatLng CibodasPos12 = new LatLng(-6.770116, 106.97876997);
                    Drawable drawCibodasPos12 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos12 = ((BitmapDrawable) drawCibodasPos12).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos12)
                            .title("Kandang Batu (2.203 MDPL)\n ke Pancaweuleuh ±0,11km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos12)));

                    // ✅ Marker  Panca weuleuh
                    LatLng CibodasPos13 = new LatLng(-6.77067394453416, 106.97784835373906);
                    Drawable drawCibodasPos13 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos13 = ((BitmapDrawable) drawCibodasPos13).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos13)
                            .title("Panca weuleuh (2.200 MDPL)\n ke Kandang Badak ±0,77km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos13)));

                    // ✅ Marker Kandang Badak
                    LatLng CibodasPos11 = new LatLng(-6.77691498, 106.97477097);
                    Drawable drawCibodasPos11 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos11 = ((BitmapDrawable) drawCibodasPos11).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos11)
                            .title("Kandang Badak (2.410 MDPL)\n ke Tanjakan Rante ±0,69km\n ke Puncak Pangrango ±1,12km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos11)));


                    // ✅ Marker Tanjakan Rante
                    LatLng CibodasPos15 = new LatLng(-6.784152, 106.97534102);
                    Drawable drawCibodasPos15 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos15 = ((BitmapDrawable) drawCibodasPos15).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos15)
                            .title("Tanjakan Rante (2.658 MDPL)\n ke Puncak Geugeur ±3,41km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos15)));



                    // ✅ Marker PUNCAK GEUGER
                    LatLng CibodasPos17 = new LatLng( -6.78647596,106.97841802);
                    Drawable drawCibodasPos17 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos17 = ((BitmapDrawable) drawCibodasPos17).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos17)
                            .title("PUNCAK GEUGER (2.863 MDPL)\n ke Puncak Gede ±0,9km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos17)));

                    // ✅ Marker PUNCAK PANGRANGO
                    LatLng CibodasPos18 = new LatLng( -6.769818,106.965915);
                    Drawable drawCibodasPos18 = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapCibodasPos18 = ((BitmapDrawable) drawCibodasPos18).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(CibodasPos18)
                            .title("PUNCAK PANGRANGO (3.019 MDPL)")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapCibodasPos18)));


                    // ✅ Marker gerbang via Salabintana (Jalur 3)
                    LatLng SalbinPosSimaksi = new LatLng(-6.8483605715379, 106.96142946482583);
                    Drawable drawSalbinPosSimaksi = ContextCompat.getDrawable(MapActivity.this, R.drawable.start_32);
                    Bitmap bitmapSalbinPosSimaksi = ((BitmapDrawable) drawSalbinPosSimaksi).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(SalbinPosSimaksi)
                            .title("Pos Simaksi Via Salabintana\n ke Curug Cibeureum ±3,5km \n ke Citinggar ±0,92km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapSalbinPosSimaksi)));

                    // ✅ Marker SalbinCitinggar
                    LatLng SalbinCitinggar = new LatLng(-6.840221, 106.963753);
                    Drawable drawSalbinCitinggar = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapSalbinCitinggar = ((BitmapDrawable) drawSalbinCitinggar).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(SalbinCitinggar)
                            .title("Citinggar \n ke Simpang Gondrong ±2,46km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapSalbinCitinggar)));

                    // ✅ Marker Simpang gondrong
                    LatLng SalbinSimpanggondrong = new LatLng(-6.818352, 106.968150);
                    Drawable drawSalbinSimpanggondrong = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapSalbinSimpanggondrong = ((BitmapDrawable) drawSalbinSimpanggondrong).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(SalbinSimpanggondrong)
                            .title("Simpang Gondrong \n ke Cigeber ±0,39km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapSalbinSimpanggondrong)));

                    // ✅ Marker Cigeber
                    LatLng SalbinCigeber = new LatLng(-6.814815, 106.968479);
                    Drawable drawSalbinCigeber = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapSalbinCigeber = ((BitmapDrawable) drawSalbinCigeber).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(SalbinCigeber)
                            .title("Cigeber \n ke Cileutik ±1,33km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapSalbinCigeber)));

                    // ✅ Marker Cileutik
                    LatLng SalbinCileutik = new LatLng(-6.802001, 106.976079);
                    Drawable drawSalbinCileutik = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapSalbinCileutik = ((BitmapDrawable) drawSalbinCileutik).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(SalbinCileutik)
                            .title("Cileutik \n ke Simpang Gemuruh ±0,59km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapSalbinCileutik)));


                    // ✅ Marker Simpang gemuruh
                    LatLng SalbinSimpanggemuruh = new LatLng(-6.797217, 106.980862);
                    Drawable drawSalbinSimpanggemuruh = ContextCompat.getDrawable(MapActivity.this, R.drawable.maps_32);
                    Bitmap bitmapSalbinSimpanggemuruh = ((BitmapDrawable) drawSalbinSimpanggemuruh).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(SalbinSimpanggemuruh)
                            .title("Simpang Gemuruh \n ke Alun-alun barat ±0,63km")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapSalbinSimpanggemuruh)));

                    // ✅ Marker Curug Salabintana
                    LatLng SalbinCurug = new LatLng(-6.829858899810972, 106.97457173711564);
                    Drawable drawSalbinCurug = ContextCompat.getDrawable(MapActivity.this, R.drawable.maki_waterfall_16);
                    Bitmap bitmapSalbinCurug = ((BitmapDrawable) drawSalbinCurug).getBitmap();
                    mapboxMap.addMarker(new MarkerOptions()
                            .position(SalbinCurug)
                            .title("Curug Cibeureum ")
                            .icon(IconFactory.getInstance(MapActivity.this)
                                    .fromBitmap(bitmapSalbinCurug)));


// 🔶 Tambahkan jalur
                    // Parse GPX

                    List<LatLng> startputri = parseGeoJson("start_viaputri.geojson");
                    List<LatLng> jalurputri = parseGeoJson("viaputri.geojson");

                    List<LatLng> jalurpuncak = parseGeoJson("puncak.geojson");

                    List<LatLng> jalurstartsalbin = parseGeoJson("start_salbin.geojson");
                    List<LatLng> jalursalbin = parseGeoJson("salbin.geojson");
                    List<LatLng> curugsalbin = parseGeoJson("curug_salbin.geojson");

                    List<LatLng> jalurcibodas = parseGeoJson("cibodas.geojson");
                    List<LatLng> jalurcibodasdua = parseGeoJson("cibodasdua.geojson");
                    List<LatLng> jalurcibodastiga = parseGeoJson("cibodastiga.geojson");
                    List<LatLng> jalurcibodascurug = parseGeoJson("curug_cibodas.geojson");

                    List<LatLng> jalurpangrango = parseGeoJson("pangrango.geojson");
                    List<LatLng> puncakpangrango = parseGeoJson("puncakpangrango.geojson");


                    // Tambahkan Polyline ke Mapbox


                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(startputri)
                            .color(Color.YELLOW)
                            .width(4f)
                    );

                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(jalurputri)
                            .color(Color.YELLOW)
                            .width(4f)
                    );

                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(jalurpuncak)
                            .color(Color.YELLOW)
                            .width(4f)
                    );

                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(jalurstartsalbin)
                            .color(Color.YELLOW)
                            .width(4f)
                    );

                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(jalursalbin)
                            .color(Color.YELLOW)
                            .width(4f)
                    );

                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(curugsalbin)
                            .color(Color.YELLOW)
                            .width(4f)
                    );

                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(jalurcibodas)
                            .color(Color.YELLOW)
                            .width(4f)
                    );

                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(jalurcibodasdua)
                            .color(Color.YELLOW)
                            .width(4f)
                    );

                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(jalurcibodastiga)
                            .color(Color.YELLOW)
                            .width(4f)
                    );

                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(jalurcibodascurug)
                            .color(Color.YELLOW)
                            .width(4f)
                    );

                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(jalurpangrango)
                            .color(Color.YELLOW)
                            .width(4f)
                    );

                    mapboxMap.addPolyline(new PolylineOptions()
                            .addAll(puncakpangrango)
                            .color(Color.YELLOW)
                            .width(4f)
                    );




                    if (!prefs.getBoolean(PREF_KEY, false)) {
                        checkOfflineMap();
                    }

                    mapboxMap.getUiSettings().setCompassEnabled(true);   // aktifkan kompas
                    mapboxMap.getUiSettings().setCompassGravity(Gravity.TOP | Gravity.END); // posisi kanan atas
                    mapboxMap.getUiSettings().setCompassMargins(0, 200, 20, 0); // atur margin (kiri, atas, kanan, bawah)



                });

            }


        });

        FloatingActionButton fabGunungGede = findViewById(R.id.fabGunungGede);

        fabGunungGede.setOnClickListener(v -> {
            if (mapboxMap != null) {
                mapboxMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                        new LatLng(CENTER_LAT, CENTER_LON), 16));
            }
        });


        btnMulai.setOnClickListener(v -> {
            String tombolText = btnMulai.getText().toString();

            if (tombolText.equalsIgnoreCase("MULAI")) {
                new AlertDialog.Builder(this)
                        .setTitle("Mulai Perjalanan")
                        .setMessage("Apakah Anda yakin ingin memulai perjalanan?")
                        .setPositiveButton("Ya", (dialog, which) -> {
                            cardWaktuTempuh.setVisibility(View.VISIBLE);
                            startWaktuTempuhTimer(textWaktuAngka);
                            btnMulai.setText("SELESAI");
                        })
                        .setNegativeButton("Batal", (dialog, which) -> dialog.dismiss())
                        .show();

            } else if (tombolText.equalsIgnoreCase("SELESAI")) {
                new AlertDialog.Builder(this)
                        .setTitle("Konfirmasi Selesai")
                        .setMessage("Apakah Anda yakin sudah selesai?")
                        .setPositiveButton("Ya", (dialog, which) -> {
                            String inputEmail = sharedPreferences.getString("EMAIL", "");

                            stopWaktuTempuhTimer();
                            String jarak = textJarakAngka.getText().toString() + " Kilometer";
                            ExecutorService executor = Executors.newSingleThreadExecutor();
                            executor.execute(() -> {
                                // Simpan data sampai selesai
                                dbHelper.moveRencanaToHistory(jarak, textWaktuAngka.getText().toString(), inputEmail, routeCoordinates);

                                // Baru setelah selesai, lanjut ke activity
                                runOnUiThread(() -> {
                                    startActivity(new Intent(MapActivity.this, MainActivity.class));
                                    finishAffinity();
                                });
                            });
                        })
                        .setNegativeButton("Tidak", (dialog, which) -> dialog.dismiss())
                        .show();
            }
        });
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableLocationComponent();
                checkJarak();
            } else {
                Toast.makeText(this, "Permission lokasi ditolak", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private List<LatLng> parseGeoJson(String filename) {
        List<LatLng> points = new ArrayList<>();
        try {
            // Baca file dari assets
            InputStream is = getAssets().open(filename);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, StandardCharsets.UTF_8);

            // Parse JSON
            JSONObject geoJson = new JSONObject(json);

            JSONArray features = geoJson.getJSONArray("features");

            for (int i = 0; i < features.length(); i++) {
                JSONObject feature = features.getJSONObject(i);
                JSONObject geometry = feature.getJSONObject("geometry");
                String type = geometry.getString("type");

                if (type.equals("LineString")) {
                    JSONArray coords = geometry.getJSONArray("coordinates");
                    for (int j = 0; j < coords.length(); j++) {
                        JSONArray coord = coords.getJSONArray(j);
                        double lon = coord.getDouble(0);
                        double lat = coord.getDouble(1);
                        points.add(new LatLng(lat, lon));
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return points;
    }



    // Activity cuma menjalankan Service
    private void startLocationTrackingService() {
        Intent serviceIntent = new Intent(this, LocationTrackingService.class);
        ContextCompat.startForegroundService(this, serviceIntent);
    }

    private void updateRouteLine() {
        if (routeSource != null && routeCoordinates.size() > 1) {
            LineString lineString = LineString.fromLngLats(routeCoordinates);
            routeSource.setGeoJson(Feature.fromGeometry(lineString));
        }
    }


    private void checkJarak() {
        if (mapboxMap == null) {
            Toast.makeText(this, "Map belum siap", Toast.LENGTH_SHORT).show();
            return;
        }

        // Cek permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1001);
            return;
        }

        // Ambil LocationEngine
        LocationEngine locationEngine = LocationEngineProvider.getBestLocationEngine(this);

        locationEngine.getLastLocation(new LocationEngineCallback<LocationEngineResult>() {
            @Override
            public void onSuccess(LocationEngineResult result) {
                Location userLocation = result.getLastLocation();
                if (userLocation != null) {
                    // Gerakkan kamera ke lokasi user
                    mapboxMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(userLocation.getLatitude(), userLocation.getLongitude()), 16));

                    // Lokasi Gunung Gede
                    Location gunungGede = new Location("");
                    gunungGede.setLatitude(-6.78988304);
                    gunungGede.setLongitude(106.98311004);

                    float distanceInKm = userLocation.distanceTo(gunungGede) / 1000f;

                    TextView textJarakAngka = findViewById(R.id.textJarakAngka);
                    CardView cardJarak = findViewById(R.id.cardJarak);
                    cardJarak.setVisibility(View.VISIBLE);
                    textJarakAngka.setText(String.format("%.2f km", distanceInKm));
                } else {
                    Toast.makeText(MapActivity.this, "Lokasi tidak tersedia", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Exception exception) {
                Toast.makeText(MapActivity.this, "Gagal mendapatkan lokasi: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void stopWaktuTempuhTimer() {
        if (runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }

    private void checkOfflineMap() {
        offlineManager.listOfflineRegions(new OfflineManager.ListOfflineRegionsCallback() {
            @Override
            public void onList(OfflineRegion[] offlineRegions) {
                boolean found = false;
                for (OfflineRegion region : offlineRegions) {
                    String name = getRegionName(region);
                    if (REGION_NAME.equals(name)) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    showDownloadDialog();
                } else {
                    prefs.edit().putBoolean(PREF_KEY, true).apply();
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(MapActivity.this, "Gagal cek offline: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getRegionName(OfflineRegion region) {
        try {
            byte[] metadata = region.getMetadata();
            JSONObject json = new JSONObject(new String(metadata));
            return json.getString("region_name");
        } catch (Exception e) {
            return null;
        }
    }

    private void showDownloadDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Peta Belum Diunduh");
        builder.setMessage("Kamu belum unduh peta untuk area sekitar Gunung Gede.");

        View view = getLayoutInflater().inflate(R.layout.dialog_progress, null);
        progressBar = view.findViewById(R.id.progressBar);
        textProgress = view.findViewById(R.id.textProgress);
        builder.setView(view);

        builder.setPositiveButton("Unduh", null);
        builder.setNegativeButton("Batalkan", (dialog, which) -> {
            prefs.edit().putBoolean(PREF_KEY, false).apply();
            dialog.dismiss();
        });

        downloadDialog = builder.create();
        downloadDialog.setOnShowListener(dialog -> {
            Button downloadBtn = downloadDialog.getButton(AlertDialog.BUTTON_POSITIVE);
            downloadBtn.setOnClickListener(v -> startOfflineDownload());
        });

        downloadDialog.show();
    }


    private void startOfflineDownload() {
        double radiusDeg = DISTANCE_KM / 111.32;

        LatLngBounds bounds = new LatLngBounds.Builder()
                .include(new LatLng(CENTER_LAT - radiusDeg, CENTER_LON - radiusDeg))
                .include(new LatLng(CENTER_LAT + radiusDeg, CENTER_LON + radiusDeg))
                .build();

        OfflineTilePyramidRegionDefinition definition =
                new OfflineTilePyramidRegionDefinition(
                        Style.MAPBOX_STREETS,
                        bounds,
                        10,
                        14,
                        getResources().getDisplayMetrics().density
                );

        JSONObject metadata = new JSONObject();
        try {
            metadata.put("region_name", REGION_NAME);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        byte[] metadataBytes = metadata.toString().getBytes();

        offlineManager.createOfflineRegion(
                definition,
                metadataBytes,
                new OfflineManager.CreateOfflineRegionCallback() {
                    @Override
                    public void onCreate(OfflineRegion offlineRegion) {
                        offlineRegion.setDownloadState(OfflineRegion.STATE_ACTIVE);
                        offlineRegion.setObserver(new OfflineRegion.OfflineRegionObserver() {
                            @Override
                            public void onStatusChanged(OfflineRegionStatus status) {
                                long percentage = status.getRequiredResourceCount() >= 0
                                        ? (100 * status.getCompletedResourceCount() / status.getRequiredResourceCount())
                                        : 0;

                                runOnUiThread(() -> {
                                    progressBar.setProgress((int) percentage);
                                    textProgress.setText("Mengunduh... " + percentage + "%");
                                });

                                if (status.isComplete()) {
                                    runOnUiThread(() -> {
                                        Toast.makeText(MapActivity.this, "Peta berhasil diunduh!", Toast.LENGTH_SHORT).show();
                                        prefs.edit().putBoolean(PREF_KEY, true).apply();
                                        downloadDialog.dismiss();
                                    });
                                }
                            }

                            @Override
                            public void onError(OfflineRegionError error) {
                                runOnUiThread(() -> Toast.makeText(MapActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show());
                            }

                            @Override
                            public void mapboxTileCountLimitExceeded(long limit) {
                                runOnUiThread(() -> Toast.makeText(MapActivity.this, "Limit tile terlampaui: " + limit, Toast.LENGTH_SHORT).show());
                            }
                        });
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(MapActivity.this, "Gagal buat region offline: " + error, Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    private void enableLocationComponent() {
        LocationComponent locationComponent = mapboxMap.getLocationComponent();
        locationComponent.activateLocationComponent(
                LocationComponentActivationOptions.builder(this, Objects.requireNonNull(mapboxMap.getStyle())).build()
        );

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        locationComponent.setLocationComponentEnabled(true);
        locationComponent.setCameraMode(CameraMode.TRACKING);
        locationComponent.setRenderMode(RenderMode.COMPASS);
    }

    private void startWaktuTempuhTimer(TextView textView) {
        waktuMulai = System.currentTimeMillis();

        runnable = new Runnable() {
            @Override
            public void run() {
                long waktuSekarang = System.currentTimeMillis();
                long durasiMillis = waktuSekarang - waktuMulai;
                int durasiMenit = (int) (durasiMillis / 1000 / 60);
                int jam = durasiMenit / 60;
                int menit = durasiMenit % 60;

                String waktuText;
                if (jam > 0) {
                    waktuText = jam + " jam " + menit + " menit";
                } else {
                    waktuText = menit + " menit";
                }

                textView.setText(waktuText);

                // Update setiap 1 menit
                handler.postDelayed(this, 60_000);
            }
        };

        // Jalankan pertama kali langsung
        handler.post(runnable);
    }


    @Override public void onStart() {
        super.onStart();
        mapView.onStart();
        LocalBroadcastManager.getInstance(this)
                .registerReceiver(locationReceiver, new IntentFilter("LOCATION_UPDATE"));
    }
    @Override public void onResume() { super.onResume(); mapView.onResume(); }
    @Override public void onPause() { super.onPause(); mapView.onPause(); }
    @Override public void onStop() {
        super.onStop();
        mapView.onStop();
        LocalBroadcastManager.getInstance(this)
                .unregisterReceiver(locationReceiver);
    }
    @Override public void onLowMemory() { super.onLowMemory(); mapView.onLowMemory(); }
    @Override protected void onDestroy() { super.onDestroy(); mapView.onDestroy(); }
}
