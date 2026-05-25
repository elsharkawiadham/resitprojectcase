package database;

import java.sql.*;
import java.io.*;

public class DatabaseManager {

    private Connection connection;

    //Get connection
    public Connection getConnection() {
        return connection;
    }

    //Connect to SQLite
    public void connect() {
        try {
            connection = DriverManager.getConnection("jdbc:sqlite:database/app.db");
            System.out.println("Connected to database");
        } catch (Exception e) {
            System.out.println("Error connecting to database");
            e.printStackTrace();
        }
    }

    //Create tables
    public void createTables() {
        try {
            Statement stmt = connection.createStatement();

            stmt.execute("CREATE TABLE IF NOT EXISTS LabResultGroup (" +
                    "groupId TEXT PRIMARY KEY," +
                    "groupName TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS LabResult (" +
                    "labResultId TEXT PRIMARY KEY," +
                    "patientId TEXT," +
                    "groupId TEXT," +
                    "unit TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS Measurement (" +
                    "measurementId TEXT PRIMARY KEY," +
                    "labResultId TEXT," +
                    "date TEXT," +
                    "value REAL)");

            System.out.println("Tables ready");

        } catch (Exception e) {
            System.out.println("Error creating tables");
            e.printStackTrace();
        }
    }

    //Load LabResultGroup CSV
    public void loadLabResultGroupCSV(String filePath) {

        String query = "INSERT OR IGNORE INTO LabResultGroup (groupId, groupName) VALUES (?, ?)";

        try (BufferedReader br = new BufferedReader(new FileReader(filePath));
             PreparedStatement pstmt = connection.prepareStatement(query)) {

            String line;
            br.readLine(); // skip header

            while ((line = br.readLine()) != null) {

                String[] v = line.split(";");

                if (v.length < 2) continue;

                pstmt.setString(1, v[0]);
                pstmt.setString(2, v[1]);

                pstmt.executeUpdate();
            }

            System.out.println("LabResultGroup loaded");

        } catch (Exception e) {
            System.out.println("Error loading LabResultGroup");
            e.printStackTrace();
        }
    }

    //Load LabResult CSV
    public void loadLabResultCSV(String filePath) {

        String query = "INSERT OR IGNORE INTO LabResult (labResultId, patientId, groupId, unit) VALUES (?, ?, ?, ?)";

        try (BufferedReader br = new BufferedReader(new FileReader(filePath));
             PreparedStatement pstmt = connection.prepareStatement(query)) {

            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {

                String[] v = line.split(";");

                if (v.length < 4) continue;

                pstmt.setString(1, v[0]);
                pstmt.setString(2, v[1]);
                pstmt.setString(3, v[2]);
                pstmt.setString(4, v[3]);

                pstmt.executeUpdate();
            }

            System.out.println("LabResult loaded");

        } catch (Exception e) {
            System.out.println("Error loading LabResult");
            e.printStackTrace();
        }
    }

    // Load Measurement CSV
    public void loadMeasurementCSV(String filePath) {

        String query = "INSERT OR IGNORE INTO Measurement (measurementId, labResultId, date, value) VALUES (?, ?, ?, ?)";

        try (BufferedReader br = new BufferedReader(new FileReader(filePath));
             PreparedStatement pstmt = connection.prepareStatement(query)) {

            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {

                String[] v = line.split(";");

                if (v.length < 4) continue;

                pstmt.setString(1, v[0]); // measurementId
                pstmt.setString(2, v[1]); // labResultId
                pstmt.setString(3, v[2]); // date

                String valueStr = v[3].trim();

                if (valueStr.isEmpty()) continue;

                try {
                    double val = Double.parseDouble(valueStr);
                    pstmt.setDouble(4, val);
                } catch (Exception e) {
                    continue; // skip invalid values
                }

                pstmt.executeUpdate();
            }

            System.out.println("Measurement loaded");

        } catch (Exception e) {
            System.out.println("Error loading Measurement");
            e.printStackTrace();
        }
    }
}