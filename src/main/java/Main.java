import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class Main {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/cpan211";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Humber@123";
    private static final String STUDENT_NUMBER = "n01752801";

    public static void main(String[] args) {

        System.out.println("CPAN 211 Lab 10 - DB Connectivity");

        Map<String, Integer> customerBills = new HashMap<>();

        try {

            // Load JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Connect to MySQL
            Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

            String tableName = STUDENT_NUMBER + "_Orders";

            Statement statement = connection.createStatement();

            // Create table
            String createTable =
                    "CREATE TABLE IF NOT EXISTS " + tableName +
                            " (Customer VARCHAR(50), Product VARCHAR(50), Price INT)";

            statement.executeUpdate(createTable);

            // Clear old data
            statement.executeUpdate("DELETE FROM " + tableName);

            // Copy data from Sales table
            statement.executeUpdate(
                    "INSERT INTO " + tableName +
                            " (Customer, Product, Price) " +
                            "SELECT Customer, Product, Price FROM Sales"
            );

            // Read data
            String sql = "SELECT Customer, Price FROM " + tableName;

            PreparedStatement preparedStatement =
                    connection.prepareStatement(sql);

            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {

                String customer = resultSet.getString("Customer");
                int price = resultSet.getInt("Price");

                if (customerBills.containsKey(customer)) {
                    customerBills.put(customer,
                            customerBills.get(customer) + price);
                } else {
                    customerBills.put(customer, price);
                }
            }

            // Print results
            System.out.println("\n===== CUSTOMER FINAL BILLS =====");

            for (Map.Entry<String, Integer> entry : customerBills.entrySet()) {
                System.out.println(entry.getKey() + " : $" + entry.getValue());
            }

            resultSet.close();
            preparedStatement.close();
            statement.close();
            connection.close();

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}