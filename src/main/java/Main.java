import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class Main {
    // TODO: Update connection details as per your MySQL local server settings
    private static final String DB_URL = "jdbc:mysql://localhost:3306/your_database";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";

    // TODO: Set your actual student number
    private static final String STUDENT_NUMBER = "n01577515";
    private static final String TABLE_NAME = STUDENT_NUMBER + "_Orders";

    public static void main(String[] args) {
        System.out.println("CPAN 211 Lab 10 - DB Connectivity");

        try {
            // Load Driver (Optional for modern JDBC, but required by instructions)
            Class.forName("com.mysql.cj.jdbc.Driver");

            runLabLogic();
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
        }
    }

    private static void runLabLogic() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement()) {

            // 1. Create student-specific table
            String createTableSQL = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " ("
                    + "order_id INT PRIMARY KEY AUTO_INCREMENT, "
                    + "customer_name VARCHAR(100), "
                    + "amount DOUBLE"
                    + ");";
            stmt.executeUpdate(createTableSQL);

            
            executeSqlScriptResource(conn, "salesScripts.sql");

            // 3. Retrieve all records without SQL aggregation
            String query = "SELECT customer_name, amount FROM " + TABLE_NAME;
            Map<String, Double> customerTotals = new HashMap<>();

            try (ResultSet rs = stmt.executeQuery(query)) {
                while (rs.next()) {
                    String customer = rs.getString("customer_name");
                    double amount = rs.getDouble("amount");

                    // Aggregate in Java Map
                    customerTotals.put(customer, customerTotals.getOrDefault(customer, 0.0) + amount);
                }
            }

            // 4. Print final aggregated bills
            System.out.println("\n--- Customer Final Bills ---");
            for (Map.Entry<String, Double> entry : customerTotals.entrySet()) {
                System.out.printf("Customer: %-20s | Final Bill: $%.2f%n", entry.getKey(), entry.getValue());
            }

        } catch (Exception e) {
            System.err.println("Database operation failed: " + e.getMessage());
        }
    }

    private static void executeSqlScriptResource(Connection conn, String scriptName) {
        InputStream inputStream = Main.class.getClassLoader().getResourceAsStream(scriptName);
        if (inputStream == null) {
            System.err.println("Script " + scriptName + " not found in src/main/resources.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
             Statement stmt = conn.createStatement()) {

            StringBuilder sql = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                // Ignore comments and empty lines
                if (line.trim().startsWith("--") || line.trim().startsWith("#") || line.trim().isEmpty()) {
                    continue;
                }
                sql.append(line);
                if (line.trim().endsWith(";")) {
                    stmt.execute(sql.toString().replace("YOUR_TABLE_NAME", TABLE_NAME));
                    sql.setLength(0);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to execute SQL script: " + e.getMessage());
        }
    }
}