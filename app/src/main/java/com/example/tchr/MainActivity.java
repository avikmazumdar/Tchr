package com.example.tchr;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnQR = findViewById(R.id.btnQR);
        Button btnManage = findViewById(R.id.btnManage);
        Button btnAnalytics = findViewById(R.id.btnAnalytics); // ✅ new button

        btnQR.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, TeacherActivity.class));
        });

        btnManage.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, StudentManagementActivity.class));
        });

        btnAnalytics.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AnalyticsActivity.class)); // ✅ opens analytics
        });
    }
}
