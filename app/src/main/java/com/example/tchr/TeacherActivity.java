package com.example.tchr;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.util.Random;

public class TeacherActivity extends AppCompatActivity {

    private TextView txtClass, txtTimer, txtAttendance;
    private ImageView imgQR;

    private String classId = "CSE101"; // Example class ID
    private CountDownTimer qrTimer;
    private AttendanceDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher);

        txtClass = findViewById(R.id.txtClass);
        txtTimer = findViewById(R.id.txtTimer);
        txtAttendance = findViewById(R.id.txtAttendance);
        imgQR = findViewById(R.id.imgQR);

        db = new AttendanceDatabase(this);

        txtClass.setText("Class: " + classId);

        updateAttendanceCount();
        startQRGenerator();
    }

    private void startQRGenerator() {
        qrTimer = new CountDownTimer(60000, 1000) { // 1 minute
            public void onTick(long millisUntilFinished) {
                txtTimer.setText("Refreshing in " + (millisUntilFinished / 1000) + "s");
            }

            public void onFinish() {
                generateNewQR();
                start(); // restart countdown for continuous refresh
            }
        };
        qrTimer.start();
        generateNewQR();
    }

    private void generateNewQR() {
        long currentTime = System.currentTimeMillis();
        long expiryTime = currentTime + (60 * 1000); // valid 1 min

        String randomToken = String.valueOf(new Random().nextInt(99999));
        String qrContent = classId + "|" + expiryTime + "|" + randomToken;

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

    private void updateAttendanceCount() {
        int total = db.getStudents().size();
        int present = db.getPresent().size();
        txtAttendance.setText("Present: " + present + "/" + total);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (qrTimer != null) qrTimer.cancel();
    }
}
