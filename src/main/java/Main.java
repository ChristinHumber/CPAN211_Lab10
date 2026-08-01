import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class Main {

    // MySQL database connection information
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/cpan211_lab10";

    private static final String DB_USER = "root";

    private static final String DB_PASSWORD = "N01440923!";

    private static final String STUDENT_NUMBER = "n01440923";

    public static void main(String[] args) {
        runLab();
    }

    private static void runLab() {
        String tableName = STUDENT_NUMBER + "_Orders";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            try (Connection connection = DriverManager.getConnection(
                    DB_URL, DB_USER, DB_PASSWORD)) {

                createAndPopulateTable(connection, tableName);

                Map<String, Integer> customerBills =
                        calculateCustomerBills(connection, tableName);

                printCustomerBills(customerBills);
            }

        } catch (ClassNotFoundException e) {
            System.out.println("MySQL driver could not be loaded.");
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Could not read salesScripts.sql.");
        }
    }

    private static void createAndPopulateTable(
            Connection connection, String tableName)
            throws SQLException, IOException {

        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(
                    "DROP TABLE IF EXISTS " + tableName
            );
        }

        String script = readSqlScript();

        script = script.replace("Sales", tableName);

        StringBuilder cleanedScript = new StringBuilder();

        for (String line : script.split("\\R")) {
            if (!line.trim().startsWith("--")) {
                cleanedScript.append(line).append("\n");
            }
        }

        String[] sqlStatements = cleanedScript.toString().split(";");

        try (Statement statement = connection.createStatement()) {
            for (String sql : sqlStatements) {
                if (!sql.trim().isEmpty()) {
                    statement.execute(sql.trim());
                }
            }
        }

        System.out.println(
                "Table created successfully: " + tableName
        );
    }

    private static String readSqlScript() throws IOException {
        try (InputStream inputStream =
                     Main.class.getClassLoader()
                             .getResourceAsStream("salesScripts.sql")) {

            if (inputStream == null) {
                throw new IOException("salesScripts.sql was not found.");
            }

            return new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }

    private static Map<String, Integer> calculateCustomerBills(
            Connection connection, String tableName)
            throws SQLException {

        Map<String, Integer> customerBills =
                new LinkedHashMap<>();

        String sql =
                "SELECT Customer, Product, Price FROM " + tableName;

        try (PreparedStatement preparedStatement =
                     connection.prepareStatement(sql);

             ResultSet resultSet =
                     preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                String customer =
                        resultSet.getString("Customer");

                int price =
                        resultSet.getInt("Price");

                customerBills.merge(
                        customer,
                        price,
                        Integer::sum
                );
            }
        }

        return customerBills;
    }

    private static void printCustomerBills(
            Map<String, Integer> customerBills) {

        System.out.println("\nCustomer Final Bills");
        System.out.println("--------------------");

        for (Map.Entry<String, Integer> entry
                : customerBills.entrySet()) {

            System.out.println(
                    entry.getKey() + ": $" + entry.getValue()
            );
        }
    }
}