import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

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
    private static final String DB_URL = "jdbc:mysql://localhost:3306/lab10";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Root@123";
    
    // TODO: Set your actual student number
    private static final String STUDENT_NUMBER = "n01737533";

    public static void main(String[] args) {
        // Implement the JDBC logic and Java collections aggregation here
        System.out.println("CPAN 211 Lab 10 - DB Connectivity");
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver loaded successfully!");
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Connected to MySQL!");
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("DROP TABLE IF EXISTS " + STUDENT_NUMBER + "_Orders");
            String sql = "CREATE TABLE IF NOT EXISTS " + STUDENT_NUMBER + "_Orders (" +
             "Customer VARCHAR(50)," +
             "Product VARCHAR(50)," +
             "Price INT" +
             ");";

            stmt.executeUpdate(sql);
            System.out.println("Table created successfully!");
            String script = Files.readString(Paths.get("src/main/resources/salesScripts.sql"));
            script = script.replace("CREATE TABLE Sales", "CREATE TABLE IF NOT EXISTS " + STUDENT_NUMBER + "_Orders");
            script = script.replace("INSERT INTO Sales", "INSERT INTO " + STUDENT_NUMBER + "_Orders");

            for (String query : script.split(";")) {
                if (!query.trim().isEmpty()) {
                    stmt.executeUpdate(query);
                }
            }

            System.out.println("Data inserted successfully!");
            ResultSet rs = stmt.executeQuery(
                "SELECT * FROM " + STUDENT_NUMBER + "_Orders"
            );

            while (rs.next()) {
                System.out.println(
                    rs.getString("Customer") + " | " +
                    rs.getString("Product") + " | " +
                    rs.getInt("Price")
                );
            }
            rs = stmt.executeQuery("SELECT * FROM " + STUDENT_NUMBER + "_Orders");
            Map<String, Integer> totals = new HashMap<>();

            while (rs.next()) {
                String customer = rs.getString("Customer");
                int price = rs.getInt("Price");

                totals.put(customer, totals.getOrDefault(customer, 0) + price);
            }

            System.out.println("\nFinal Bills:");

            for (String customer : totals.keySet()) {
                System.out.println(customer + " : $" + totals.get(customer));
            }

            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
