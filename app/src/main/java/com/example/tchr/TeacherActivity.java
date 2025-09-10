package com.example.tchr;

import android.Manifest;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.SettingsClient;
import com.google.android.gms.tasks.Task;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.util.Random;

public class TeacherActivity extends AppCompatActivity {

    private TextView txtClass, txtTimer, txtAttendance;
    private ImageView imgQR;

    private String classId = "CSE101";
    private CountDownTimer qrTimer;
    private AttendanceDatabase db;

    // ✅ GPS
    private FusedLocationProviderClient fusedLocationClient;
    private double teacherLat = 0.0, teacherLon = 0.0;

    private static final int LOCATION_PERMISSION_REQUEST = 1;
    private static final int GPS_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher);

        txtClass = findViewById(R.id.txtClass);
        txtTimer = findViewById(R.id.txtTimer);
        txtAttendance = findViewById(R.id.txtAttendance);
        imgQR = findViewById(R.id.imgQR);
        Button btnSetLocation = findViewById(R.id.btnSetLocation);

        db = new AttendanceDatabase(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        txtClass.setText("Class: " + classId);

        // Restore saved class location if available
        teacherLat = db.getClassLat();
        teacherLon = db.getClassLon();

        btnSetLocation.setOnClickListener(v -> ensureLocationReady(this::fetchAndSaveCurrentLocation));

        updateAttendanceCount();
        startQRGenerator();
    }

    /* ---------------- GPS Permissions + Settings ---------------- */
    private void ensureLocationReady(Runnable onReady) {
        // 1. Check Permission
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST
            );
            return;
        }

        // 2. Check GPS Settings
        LocationRequest locationRequest = new LocationRequest.Builder(
                com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY, 1000
        ).build();

        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest);

        SettingsClient client = LocationServices.getSettingsClient(this);
        Task<LocationSettingsResponse> task = client.checkLocationSettings(builder.build());

        task.addOnSuccessListener(locationSettingsResponse -> onReady.run());

        task.addOnFailureListener(e -> {
            if (e instanceof ResolvableApiException) {
                try {
                    ((ResolvableApiException) e).startResolutionForResult(this, GPS_REQUEST_CODE);
                } catch (IntentSender.SendIntentException ex) {
                    ex.printStackTrace();
                }
            } else {
                Toast.makeText(this, "GPS is not available!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /* ---------------- Fetch Location ---------------- */
    private void fetchAndSaveCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Location permission not granted!", Toast.LENGTH_SHORT).show();
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                saveClassLocation(location);
            } else {
                fusedLocationClient.getCurrentLocation(
                        com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY,
                        null
                ).addOnSuccessListener(newLocation -> {
                    if (newLocation != null) {
                        saveClassLocation(newLocation);
                    } else {
                        Toast.makeText(this, "Unable to fetch location!", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void saveClassLocation(Location location) {
        teacherLat = location.getLatitude();
        teacherLon = location.getLongitude();

        db.setClassLocation(teacherLat, teacherLon);

        Toast.makeText(this,
                "Class location set: " + teacherLat + ", " + teacherLon,
                Toast.LENGTH_SHORT).show();
    }

    /* ---------------- QR Generator ---------------- */
    private void startQRGenerator() {
        qrTimer = new CountDownTimer(10000, 1000) { // ⏱ 10 sec
            public void onTick(long millisUntilFinished) {
                txtTimer.setText("Refreshing in " + (millisUntilFinished / 1000) + "s");
            }

            public void onFinish() {
                generateNewQR();
                start();
            }
        };
        qrTimer.start();
        generateNewQR();
    }

    private void generateNewQR() {
        if (teacherLat == 0.0 && teacherLon == 0.0) {
            Toast.makeText(this, "⚠ Please set classroom location first!", Toast.LENGTH_SHORT).show();
            return;
        }

        long currentTime = System.currentTimeMillis();
        long expiryTime = currentTime + (10 * 1000);

        String randomToken = String.valueOf(new Random().nextInt(99999));

        String qrContent = classId + "|" + expiryTime + "|" + randomToken + "|" + teacherLat + "|" + teacherLon;

        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            BitMatrix bitMatrix = new com.google.zxing.qrcode.QRCodeWriter()
                    .encode(qrContent, BarcodeFormat.QR_CODE, 500, 500);

            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);
            imgQR.setImageBitmap(bitmap);

        } catch (WriterException e) {
            Toast.makeText(this, "Error generating QR", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    /* ---------------- Attendance ---------------- */
    private void updateAttendanceCount() {
        int total = db.getStudents().size();
        int present = db.getPresent().size();
        txtAttendance.setText("Present: " + present + "/" + total);
    }

    /* ---------------- Permission & GPS Dialog ---------------- */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                fetchAndSaveCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GPS_REQUEST_CODE) {
            fetchAndSaveCurrentLocation();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (qrTimer != null) qrTimer.cancel();
    }
}
