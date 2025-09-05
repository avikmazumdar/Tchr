package com.example.tchr;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class StudentManagementActivity extends AppCompatActivity {

    private AttendanceDatabase db;
    private StudentAdapter adapter;
    private ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_management);

        db = new AttendanceDatabase(this);

        EditText etRoll = findViewById(R.id.etRoll);
        EditText etName = findViewById(R.id.etName);
        Button btnAdd = findViewById(R.id.btnAdd);
        listView = findViewById(R.id.listStudents);

        loadStudents(); // ✅ initial load

        // Add student
        btnAdd.setOnClickListener(v -> {
            String roll = etRoll.getText().toString().trim();
            String name = etName.getText().toString().trim();

            if (roll.isEmpty() || name.isEmpty()) {
                Toast.makeText(this, "Please enter roll and name", Toast.LENGTH_SHORT).show();
                return;
            }

            Student student = new Student(roll, name);
            db.addStudent(student);
            etRoll.setText("");
            etName.setText("");

            loadStudents(); // ✅ auto-refresh after adding
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents(); // ✅ always refresh when coming back to this page
    }

    private void loadStudents() {
        List<Student> students = db.getStudents();
        adapter = new StudentAdapter(this, students, db);
        listView.setAdapter(adapter);
    }
}
