package com.example.tchr;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class StudentAdapter extends BaseAdapter {
    private final Context context;
    private final List<Student> students;
    private final AttendanceDatabase db;

    public StudentAdapter(Context context, List<Student> students, AttendanceDatabase db) {
        this.context = context;
        this.students = students;
        this.db = db;
    }

    @Override
    public int getCount() {
        return students.size();
    }

    @Override
    public Object getItem(int position) {
        return students.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        }

        TextView txtRoll = convertView.findViewById(R.id.txtRoll);
        TextView txtName = convertView.findViewById(R.id.txtName);
        ImageView btnDelete = convertView.findViewById(R.id.btnDelete);

        Student student = students.get(position);
        txtRoll.setText(student.getRoll());
        txtName.setText(student.getName());

        btnDelete.setOnClickListener(v -> {
            db.deleteStudent(student);
            students.remove(position);
            notifyDataSetChanged();
        });

        return convertView;
    }
}
