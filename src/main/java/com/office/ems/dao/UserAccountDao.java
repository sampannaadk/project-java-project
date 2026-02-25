package com.office.ems.dao;

import com.office.ems.model.UserAccount;
import com.office.ems.util.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserAccountDao {

    public UserAccount create(UserAccount user) throws SQLException {
        String sql = "INSERT INTO user_accounts(full_name, email, password_hash, dob, emp_id, address, role, role_name) VALUES(?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPassword());
            statement.setString(4, user.getDateOfBirth());
            statement.setString(5, user.getEmpId());
            statement.setString(6, user.getAddress());
            statement.setString(7, user.getRole());
            statement.setString(8, user.getRole());
            statement.executeUpdate();

            try (ResultSet rs = statement.getGeneratedKeys()) {
                if (rs.next()) user.setId(rs.getInt(1));
            }
            return user;
        }
    }

    public UserAccount findByEmpIdOrName(String identifier) throws SQLException {
        String sql = "SELECT id, full_name, email, password_hash, dob, emp_id, address, role_name FROM user_accounts WHERE emp_id = ? OR full_name = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, identifier);
            statement.setString(2, identifier);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    UserAccount u = new UserAccount();
                    u.setId(rs.getInt("id"));
                    u.setFullName(rs.getString("full_name"));
                    u.setEmail(rs.getString("email"));
                    u.setPassword(rs.getString("password_hash"));
                    u.setDateOfBirth(rs.getString("dob"));
                    u.setEmpId(rs.getString("emp_id"));
                    u.setAddress(rs.getString("address"));
                    u.setRole(rs.getString("role_name"));
                    return u;
                }
            }
        }
        return null;
    }

    public UserAccount findByEmail(String email) throws SQLException {
        String sql = "SELECT id FROM user_accounts WHERE email = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    UserAccount u = new UserAccount();
                    u.setId(rs.getInt("id"));
                    return u;
                }
            }
        }
        return null;
    }

    public UserAccount findByEmpId(String empId) throws SQLException {
        String sql = "SELECT id FROM user_accounts WHERE emp_id = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, empId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    UserAccount u = new UserAccount();
                    u.setId(rs.getInt("id"));
                    return u;
                }
            }
        }
        return null;
    }

    public void logSignin(String empId, String fullName) throws SQLException {
        String sql = "INSERT INTO signin_logs(emp_id, full_name) VALUES(?, ?)";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, empId);
            statement.setString(2, fullName);
            statement.executeUpdate();
        }
    }
}
