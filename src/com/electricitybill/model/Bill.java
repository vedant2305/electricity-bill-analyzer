package com.electricitybill.model;

import java.sql.Timestamp;

/**
 * Model class representing a Bill
 * Demonstrates OOP - Encapsulation
 */
public class Bill {

    private int billId;
    private int consumerId;
    private String month;
    private int year;
    private double unitsConsumed;
    private double energyCharges;
    private double fixedCharges;
    private double taxAmount;
    private double totalAmount;
    private double effectiveRate;
    private String state;
    private Timestamp billDate;

    // Default constructor
    public Bill() {}

    // Parameterized constructor
    public Bill(int consumerId, String month, int year, double unitsConsumed,
                double energyCharges, double fixedCharges, double taxAmount,
                double totalAmount, double effectiveRate, String state) {
        this.consumerId = consumerId;
        this.month = month;
        this.year = year;
        this.unitsConsumed = unitsConsumed;
        this.energyCharges = energyCharges;
        this.fixedCharges = fixedCharges;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
        this.effectiveRate = effectiveRate;
        this.state = state;
    }

    // Getters and Setters
    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public int getConsumerId() { return consumerId; }
    public void setConsumerId(int consumerId) { this.consumerId = consumerId; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public double getUnitsConsumed() { return unitsConsumed; }
    public void setUnitsConsumed(double unitsConsumed) { this.unitsConsumed = unitsConsumed; }

    public double getEnergyCharges() { return energyCharges; }
    public void setEnergyCharges(double energyCharges) { this.energyCharges = energyCharges; }

    public double getFixedCharges() { return fixedCharges; }
    public void setFixedCharges(double fixedCharges) { this.fixedCharges = fixedCharges; }

    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public double getEffectiveRate() { return effectiveRate; }
    public void setEffectiveRate(double effectiveRate) { this.effectiveRate = effectiveRate; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public Timestamp getBillDate() { return billDate; }
    public void setBillDate(Timestamp billDate) { this.billDate = billDate; }

    @Override
    public String toString() {
        return String.format("Bill{month=%s %d, units=%.1f, total=%.2f}", month, year, unitsConsumed, totalAmount);
    }
}
