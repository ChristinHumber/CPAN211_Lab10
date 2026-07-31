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

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/cpan211_lab10";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "H05011995o.";

    private static final String STUDENT_NUMBER = "n10003818";

    public static void main(String[] args) {
        try {
            runLab();
        } catch (Exception e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static void runLab() throws Exception {

        Class.forName("com.mysql.cj.jdbc.Driver");

        try (Connection connection =
                     DriverManager.getConnection(
                             DB_URL,
                             DB_USER,
                             DB_PASSWORD)) {

            String tableName = STUDENT_NUMBER + "_Orders";

            // Create the student-specific Orders table
            try (Statement statement = connection.createStatement()) {

                statement.executeUpdate(
                        "DROP TABLE IF EXISTS " + tableName);

                String createTable =
                        "CREATE TABLE " + tableName + " (" +
                        "Customer VARCHAR(50), " +
                        "Product VARCHAR(50), " +
                        "Price INT)";

                statement.executeUpdate(createTable);
            }

            // Insert the sales data
            String insertSQL =
                    "INSERT INTO " + tableName +
                    " (Customer, Product, Price) VALUES (?, ?, ?)";

            try (PreparedStatement preparedStatement =
                         connection.prepareStatement(insertSQL)) {

                String[][] sales = {
                        {"Washington", "Dress", "119"},
                        {"Adams", "Shirt", "55"},
                        {"Adams", "Tie", "22"},
                        {"Washington", "Blouse", "75"},
                        {"Franklin", "Hat", "33"},
                        {"Livingston", "Gloves", "19"},
                        {"Livingston", "Pants", "89"},
                        {"Read", "Dress", "99"}
                };

                for (String[] sale : sales) {
                    preparedStatement.setString(1, sale[0]);
                    preparedStatement.setString(2, sale[1]);
                    preparedStatement.setInt(3, Integer.parseInt(sale[2]));
                    preparedStatement.executeUpdate();
                }
            }

            // Retrieve records and calculate totals in Java
            Map<String, Integer> customerBills = new HashMap<>();

            String selectSQL =
                    "SELECT Customer, Product, Price FROM " + tableName;

            try (Statement statement = connection.createStatement();
                 ResultSet resultSet =
                         statement.executeQuery(selectSQL)) {

                while (resultSet.next()) {

                    String customer =
                            resultSet.getString("Customer");

                    int price =
                            resultSet.getInt("Price");

                    customerBills.put(
                            customer,
                            customerBills.getOrDefault(customer, 0)
                                    + price
                    );
                }
            }

            // Print each customer only once
            System.out.println("Final bills:");

            for (Map.Entry<String, Integer> entry :
                    customerBills.entrySet()) {

                System.out.println(
                        entry.getKey() + ": $" + entry.getValue());
            }
        }
    }
}