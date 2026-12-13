package com.codegnan.app.cpms.model;

import java.util.Set;

public class Student {
    private int studentId;
    private String name;
    private String department;
    private int[] marks;
    private Set<String> skills;
    private double average;

    public Student(String name, String department, int[] marks, Set<String> skills) {
        this.name = name;
        this.department = department;
        this.marks = marks;
        this.skills = skills;
    }

    public Student(int studentId, String name, String department, double average) {
        this.studentId = studentId;
        this.name = name;
        this.department = department;
        this.average = average;
    }

    public int getStudentId() { return studentId; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public int[] getMarks() { return marks; }
    public Set<String> getSkills() { return skills; }
    public double getAverage() { return average; }
}