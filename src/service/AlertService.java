package service;
import java.util.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;


public class AlertService {

    public String analyzeTrend(List<Double> values) {

        if (values.size() < 2) return "Not enough data";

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
    
    private static final String FILE_PATH = "alerts.txt";

        public void saveMessage(String patientId, String message) {

            String fullMessage = formatMessage(patientId, message);

            try (FileWriter writer = new FileWriter(FILE_PATH, true)) {

                writer.write(fullMessage + "\n");

            } catch (IOException e) {
                System.out.println("Error saving alert message");
                e.printStackTrace();
            }
        }

        //Format message
        private String formatMessage(String patientId, String message) {

            String timestamp = LocalDateTime.now().toString();

            return "[" + timestamp + "] " +
                "Patient: " + patientId +
                " | Message: " + message;
        }
}