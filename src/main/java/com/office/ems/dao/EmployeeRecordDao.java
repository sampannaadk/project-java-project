package com.office.ems.dao;

import com.office.ems.model.EmployeeRecord;
import com.office.ems.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmployeeRecordDao {

    public EmployeeRecord upsert(EmployeeRecord r) throws SQLException {
        String sql = """
                INSERT INTO employee_records(emp_id, name, role_name, dob, salary, address, project_handled, updated_at)
                VALUES(?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                ON CONFLICT(emp_id) DO UPDATE SET
                name=excluded.name,
                role_name=excluded.role_name,
                dob=excluded.dob,
                salary=excluded.salary,
                address=excluded.address,
                project_handled=excluded.project_handled,
                updated_at=CURRENT_TIMESTAMP
                """;
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, r.getEmpId());
            statement.setString(2, r.getName());
            statement.setString(3, r.getRole());
            statement.setString(4, r.getDateOfBirth());
            statement.setDouble(5, r.getSalary());
            statement.setString(6, r.getAddress());
            statement.setString(7, r.getProjectHandled());
            statement.executeUpdate();
        }
        return getOneByEmpId(r.getEmpId());
    }

    public EmployeeRecord getOneByEmpId(String empId) throws SQLException {
        String sql = "SELECT id, emp_id, name, role_name, dob, salary, address, project_handled FROM employee_records WHERE emp_id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, empId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<EmployeeRecord> getByName(String name) throws SQLException {
        String sql = "SELECT id, emp_id, name, role_name, dob, salary, address, project_handled FROM employee_records WHERE name LIKE ? ORDER BY id DESC";
        List<EmployeeRecord> records = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + name + "%");
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) records.add(map(rs));
            }
        }
        return records;
    }

    public List<EmployeeRecord> getAll() throws SQLException {
        String sql = "SELECT id, emp_id, name, role_name, dob, salary, address, project_handled FROM employee_records ORDER BY id DESC";
        List<EmployeeRecord> records = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) records.add(map(rs));
        }
        return records;
    }

    private EmployeeRecord map(ResultSet rs) throws SQLException {
        EmployeeRecord r = new EmployeeRecord();
        r.setId(rs.getInt("id"));
        r.setEmpId(rs.getString("emp_id"));
        r.setName(rs.getString("name"));
        r.setRole(rs.getString("role_name"));
        r.setDateOfBirth(rs.getString("dob"));
        r.setSalary(rs.getDouble("salary"));
        r.setAddress(rs.getString("address"));
        r.setProjectHandled(rs.getString("project_handled"));
        return r;
    }
}
