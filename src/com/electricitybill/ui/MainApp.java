package com.electricitybill.ui;

import com.electricitybill.ai.AIAnalyzer;
import com.electricitybill.ai.AIAnalyzer.AIInsight;
import com.electricitybill.dao.BillDAO;
import com.electricitybill.dao.ConsumerDAO;
import com.electricitybill.model.Bill;
import com.electricitybill.model.Consumer;
import com.electricitybill.util.SlabCalculator;
import com.electricitybill.util.SlabCalculator.BillResult;
import com.electricitybill.util.SlabCalculator.SlabDetail;

import java.util.Calendar;
import java.util.List;
import java.util.Scanner;

/**
 * Main console UI for the AI Electricity Bill Analyzer
 * Run this class to start the application
 */
public class MainApp {

    static Scanner sc = new Scanner(System.in);
    static ConsumerDAO consumerDAO = new ConsumerDAO();
    static BillDAO billDAO = new BillDAO();

    public static void main(String[] args) {
        printBanner();
        Consumer loggedIn = null;

        while (loggedIn == null) {
            System.out.println("\n1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
            int choice = Integer.parseInt(sc.nextLine().trim());

            switch (choice) {
                case 1: loggedIn = loginMenu(); break;
                case 2: registerMenu(); break;
                case 3: System.out.println("Goodbye!"); System.exit(0);
                default: System.out.println("Invalid choice.");
            }
        }

        // Main dashboard
        dashboard(loggedIn);
    }

    static Consumer loginMenu() {
        System.out.print("\nEmail: ");
        String email = sc.nextLine().trim();
        System.out.print("Password: ");
        String pass = sc.nextLine().trim();

        Consumer c = consumerDAO.login(email, pass);
        if (c != null) {
            System.out.println("\nWelcome, " + c.getName() + "! [" + c.getRole() + "]");
        } else {
            System.out.println("Invalid credentials. Try again.");
        }
        return c;
    }

    static void registerMenu() {
        System.out.println("\n--- Register ---");
        System.out.print("Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        System.out.print("Password: ");
        String pass = sc.nextLine().trim();
        System.out.print("Address: ");
        String addr = sc.nextLine().trim();
        System.out.print("State (Maharashtra / Delhi / Karnataka): ");
        String state = sc.nextLine().trim();

        Consumer c = new Consumer(name, email, pass, addr, state);
        boolean success = consumerDAO.register(c);
        System.out.println(success ? "Registered! You can now login." : "Registration failed. Email may exist.");
    }

    static void dashboard(Consumer consumer) {
        while (true) {
            System.out.println("\n========= DASHBOARD =========");
            System.out.println("1. Calculate new bill");
            System.out.println("2. View bill history");
            System.out.println("3. Logout");
            System.out.print("Choice: ");
            int choice = Integer.parseInt(sc.nextLine().trim());

            switch (choice) {
                case 1: calculateBill(consumer); break;
                case 2: viewHistory(consumer); break;
                case 3: System.out.println("Logged out."); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    static void calculateBill(Consumer consumer) {
        System.out.println("\n--- New Bill ---");
        System.out.print("Units consumed (kWh): ");
        double units = Double.parseDouble(sc.nextLine().trim());

        System.out.print("Month (e.g. May): ");
        String month = sc.nextLine().trim();
        int year = Calendar.getInstance().get(Calendar.YEAR);

        String state = consumer.getState();
        System.out.println("Using state: " + state);

        // Calculate using slab engine
        BillResult result = SlabCalculator.calculate(state, units);

        // Display slab breakdown
        System.out.println("\n--- Slab Breakdown ---");
        System.out.printf("%-20s %-12s %-12s %-12s%n", "Slab", "Units", "Rate", "Charge");
        System.out.println("-".repeat(60));
        for (SlabDetail s : result.slabBreakdown) {
            System.out.printf("%-20s %-12.1f ₹%-11.2f ₹%-11.2f%n",
                s.label, s.units, s.rate, s.charge);
        }
        System.out.println("-".repeat(60));
        System.out.printf("%-20s %-24s ₹%.2f%n", "Energy Charges", "", result.energyCharges);
        System.out.printf("%-20s %-24s ₹%.2f%n", "Fixed Charges", "", result.fixedCharges);
        System.out.printf("%-20s %-24s ₹%.2f%n", "Tax", "", result.taxAmount);
        System.out.println("=".repeat(60));
        System.out.printf("%-20s %-24s ₹%.2f%n", "TOTAL BILL", "", result.totalAmount);
        System.out.printf("Effective rate: ₹%.2f/unit%n", result.effectiveRate);

        // Save bill to DB
        Bill bill = new Bill(
            consumer.getConsumerId(), month, year, units,
            result.energyCharges, result.fixedCharges,
            result.taxAmount, result.totalAmount, result.effectiveRate, state
        );
        int billId = billDAO.saveBill(bill);
        bill.setBillId(billId);
        System.out.println("\nBill saved. ID: " + billId);

        // AI Analysis
        System.out.print("\nGet AI insights? (y/n): ");
        String choice = sc.nextLine().trim();
        if (choice.equalsIgnoreCase("y")) {
            System.out.println("Calling Claude AI...");
            List<Bill> recentBills = billDAO.getRecentBills(consumer.getConsumerId(), 3);
            AIInsight insight = AIAnalyzer.analyze(bill, recentBills, consumer.getName());

            System.out.println("\n" + insight.toString());

            // Save analysis to DB
            AIAnalyzer.saveAnalysis(billId, consumer.getConsumerId(), insight);
            System.out.println("\nAnalysis saved to DB.");
        }
    }

    static void viewHistory(Consumer consumer) {
        List<Bill> bills = billDAO.getBillsByConsumer(consumer.getConsumerId());
        if (bills.isEmpty()) {
            System.out.println("\nNo bills found. Calculate your first bill.");
            return;
        }

        System.out.println("\n--- Bill History ---");
        System.out.printf("%-5s %-12s %-6s %-12s %-12s %-10s%n",
            "ID", "Month", "Year", "Units", "Total", "State");
        System.out.println("-".repeat(60));
        for (Bill b : bills) {
            System.out.printf("%-5d %-12s %-6d %-12.1f ₹%-11.2f %-10s%n",
                b.getBillId(), b.getMonth(), b.getYear(),
                b.getUnitsConsumed(), b.getTotalAmount(), b.getState());
        }
    }

    static void printBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   AI ELECTRICITY BILL ANALYZER           ║");
        System.out.println("║   Java + MySQL + Claude AI               ║");
        System.out.println("║   Developed by: Vedant Dixit             ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }
}
