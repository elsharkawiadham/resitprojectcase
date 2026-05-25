package service;

import java.sql.*;
import java.util.*;

public class PatientService {

    private Connection connection;

    public PatientService(Connection connection) {
        this.connection = connection;
    }

    //Get all patients
    public ResultSet getAllPatients() {
        String query = "SELECT DISTINCT patientId FROM LabResult";

        try {
            Statement stmt = connection.createStatement();
            return stmt.executeQuery(query);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    //validate patient data
    public boolean isPatientValid(String patientId) {

        String query = "SELECT COUNT(*) as count " +
                "FROM Measurement m " +
                "JOIN LabResult l ON m.labResultId = l.labResultId " +
                "WHERE l.patientId = ? AND m.value IS NOT NULL";

        try (PreparedStatement pstmt = connection.prepareStatement(query)) {

            pstmt.setString(1, patientId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count") > 0;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private void printSeparator(int[] widths) {
    System.out.print("+");
    for (int w : widths) {
        for (int i = 0; i < w + 2; i++) System.out.print("-");
        System.out.print("+");
    }
    System.out.println();
    }

    private void printRow(String[] row, int[] widths) {
        System.out.print("|");
        for (int i = 0; i < row.length; i++) {
            System.out.printf(" %-" + widths[i] + "s |", row[i]);
        }
        System.out.println();
    }

    public void getPatientMeasurements(String patientId) {

    String query = "SELECT m.date, m.value, l.unit, l.groupId, l.resultName, g.groupName " +
            "FROM Measurement m " +
            "JOIN LabResult l ON m.labResultId = l.labResultId " +
            "JOIN LabResultGroup g ON l.groupId = g.groupId " +
            "WHERE l.patientId = ? " +
            "ORDER BY m.date";

    List<Double> values = new ArrayList<>();

    try (PreparedStatement pstmt = connection.prepareStatement(query)) {

        pstmt.setString(1, patientId);
        ResultSet rs = pstmt.executeQuery();

        List<String[]> rows = new ArrayList<>();

        String[] headers = {"Date", "Result Name", "Group", "Value"};

        int[] colWidths = new int[headers.length];

        // Initialize with header width
        for (int i = 0; i < headers.length; i++) {
            colWidths[i] = headers[i].length();
        }

        boolean found = false;

        while (rs.next()) {
            found = true;

            String date = rs.getString("date");
            if (date.length() > 10) {
                date = date.substring(0, 10);
            }

            double value = rs.getDouble("value");
            String unit = rs.getString("unit");
            String groupName = rs.getString("groupName");
            String resultName = rs.getString("resultName");


            String valueFull = value + " " + unit;

            String[] row = {date, resultName, groupName, valueFull};
            rows.add(row);

            values.add(value);

            // Update column widths
            for (int i = 0; i < row.length; i++) {
                colWidths[i] = Math.max(colWidths[i], row[i].length());
            }
        }

        if (!found) {
            System.out.println("No data found.");
            return;
        }

        System.out.println("\nPatient: " + patientId);

        // Print separator
        printSeparator(colWidths);

        // Print header
        printRow(headers, colWidths);

        // Print separator
        printSeparator(colWidths);

        // Print rows
        for (String[] row : rows) {
            printRow(row, colWidths);
        }

        // Print bottom line
        printSeparator(colWidths);

        // ANALYSIS
        System.out.println("\n--- ANALYSIS ---");
        System.out.println(analyzeTrend(values));
        System.out.println("Average: " + calculateAverage(values));
        System.out.println("Min: " + Collections.min(values));
        System.out.println("Max: " + Collections.max(values));

    } catch (Exception e) {
        e.printStackTrace();
    }
}
    // Trend detection
    private String analyzeTrend(List<Double> values) {

        if (values.size() < 2) {
            return "Not enough data for analysis";
        }

        boolean increasing = true;
        boolean decreasing = true;

        for (int i = 1; i < values.size(); i++) {

            if (values.get(i) <= values.get(i - 1)) {
                increasing = false;
            }

            if (values.get(i) >= values.get(i - 1)) {
                decreasing = false;
            }
        }

        if (increasing) return "Increasing trend detected";
        if (decreasing) return "Decreasing trend detected";

        return "No clear trend";
    }

    // Average calculation
    private double calculateAverage(List<Double> values) {

        double sum = 0;

        for (double v : values) {
            sum += v;
        }

        return sum / values.size();
    }

    public List<String> getCriticalPatients() {

    String query = "SELECT DISTINCT l.patientId, m.value " +
            "FROM Measurement m " +
            "JOIN LabResult l ON m.labResultId = l.labResultId";

    List<String> result = new ArrayList<>();

        try (Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String patientId = rs.getString("patientId");
                double value = rs.getDouble("value");

                if (value > 50) { // adjust threshold if needed
                    if (!result.contains(patientId)) {
                        result.add(patientId);
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }

    public List<String> getPatientsWithFewResults() {

    String query = "SELECT l.patientId, COUNT(m.measurementId) as count " +
            "FROM Measurement m " +
            "JOIN LabResult l ON m.labResultId = l.labResultId " +
            "GROUP BY l.patientId";

    List<String> result = new ArrayList<>();

        try (Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String patientId = rs.getString("patientId");
                int count = rs.getInt("count");

                if (count <= 1) { // adjust if needed
                    result.add(patientId);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return result;
    }
}
