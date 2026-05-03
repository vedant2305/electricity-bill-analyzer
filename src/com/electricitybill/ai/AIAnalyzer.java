package com.electricitybill.ai;

import com.electricitybill.model.Bill;
import com.electricitybill.util.DBConnection;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.*;
import java.util.List;

/**
 * AI Analyzer using Claude API (Anthropic)
 * Provides: usage assessment, anomaly detection, saving tips, next-bill prediction
 *
 * Setup: Add your API key in the constant below
 * Dependency: org.json (download json-20231013.jar)
 */
public class AIAnalyzer {

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String API_KEY = "YOUR_ANTHROPIC_API_KEY"; // Replace with your key
    private static final String MODEL   = "claude-3-haiku-20240307";  // Fast + cheap model

    /**
     * Analyze a bill and get AI insights
     * @param currentBill - the bill just calculated
     * @param recentBills - past bills for comparison
     * @param consumerName - for personalized response
     * @return AIInsight object with analysis + tip + prediction
     */
    public static AIInsight analyze(Bill currentBill, List<Bill> recentBills, String consumerName) {
        String prompt = buildPrompt(currentBill, recentBills, consumerName);
        String rawResponse = callClaudeAPI(prompt);
        return parseResponse(rawResponse, currentBill);
    }

    private static String buildPrompt(Bill bill, List<Bill> history, String name) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an electricity bill analyzer for Indian households. Analyze concisely.\n\n");
        sb.append("Consumer: ").append(name).append("\n");
        sb.append("State: ").append(bill.getState()).append("\n");
        sb.append("Month: ").append(bill.getMonth()).append(" ").append(bill.getYear()).append("\n");
        sb.append("Units consumed: ").append(bill.getUnitsConsumed()).append(" kWh\n");
        sb.append("Energy charges: ₹").append(bill.getEnergyCharges()).append("\n");
        sb.append("Total bill: ₹").append(bill.getTotalAmount()).append("\n");
        sb.append("Effective rate: ₹").append(String.format("%.2f", bill.getEffectiveRate())).append("/unit\n\n");

        if (!history.isEmpty()) {
            sb.append("Past bills:\n");
            for (Bill b : history) {
                sb.append("- ").append(b.getMonth()).append(" ").append(b.getYear())
                  .append(": ").append(b.getUnitsConsumed()).append(" units = ₹")
                  .append(b.getTotalAmount()).append("\n");
            }
        }

        sb.append("\nRespond in this EXACT JSON format (no extra text):\n");
        sb.append("{\n");
        sb.append("  \"assessment\": \"one sentence about usage level\",\n");
        sb.append("  \"anomaly\": true or false,\n");
        sb.append("  \"anomaly_reason\": \"reason if anomaly, else empty string\",\n");
        sb.append("  \"saving_tip\": \"one specific actionable tip\",\n");
        sb.append("  \"predicted_next_bill\": 1234.56,\n");
        sb.append("  \"full_analysis\": \"2-3 sentence overall analysis\"\n");
        sb.append("}\n");

        return sb.toString();
    }

    private static String callClaudeAPI(String prompt) {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("x-api-key", API_KEY);
            conn.setRequestProperty("anthropic-version", "2023-06-01");
            conn.setDoOutput(true);

            // Build request JSON
            JSONObject requestBody = new JSONObject();
            requestBody.put("model", MODEL);
            requestBody.put("max_tokens", 500);

            JSONArray messages = new JSONArray();
            JSONObject message = new JSONObject();
            message.put("role", "user");
            message.put("content", prompt);
            messages.put(message);
            requestBody.put("messages", messages);

            // Send request
            OutputStream os = conn.getOutputStream();
            os.write(requestBody.toString().getBytes("UTF-8"));
            os.close();

            // Read response
            int code = conn.getResponseCode();
            InputStream is = (code == 200) ? conn.getInputStream() : conn.getErrorStream();
            System.out.println("API Response Code: " + code);
            BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) response.append(line);
            br.close();
            System.out.println("API Response Code: " + code);
            System.out.println("Raw API Response: " + response.toString());

            // Extract text content from Claude's response
            JSONObject jsonResponse = new JSONObject(response.toString());
            JSONArray content = jsonResponse.getJSONArray("content");
            return content.getJSONObject(0).getString("text");

        } catch (Exception e) {
            System.out.println("API call error: " + e.getMessage());
            return null;
        }
    }

    private static AIInsight parseResponse(String rawResponse, Bill bill) {
        AIInsight insight = new AIInsight();

        if (rawResponse == null) {
            insight.fullAnalysis = "AI analysis unavailable. Please check your API key.";
            insight.savingTip = "Reduce AC usage during peak hours (2PM-6PM) to save 15-20%.";
            insight.predictedNextBill = bill.getTotalAmount() * 0.95;
            insight.anomalyDetected = false;
            return insight;
        }

        try {
            // Clean up response in case model added extra text
            int start = rawResponse.indexOf("{");
            int end = rawResponse.lastIndexOf("}") + 1;
            String jsonStr = rawResponse.substring(start, end);

            JSONObject json = new JSONObject(jsonStr);
            insight.assessment     = json.optString("assessment", "");
            insight.anomalyDetected = json.optBoolean("anomaly", false);
            insight.anomalyReason  = json.optString("anomaly_reason", "");
            insight.savingTip      = json.optString("saving_tip", "");
            insight.predictedNextBill = json.optDouble("predicted_next_bill", bill.getTotalAmount());
            insight.fullAnalysis   = json.optString("full_analysis", "");

        } catch (Exception e) {
            insight.fullAnalysis = rawResponse; // fallback: show raw text
            insight.predictedNextBill = bill.getTotalAmount();
        }

        return insight;
    }

    /**
     * Save AI analysis result to DB
     */
    public static void saveAnalysis(int billId, int consumerId, AIInsight insight) {
        String sql = "INSERT INTO ai_analysis (bill_id, consumer_id, analysis_text, " +
                     "anomaly_detected, saving_tip, predicted_next_bill) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, billId);
            ps.setInt(2, consumerId);
            ps.setString(3, insight.fullAnalysis);
            ps.setBoolean(4, insight.anomalyDetected);
            ps.setString(5, insight.savingTip);
            ps.setDouble(6, insight.predictedNextBill);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Save analysis error: " + e.getMessage());
        }
    }

    /**
     * Simple inner class to hold AI result
     */
    public static class AIInsight {
        public String assessment      = "";
        public boolean anomalyDetected = false;
        public String anomalyReason   = "";
        public String savingTip       = "";
        public double predictedNextBill = 0;
        public String fullAnalysis    = "";

        @Override
        public String toString() {
            return String.format(
                "=== AI Analysis ===\n%s\n\nAnomaly: %s%s\nTip: %s\nNext month estimate: ₹%.2f",
                fullAnalysis,
                anomalyDetected ? "YES - " : "No",
                anomalyDetected ? anomalyReason : "",
                savingTip,
                predictedNextBill
            );
        }
    }
}
