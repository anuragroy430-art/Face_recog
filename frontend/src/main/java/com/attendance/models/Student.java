package com.attendance.models;

public class Student {
    private int id;
    private String name;
    private String roll_no;
    private String class_name;

    public Student(String name, String roll_no, String class_name) {
        this.name = name;
        this.roll_no = roll_no;
        this.class_name = class_name;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRollNo() { return roll_no; }
    public void setRollNo(String roll_no) { this.roll_no = roll_no; }
    public String getClassName() { return class_name; }
    public void setClassName(String class_name) { this.class_name = class_name; }
}
