import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * CPAN 211 Lab 10 - DB Connectivity
 *
 * Creates and populates N01677963_Orders, then calculates each customer's
 * final bill with a Java Map instead of SQL SUM.
 */
public class Main {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/cpan211_lab10?createDatabaseIfNotExist=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";
    private static final String STUDENT_NUMBER = "N01677963";

    public static void main(String[] args) {
        runLab();
    }

    private static void runLab() {
        String tableName = STUDENT_NUMBER + "_Orders";

        try {
            validateStudentNumber();
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
                executeSalesScript(connection, tableName);
                Map<String, Integer> customerBills = retrieveCustomerBills(connection, tableName);
                printCustomerBills(customerBills);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC driver could not be loaded: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database operation failed: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Could not read salesScripts.sql: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Configuration error: " + e.getMessage());
        }
    }

    private static void validateStudentNumber() {
        if (!STUDENT_NUMBER.matches("[nN]\\d{8}")) {
            throw new IllegalArgumentException("Set STUDENT_NUMBER to your Humber student number.");
        }
    }

    private static void executeSalesScript(Connection connection, String tableName)
            throws IOException, SQLException {
        String script = readSalesScript()
                .replaceAll("(?i)CREATE\\s+TABLE\\s+Sales", "CREATE TABLE " + tableName)
                .replaceAll("(?i)INSERT\\s+INTO\\s+Sales", "INSERT INTO " + tableName);

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("DROP TABLE IF EXISTS " + tableName);

            for (String sql : script.split(";")) {
                String command = sql.replaceAll("(?m)^\\s*--.*$", "").trim();
                if (!command.isEmpty()) {
                    statement.execute(command);
                }
            }
        }
    }

    private static String readSalesScript() throws IOException {
        try (InputStream input = Main.class.getResourceAsStream("/salesScripts.sql")) {
            if (input == null) {
                throw new IOException("Resource not found.");
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining(System.lineSeparator()));
            }
        }
    }

    private static Map<String, Integer> retrieveCustomerBills(
            Connection connection, String tableName) throws SQLException {
        Map<String, Integer> customerBills = new LinkedHashMap<>();
        String query = "SELECT Customer, Price FROM " + tableName;

        try (Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(query)) {
            while (results.next()) {
                String customer = results.getString("Customer");
                int price = results.getInt("Price");
                customerBills.merge(customer, price, Integer::sum);
            }
        }

        return customerBills;
    }

    private static void printCustomerBills(Map<String, Integer> customerBills) {
        System.out.println("Customer Final Bills");
        System.out.println("--------------------");
        customerBills.forEach((customer, total) ->
                System.out.printf("%-15s $%d%n", customer, total));
    }
}
