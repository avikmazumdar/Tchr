package com.example.tchr;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDatabase {
    private static final String PREFS_NAME = "attendance_prefs";
    private static final String KEY_STUDENTS = "students";
    private static final String KEY_PRESENT = "present";

    private SharedPreferences prefs;
    private Gson gson;

    public AttendanceDatabase(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    /* ---------------- Students ---------------- */
    public void addStudent(Student student) {
        List<String> students = getStudentsRaw();
        if (!students.contains(student.toString())) {
            students.add(student.toString());
            sortByRoll(students);   // ✅ sort immediately
            saveList(KEY_STUDENTS, students);
        }
    }

    public void deleteStudent(Student student) {
        List<String> students = getStudentsRaw();
        students.remove(student.toString());
        sortByRoll(students);       // ✅ keep sorted after deletion too
        saveList(KEY_STUDENTS, students);
    }

    public List<Student> getStudents() {
        List<String> raw = getStudentsRaw();
        sortByRoll(raw);  // ✅ ensure order every time
        List<Student> list = new ArrayList<>();
        for (String s : raw) list.add(Student.fromString(s));
        return list;
    }

    private List<String> getStudentsRaw() {
        String json = prefs.getString(KEY_STUDENTS, "[]");
        Type type = new TypeToken<List<String>>() {}.getType();
        List<String> data = gson.fromJson(json, type);
        if (data == null) data = new ArrayList<>();
        sortByRoll(data);  // ✅ enforce sorting at the source
        return data;
    }

    /* ---------------- Attendance ---------------- */
    public void markPresent(Student student) {
        List<String> present = getPresentRaw();
        if (!present.contains(student.toString())) {
            present.add(student.toString());
            saveList(KEY_PRESENT, present);
        }
    }

    public List<Student> getPresent() {
        List<String> raw = getPresentRaw();
        List<Student> list = new ArrayList<>();
        for (String s : raw) list.add(Student.fromString(s));
        return list;
    }

    public void resetAttendance() {
        saveList(KEY_PRESENT, new ArrayList<>());
    }

    private List<String> getPresentRaw() {
        String json = prefs.getString(KEY_PRESENT, "[]");
        Type type = new TypeToken<List<String>>() {}.getType();
        List<String> data = gson.fromJson(json, type);
        return (data != null) ? data : new ArrayList<>();
    }

    /* ---------------- Save Helper ---------------- */
    private void saveList(String key, List<String> list) {
        sortByRoll(list);  // ✅ always store sorted
        prefs.edit().putString(key, gson.toJson(list)).apply();
    }

    /* ---------------- Strict Numeric Sort ---------------- */
    private void sortByRoll(List<String> students) {
        students.sort((s1, s2) -> {
            int r1 = safeParseRoll(s1);
            int r2 = safeParseRoll(s2);
            return Integer.compare(r1, r2);  // ✅ ensures 1 < 3 < 11 < 121
        });
    }

    private int safeParseRoll(String studentStr) {
        try {
            String[] parts = studentStr.split("\\|");
            if (parts.length > 0) {
                return Integer.parseInt(parts[0].trim());
            }
        } catch (Exception ignored) {}
        return Integer.MAX_VALUE; // invalid roll -> push to end
    }
}
