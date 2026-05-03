package com.electricitybill.dao;

import com.electricitybill.model.Consumer;
import com.electricitybill.util.DBConnection;

import java.sql.*;

/**
 * Data Access Object for Consumer
 * Handles all DB operations: login, register, fetch
 */
public class ConsumerDAO {

    /**
     * Authenticate consumer by email + password
     */
    public Consumer login(String email, String password) {
        String sql = "SELECT * FROM consumers WHERE email = ? AND password = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Consumer c = new Consumer();
                c.setConsumerId(rs.getInt("consumer_id"));
                c.setName(rs.getString("name"));
                c.setEmail(rs.getString("email"));
                c.setAddress(rs.getString("address"));
                c.setState(rs.getString("state"));
                c.setRole(rs.getString("role"));
                return c;
            }
        } catch (SQLException e) {
            System.out.println("Login error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Register a new consumer
     */
    public boolean register(Consumer consumer) {
        String sql = "INSERT INTO consumers (name, email, password, address, state) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, consumer.getName());
            ps.setString(2, consumer.getEmail());
            ps.setString(3, consumer.getPassword());
            ps.setString(4, consumer.getAddress());
            ps.setString(5, consumer.getState());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Register error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Get consumer by ID
     */
    public Consumer getConsumerById(int id) {
        String sql = "SELECT * FROM consumers WHERE consumer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Consumer c = new Consumer();
                c.setConsumerId(rs.getInt("consumer_id"));
                c.setName(rs.getString("name"));
                c.setEmail(rs.getString("email"));
                c.setAddress(rs.getString("address"));
                c.setState(rs.getString("state"));
                c.setRole(rs.getString("role"));
                return c;
            }
        } catch (SQLException e) {
            System.out.println("Fetch error: " + e.getMessage());
        }
        return null;
    }
}
