import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * CPAN 211 Lab 10 - DB Connectivity
 * 
 * Goals:
 * - Practice JDBC
 * 
 * Instructions:
 * 1. Load the MySQL database driver.
 * 2. Connect to the database.
 * 3. Create a table named 'YourStudentNumber_Orders' (e.g. n01234567_Orders).
 * 4. Populate the table with the data from 'salesScripts.sql' located in resources.
 * 5. Retrieve all the records through an SQL query.
 * 6. Provide a printout of all customers with their final bills (total price summed in Java, not SQL).
 * 7. Ensure each customer is listed only once by using a Java Collection (e.g., Map).
 * 8. Handle all exceptions cleanly so that main does not throw any exceptions.
 */
public class Main {

    // TODO: Update connection details as per your MySQL local server settings
    private static final String DB_URL = "jdbc:mysql://localhost:3306/Store";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Pass#1rd";
    
    // TODO: Set your actual student number
    private static final String STUDENT_NUMBER = "n01751994";

    public static void main(String[] args) {
        // Implement the JDBC logic and Java collections aggregation here
        System.out.println("CPAN 211 Lab 10 - DB Connectivity");
        try {
            Connection conn = DriverManager.getConnection(
                    DB_URL,
                    DB_USER,
                    DB_PASSWORD
            );

            System.out.println("Connected to database!");
            String tableName = STUDENT_NUMBER + "_Orders";

            String createTableSQL =
                    "CREATE TABLE IF NOT EXISTS " + tableName + " (" +
                            "Customer VARCHAR(50), " +
                            "Product VARCHAR(50), " +
                            "Price INT)";

            Statement stmt = conn.createStatement();
            stmt.executeUpdate(createTableSQL);

            System.out.println("Table created: " + tableName);
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            Main.class.getResourceAsStream("/salesScripts.sql")
                    )
            );

            StringBuilder sql = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                sql.append(line);
                sql.append("\n");
            }

            reader.close();

            String[] queries = sql.toString().split(";");

            Statement statement = conn.createStatement();

            for (String query : queries) {
                if (!query.trim().isEmpty()) {
                    statement.executeUpdate(query);
                }
            }

            System.out.println("SQL script executed successfully!");
            Map<String, Integer> customerBills = new HashMap<>();

            String selectSQL = "SELECT Customer, Price FROM " + tableName;

            ResultSet rs = statement.executeQuery(selectSQL);

            while (rs.next()) {
                String customer = rs.getString("Customer");
                int price = rs.getInt("Price");

                customerBills.put(
                        customer,
                        customerBills.getOrDefault(customer, 0) + price
                );
            }

            System.out.println("\nCustomer Final Bills:");
            System.out.println("---------------------");

            for (Map.Entry<String, Integer> entry : customerBills.entrySet()) {
                System.out.println(entry.getKey() + " : $" + entry.getValue());
            }

            conn.close();

        } catch (Exception e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}
