package com.electricitybill.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Core slab rate calculation engine
 * Implements real Indian electricity tariff slabs
 * Supports: Maharashtra (MSEDCL), Delhi (BSES), Karnataka (BESCOM)
 */
public class SlabCalculator {

    // Inner class to hold slab breakdown details
    public static class SlabDetail {
        public String label;
        public double units;
        public double rate;
        public double charge;

        public SlabDetail(String label, double units, double rate, double charge) {
            this.label = label;
            this.units = units;
            this.rate = rate;
            this.charge = charge;
        }
    }

    // Inner class to hold full calculation result
    public static class BillResult {
        public double energyCharges;
        public double fixedCharges;
        public double taxAmount;
        public double totalAmount;
        public double effectiveRate;
        public List<SlabDetail> slabBreakdown;

        public BillResult() {
            slabBreakdown = new ArrayList<>();
        }
    }

    /**
     * Calculate bill based on state and units consumed
     * @param state - "Maharashtra", "Delhi", "Karnataka"
     * @param units - kWh consumed
     * @return BillResult with full breakdown
     */
    public static BillResult calculate(String state, double units) {
        BillResult result = new BillResult();

        switch (state) {
            case "Maharashtra":
                result = calculateMaharashtra(units);
                break;
            case "Delhi":
                result = calculateDelhi(units);
                break;
            case "Karnataka":
                result = calculateKarnataka(units);
                break;
            default:
                result = calculateMaharashtra(units); // Default fallback
        }

        result.effectiveRate = (units > 0) ? result.totalAmount / units : 0;
        return result;
    }

    /**
     * Maharashtra - MSEDCL Domestic Tariff
     */
    private static BillResult calculateMaharashtra(double units) {
        BillResult result = new BillResult();
        double remaining = units;
        double energy = 0;

        // Slab 1: 0-100 units @ ₹2.23
        double slab1 = Math.min(remaining, 100);
        double charge1 = slab1 * 2.23;
        energy += charge1;
        result.slabBreakdown.add(new SlabDetail("0–100 units", slab1, 2.23, charge1));
        remaining -= slab1;

        // Slab 2: 101-300 units @ ₹4.65
        if (remaining > 0) {
            double slab2 = Math.min(remaining, 200);
            double charge2 = slab2 * 4.65;
            energy += charge2;
            result.slabBreakdown.add(new SlabDetail("101–300 units", slab2, 4.65, charge2));
            remaining -= slab2;
        }

        // Slab 3: 301-500 units @ ₹7.12
        if (remaining > 0) {
            double slab3 = Math.min(remaining, 200);
            double charge3 = slab3 * 7.12;
            energy += charge3;
            result.slabBreakdown.add(new SlabDetail("301–500 units", slab3, 7.12, charge3));
            remaining -= slab3;
        }

        // Slab 4: 500+ units @ ₹9.54
        if (remaining > 0) {
            double charge4 = remaining * 9.54;
            energy += charge4;
            result.slabBreakdown.add(new SlabDetail("500+ units", remaining, 9.54, charge4));
        }

        result.energyCharges = Math.round(energy * 100.0) / 100.0;
        result.fixedCharges = 95.0;
        result.taxAmount = Math.round((energy + 95.0) * 0.16 * 100.0) / 100.0;
        result.totalAmount = Math.round((result.energyCharges + result.fixedCharges + result.taxAmount) * 100.0) / 100.0;
        return result;
    }

    /**
     * Delhi - BSES Domestic Tariff
     */
    private static BillResult calculateDelhi(double units) {
        BillResult result = new BillResult();
        double remaining = units;
        double energy = 0;

        double slab1 = Math.min(remaining, 200);
        double c1 = slab1 * 3.00;
        energy += c1;
        result.slabBreakdown.add(new SlabDetail("0–200 units", slab1, 3.00, c1));
        remaining -= slab1;

        if (remaining > 0) {
            double slab2 = Math.min(remaining, 200);
            double c2 = slab2 * 4.50;
            energy += c2;
            result.slabBreakdown.add(new SlabDetail("201–400 units", slab2, 4.50, c2));
            remaining -= slab2;
        }

        if (remaining > 0) {
            double slab3 = Math.min(remaining, 400);
            double c3 = slab3 * 6.00;
            energy += c3;
            result.slabBreakdown.add(new SlabDetail("401–800 units", slab3, 6.00, c3));
            remaining -= slab3;
        }

        if (remaining > 0) {
            double c4 = remaining * 7.00;
            energy += c4;
            result.slabBreakdown.add(new SlabDetail("800+ units", remaining, 7.00, c4));
        }

        result.energyCharges = Math.round(energy * 100.0) / 100.0;
        result.fixedCharges = 125.0;
        result.taxAmount = Math.round((energy + 125.0) * 0.08 * 100.0) / 100.0;
        result.totalAmount = Math.round((result.energyCharges + result.fixedCharges + result.taxAmount) * 100.0) / 100.0;
        return result;
    }

    /**
     * Karnataka - BESCOM Domestic Tariff
     */
    private static BillResult calculateKarnataka(double units) {
        BillResult result = new BillResult();
        double remaining = units;
        double energy = 0;

        // First 30 units free
        double slab1 = Math.min(remaining, 30);
        result.slabBreakdown.add(new SlabDetail("0–30 units (free)", slab1, 0.00, 0));
        remaining -= slab1;

        if (remaining > 0) {
            double slab2 = Math.min(remaining, 70);
            double c2 = slab2 * 3.15;
            energy += c2;
            result.slabBreakdown.add(new SlabDetail("31–100 units", slab2, 3.15, c2));
            remaining -= slab2;
        }

        if (remaining > 0) {
            double slab3 = Math.min(remaining, 100);
            double c3 = slab3 * 5.85;
            energy += c3;
            result.slabBreakdown.add(new SlabDetail("101–200 units", slab3, 5.85, c3));
            remaining -= slab3;
        }

        if (remaining > 0) {
            double c4 = remaining * 7.30;
            energy += c4;
            result.slabBreakdown.add(new SlabDetail("200+ units", remaining, 7.30, c4));
        }

        result.energyCharges = Math.round(energy * 100.0) / 100.0;
        result.fixedCharges = 50.0;
        result.taxAmount = Math.round((energy + 50.0) * 0.12 * 100.0) / 100.0;
        result.totalAmount = Math.round((result.energyCharges + result.fixedCharges + result.taxAmount) * 100.0) / 100.0;
        return result;
    }
}
