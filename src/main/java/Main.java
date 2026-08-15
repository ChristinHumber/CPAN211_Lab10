import java.io.BufferedReader;
import java.io.InputStreamReader;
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

    // Database information
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/cpan211";

    private static final String DB_USER = "Rudra";
    private static final String DB_PASSWORD = "Rudra@148";

    // Student number
    private static final String STUDENT_NUMBER = "n01407670";

    public static void main(String[] args) {
        runProgram();
    }

    public static void runProgram() {

        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to MySQL database
            Connection connection =
                    DriverManager.getConnection(
                            DB_URL,
                            DB_USER,
                            DB_PASSWORD
                    );

            System.out.println("Connected to database.");

            // Create and populate the table
            executeSQLFile(connection);

            // Calculate and print customer bills
            printCustomerBills(connection);

            connection.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void executeSQLFile(Connection connection) {

        String tableName = STUDENT_NUMBER + "_Orders";

        try {
            // Remove old table if it exists
            Statement statement = connection.createStatement();

            statement.executeUpdate(
                    "DROP TABLE IF EXISTS " + tableName
            );

            statement.close();

            // Read salesScripts.sql from resources
            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    Main.class
                                            .getClassLoader()
                                            .getResourceAsStream(
                                                    "salesScripts.sql"
                                            )
                            )
                    );

            StringBuilder sql = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {

                // Ignore comments and empty lines
                if (line.trim().startsWith("--")
                        || line.trim().isEmpty()) {
                    continue;
                }

                sql.append(line).append(" ");

                if (line.trim().endsWith(";")) {

                    String query = sql.toString();

                    // Change Sales to student number table
                    query = query.replace(
                            "Sales",
                            tableName
                    );

                    Statement sqlStatement =
                            connection.createStatement();

                    sqlStatement.execute(query);

                    sqlStatement.close();

                    sql.setLength(0);
                }
            }

            reader.close();

            System.out.println(
                    tableName + " table created and populated."
            );

        } catch (Exception e) {
            System.out.println(
                    "SQL file error: " + e.getMessage()
            );
        }
    }

    public static void printCustomerBills(
            Connection connection) {

        String tableName = STUDENT_NUMBER + "_Orders";

        // HashMap stores each customer and final bill
        Map<String, Integer> customerBills =
                new HashMap<>();

        try {
            Statement statement =
                    connection.createStatement();

            // Retrieve all records
            ResultSet resultSet =
                    statement.executeQuery(
                            "SELECT * FROM " + tableName
                    );

            while (resultSet.next()) {

                String customer =
                        resultSet.getString("Customer");

                int price =
                        resultSet.getInt("Price");

                // Add price to customer's existing total
                if (customerBills.containsKey(customer)) {

                    int currentTotal =
                            customerBills.get(customer);

                    customerBills.put(
                            customer,
                            currentTotal + price
                    );

                } else {

                    customerBills.put(
                            customer,
                            price
                    );
                }
            }

            System.out.println();
            System.out.println("Customer Final Bills");
            System.out.println("--------------------");

            // Print each customer only once
            for (Map.Entry<String, Integer> entry
                    : customerBills.entrySet()) {

                System.out.println(
                        entry.getKey()
                                + ": $"
                                + entry.getValue()
                );
            }

            resultSet.close();
            statement.close();

        } catch (Exception e) {
            System.out.println(
                    "Error retrieving records: "
                            + e.getMessage()
            );
        }
    }
}