package com.attendance.models;

public class AttendanceRecord {
    private String name;
    private String roll_no;
    private String date;
    private String time;
    private String status;

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRollNo() { return roll_no; }
    public void setRollNo(String roll_no) { this.roll_no = roll_no; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
