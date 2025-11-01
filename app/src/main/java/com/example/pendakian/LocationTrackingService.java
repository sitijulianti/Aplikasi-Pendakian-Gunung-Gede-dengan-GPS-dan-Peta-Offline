package com.example.pendakian;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.mapbox.android.core.location.LocationEngine;
import com.mapbox.android.core.location.LocationEngineCallback;
import com.mapbox.android.core.location.LocationEngineProvider;
import com.mapbox.android.core.location.LocationEngineRequest;
import com.mapbox.android.core.location.LocationEngineResult;
import com.mapbox.geojson.Point;

public class LocationTrackingService extends Service {

    private LocationEngine locationEngine;
    private final LocationEngineCallback<LocationEngineResult> locationCallback = new LocationEngineCallback<LocationEngineResult>() {
        @Override
        public void onSuccess(LocationEngineResult result) {
            Location location = result.getLastLocation();
            if (location != null) {
                Point currentPoint = Point.fromLngLat(location.getLongitude(), location.getLatitude());
                // Kirim lokasi ke Activity secara realtime
                Intent intent = new Intent("LOCATION_UPDATE");
                intent.putExtra("lat", location.getLatitude());
                intent.putExtra("lng", location.getLongitude());
                LocalBroadcastManager.getInstance(LocationTrackingService.this).sendBroadcast(intent);
            }
        }

        @Override
        public void onFailure(@NonNull Exception exception) {
            Log.d("LocationError", exception.getMessage());
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        startForeground(1, createNotification());
        startLocationTracking();
    }

    private void startLocationTracking() {
        LocationEngineRequest request = new LocationEngineRequest.Builder(1000)
                .setPriority(LocationEngineRequest.PRIORITY_HIGH_ACCURACY)
                .setMaxWaitTime(5000).build();

        locationEngine = LocationEngineProvider.getBestLocationEngine(this);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        locationEngine.requestLocationUpdates(request, locationCallback, getMainLooper());
    }

    private Notification createNotification() {
        String channelId = "tracking_channel";
        NotificationChannel channel = new NotificationChannel(channelId, "Location Tracking", NotificationManager.IMPORTANCE_LOW);
        getSystemService(NotificationManager.class).createNotificationChannel(channel);

        return new NotificationCompat.Builder(this, channelId)
                .setContentTitle("Tracking lokasi")
                .setContentText("Aplikasi sedang melacak jalur Anda...")
                .setSmallIcon(R.drawable.ic_baseline_location_on_24)
                .build();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
