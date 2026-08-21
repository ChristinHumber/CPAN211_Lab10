import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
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
    private static final String DB_PASSWORD = "Apple";
    
    // TODO: Set your actual student number
    private static final String STUDENT_NUMBER = "n01609191";

    public static void main(String[] args) {
        // Implement the JDBC logic and Java collections aggregation here
        System.out.println("CPAN 211 Lab 10 - DB Connectivity");
        
        Connection connection = null;
        Statement statement = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;
        
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            
            String tableName = STUDENT_NUMBER + "_Orders";
            
            statement = connection.createStatement();
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS " + tableName + " (" +
                                   "order_id INT PRIMARY KEY AUTO_INCREMENT, " +
                                   "customer_name VARCHAR(100) NOT NULL, " +
                                   "item VARCHAR(100) NOT NULL, " +
                                   "quantity INT NOT NULL, " +
                                   "price DECIMAL(10,2) NOT NULL, " +
                                   "order_date DATE NOT NULL" +
                                   ")");
            
            String sqlScript = readSQLScript("/salesScripts.sql");
            String[] sqlStatements = sqlScript.split(";");
            for (String sql : sqlStatements) {
                String trimmedSQL = sql.trim();
                if (!trimmedSQL.isEmpty()) {
                    statement.executeUpdate(trimmedSQL);
                }
            }
            
            resultSet = statement.executeQuery("SELECT customer_name, quantity, price FROM " + tableName);
            
            Map<String, Double> customerBills = new HashMap<>();
            
            while (resultSet.next()) {
                String customerName = resultSet.getString("customer_name");
                double total = resultSet.getInt("quantity") * resultSet.getDouble("price");
                
                if (customerBills.containsKey(customerName)) {
                    customerBills.put(customerName, customerBills.get(customerName) + total);
                } else {
                    customerBills.put(customerName, total);
                }
            }
            
            for (String customer : customerBills.keySet()) {
                System.out.println(customer + ": $" + String.format("%.2f", customerBills.get(customer)));
            }
            
        } catch (Exception except) {
            System.out.println("Error: " + except.getMessage());
        } finally {
            try {
                if (resultSet != null) resultSet.close();
                if (preparedStatement != null) preparedStatement.close();
                if (statement != null) statement.close();
                if (connection != null) connection.close();
            } catch (Exception except) {
                System.out.println("Error closing: " + except.getMessage());
            }
        }
    }
    
    private static String readSQLScript(String resourcePath) {
        try {
            java.io.InputStream inputStream = Main.class.getResourceAsStream(resourcePath);
            java.util.Scanner scanner = new java.util.Scanner(inputStream, "UTF-8");
            StringBuilder content = new StringBuilder();
            while (scanner.hasNextLine()) {
                content.append(scanner.nextLine()).append("\n");
            }
            scanner.close();
            return content.toString();
        } catch (Exception except) {
            return "";
        }
    }
}