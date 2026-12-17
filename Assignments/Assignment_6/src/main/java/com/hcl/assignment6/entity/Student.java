package com.hcl.assignment6.entity;

public class Student {
    private Long id;
    private String name;
    private String email;
    private String department;
    private int marks;

    public Student(Long id, String name, String email, String department, int marks) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.marks = marks;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public int getMarks() { return marks; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setDepartment(String department) { this.department = department; }
    public void setMarks(int marks) { this.marks = marks; }
}
