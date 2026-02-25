package com.office.ems.model;

public class EmployeeRecord {
    private Integer id;
    private String empId;
    private String name;
    private String role;
    private String dateOfBirth;
    private double salary;
    private String address;
    private String projectHandled;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getEmpId() { return empId; }
    public void setEmpId(String empId) { this.empId = empId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getProjectHandled() { return projectHandled; }
    public void setProjectHandled(String projectHandled) { this.projectHandled = projectHandled; }
}
