package com.example.tchr;

public class Student {
    private String roll;
    private String name;

    public Student(String roll, String name) {
        this.roll = roll;
        this.name = name;
    }

    public String getRoll() {
        return roll;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return roll + "|" + name; // used for saving
    }

    public static Student fromString(String s) {
        String[] parts = s.split("\\|");
        return new Student(parts[0], parts.length > 1 ? parts[1] : "");
    }
}
