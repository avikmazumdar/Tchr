package com.example.tchr;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AnalyticsActivity extends AppCompatActivity {

    private AttendanceDatabase db;
    private TextView txtPresent, txtAbsent;
    private ListView listPresent, listAbsent;
    private PieChart pieChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        db = new AttendanceDatabase(this);

        pieChart = findViewById(R.id.pieChart);
        txtPresent = findViewById(R.id.txtPresent);
        txtAbsent = findViewById(R.id.txtAbsent);
        listPresent = findViewById(R.id.listPresent);
        listAbsent = findViewById(R.id.listAbsent);

        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // refresh every time you return
    }

    private void loadData() {
        List<Student> allStudents = db.getStudents();
        List<Student> presentStudents = db.getPresent();
        List<Student> absentStudents = allStudents.stream()
                .filter(s -> !presentStudents.contains(s))
                .collect(Collectors.toList());

        // ✅ Update counts
        txtPresent.setText("Present (" + presentStudents.size() + ")");
        txtAbsent.setText("Absent (" + absentStudents.size() + ")");

        // ✅ Update lists
        listPresent.setAdapter(new StudentAdapter(this, presentStudents, db));
        listAbsent.setAdapter(new StudentAdapter(this, absentStudents, db));

        // ✅ Update PieChart dynamically
        ArrayList<PieEntry> entries = new ArrayList<>();
        if (presentStudents.size() > 0) {
            entries.add(new PieEntry(presentStudents.size(), "Present"));
        }
        if (absentStudents.size() > 0) {
            entries.add(new PieEntry(absentStudents.size(), "Absent"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Attendance");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(14f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.setCenterText("Attendance");
        pieChart.setCenterTextSize(16f);
        pieChart.animateY(1000);
        pieChart.invalidate(); // 🔄 force refresh
    }
}
