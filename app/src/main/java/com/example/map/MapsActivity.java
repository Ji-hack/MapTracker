package com.example.map;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_CODE = 101;
    private static final float SPEED_THRESHOLD_MS = 10f;
    private static final float ZOOM_CLOSE = 17f;
    private static final float ZOOM_FAR = 13f;
    private static final double ACCURACY_RADIUS_METERS = 100;

    private GoogleMap googleMap;
    private Marker userMarker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);
        initMap();
    }

    private void initMap() {
        SupportMapFragment fragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (fragment != null) {
            fragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        configureMapSettings();
        setupLocationTracking();
        setupMapControls();
    }

    private void configureMapSettings() {
        googleMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setCompassEnabled(true);
    }

    private void setupLocationTracking() {
        boolean hasPermission = ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;

        if (hasPermission) {
            startLocationUpdates();
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
        }
    }

    private void startLocationUpdates() {
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        lm.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER,
                1000, 0,
                locationListener
        );
    }

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(Location location) {
            handleLocationUpdate(location);
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {}

        @Override
        public void onProviderEnabled(String provider) {}

        @Override
        public void onProviderDisabled(String provider) {
            showGpsDisabledDialog();
        }
    };

    private void handleLocationUpdate(Location location) {
        double lat = location.getLatitude();
        double lng = location.getLongitude();
        LatLng coords = new LatLng(lat, lng);

        String speedText = location.hasSpeed()
                ? String.format("%.1f km/h", location.getSpeed() * 3.6f)
                : "Speed unavailable";

        Toast.makeText(getApplicationContext(),
                "Lat: " + lat + "  Lng: " + lng + "  — " + speedText,
                Toast.LENGTH_SHORT).show();

        updateUserMarker(coords, lat, lng);
        drawAccuracyCircle(coords);

        float zoomLevel = (location.hasSpeed() && location.getSpeed() > SPEED_THRESHOLD_MS)
                ? ZOOM_FAR : ZOOM_CLOSE;
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(coords, zoomLevel));
    }

    private void updateUserMarker(LatLng coords, double lat, double lng) {
        String snippet = "Lat: " + lat + "  Lng: " + lng;
        if (userMarker == null) {
            userMarker = googleMap.addMarker(new MarkerOptions()
                    .position(coords)
                    .title("My Location")
                    .snippet(snippet)
                    .icon(BitmapDescriptorFactory.defaultMarker(
                            BitmapDescriptorFactory.HUE_AZURE)));
        } else {
            userMarker.setPosition(coords);
            userMarker.setSnippet(snippet);
        }
    }

    private void drawAccuracyCircle(LatLng center) {
        googleMap.addCircle(new CircleOptions()
                .center(center)
                .radius(ACCURACY_RADIUS_METERS)
                .strokeColor(Color.CYAN)
                .fillColor(0x2200BFFF)
                .strokeWidth(2.5f));
    }

    private void setupMapControls() {
        Button btnCenter = findViewById(R.id.btnRecentrer);
        btnCenter.setOnClickListener(v -> {
            if (userMarker != null) {
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                        userMarker.getPosition(), ZOOM_CLOSE));
            } else {
                Toast.makeText(this, "Location not yet available", Toast.LENGTH_SHORT).show();
            }
        });

        Button btnSatellite = findViewById(R.id.btnSatellite);
        btnSatellite.setOnClickListener(v ->
                googleMap.setMapType(GoogleMap.MAP_TYPE_HYBRID));

        Button btnNormal = findViewById(R.id.btnNormal);
        btnNormal.setOnClickListener(v ->
                googleMap.setMapType(GoogleMap.MAP_TYPE_NORMAL));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show();
                startLocationUpdates();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void showGpsDisabledDialog() {
        new AlertDialog.Builder(this)
                .setMessage("GPS is disabled. Would you like to enable it?")
                .setCancelable(false)
                .setPositiveButton("Yes", (dialog, id) ->
                        startActivity(new Intent(
                                android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                .setNegativeButton("No", (dialog, id) -> dialog.cancel())
                .create()
                .show();
    }
}
