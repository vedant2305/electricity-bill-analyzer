package com.electricitybill.dao;

import com.electricitybill.model.Bill;
import com.electricitybill.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Bill
 * Handles save, fetch, history operations
 */
public class BillDAO {

    /**
     * Save a new bill to DB, returns generated bill_id
     */
    public int saveBill(Bill bill) {
        String sql = "INSERT INTO bills (consumer_id, month, year, units_consumed, energy_charges, " +
                     "fixed_charges, tax_amount, total_amount, effective_rate, state) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, bill.getConsumerId());
            ps.setString(2, bill.getMonth());
            ps.setInt(3, bill.getYear());
            ps.setDouble(4, bill.getUnitsConsumed());
            ps.setDouble(5, bill.getEnergyCharges());
            ps.setDouble(6, bill.getFixedCharges());
            ps.setDouble(7, bill.getTaxAmount());
            ps.setDouble(8, bill.getTotalAmount());
            ps.setDouble(9, bill.getEffectiveRate());
            ps.setString(10, bill.getState());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                ResultSet keys = ps.getGeneratedKeys();
                if (keys.next()) return keys.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Save bill error: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Get all bills for a consumer (latest first)
     */
    public List<Bill> getBillsByConsumer(int consumerId) {
        List<Bill> bills = new ArrayList<>();
        String sql = "SELECT * FROM bills WHERE consumer_id = ? ORDER BY bill_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, consumerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Bill b = new Bill();
                b.setBillId(rs.getInt("bill_id"));
                b.setConsumerId(rs.getInt("consumer_id"));
                b.setMonth(rs.getString("month"));
                b.setYear(rs.getInt("year"));
                b.setUnitsConsumed(rs.getDouble("units_consumed"));
                b.setEnergyCharges(rs.getDouble("energy_charges"));
                b.setFixedCharges(rs.getDouble("fixed_charges"));
                b.setTaxAmount(rs.getDouble("tax_amount"));
                b.setTotalAmount(rs.getDouble("total_amount"));
                b.setEffectiveRate(rs.getDouble("effective_rate"));
                b.setState(rs.getString("state"));
                b.setBillDate(rs.getTimestamp("bill_date"));
                bills.add(b);
            }

        } catch (SQLException e) {
            System.out.println("Fetch bills error: " + e.getMessage());
        }
        return bills;
    }

    /**
     * Get last N bills for anomaly detection
     */
    public List<Bill> getRecentBills(int consumerId, int limit) {
        List<Bill> bills = new ArrayList<>();
        String sql = "SELECT * FROM bills WHERE consumer_id = ? ORDER BY bill_date DESC LIMIT ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, consumerId);
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Bill b = new Bill();
                b.setBillId(rs.getInt("bill_id"));
                b.setMonth(rs.getString("month"));
                b.setYear(rs.getInt("year"));
                b.setUnitsConsumed(rs.getDouble("units_consumed"));
                b.setTotalAmount(rs.getDouble("total_amount"));
                bills.add(b);
            }

        } catch (SQLException e) {
            System.out.println("Fetch recent bills error: " + e.getMessage());
        }
        return bills;
    }
}
