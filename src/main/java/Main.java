import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class Main {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/cpan211_lab10";

    private static final String DB_USER = "root";

    private static final String DB_PASSWORD = "MYPASSWORD";

    private static final String STUDENT_NUMBER = "n01676484";

    public static void main(String[] args) {
        System.out.println("CPAN 211 Lab 10 - DB Connectivity");
        runProgram();
    }

    private static void runProgram() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("MySQL driver loaded successfully.");

            try (Connection connection = DriverManager.getConnection(
                    DB_URL,
                    DB_USER,
                    DB_PASSWORD
            )) {
                System.out.println("Connected to the database.");

                createAndPopulateTable(connection);
                displayOrdersAndBills(connection);
            }

        } catch (ClassNotFoundException e) {
            System.out.println("MySQL driver could not be loaded.");
            System.out.println("Error: " + e.getMessage());

        } catch (SQLException e) {
            System.out.println("A database error occurred.");
            System.out.println("Error: " + e.getMessage());

        } catch (IOException e) {
            System.out.println("The SQL file could not be read.");
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void createAndPopulateTable(Connection connection)
            throws IOException, SQLException {

        String tableName = STUDENT_NUMBER + "_Orders";

        String sqlScript = readSqlScript();

        sqlScript = sqlScript.replaceAll(
                "(?i)\\bSales\\b",
                tableName
        );

        try (Statement statement = connection.createStatement()) {

            statement.executeUpdate(
                    "DROP TABLE IF EXISTS " + tableName
            );

            String[] sqlStatements = sqlScript.split(";");

            for (String sql : sqlStatements) {
                String cleanedSql = removeComments(sql).trim();

                if (!cleanedSql.isEmpty()) {
                    statement.executeUpdate(cleanedSql);
                }
            }
        }

        System.out.println(
                "Table " + tableName + " was created and populated."
        );
    }

    private static String readSqlScript() throws IOException {
        try (InputStream inputStream =
                     Main.class.getClassLoader()
                             .getResourceAsStream("salesScripts.sql")) {

            if (inputStream == null) {
                throw new IOException(
                        "salesScripts.sql was not found."
                );
            }

            return new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }
    }

    private static String removeComments(String sql) {
        return sql.replaceAll("(?m)--.*$", "");
    }

    private static void displayOrdersAndBills(Connection connection)
            throws SQLException {

        String tableName = STUDENT_NUMBER + "_Orders";

        String query =
                "SELECT Customer, Product, Price FROM " + tableName;

        Map<String, Integer> customerBills = new HashMap<>();

        try (
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery(query)
        ) {
            System.out.println();
            System.out.println("All Orders");
            System.out.println("----------------------------------------");
            System.out.printf(
                    "%-15s %-15s %s%n",
                    "Customer",
                    "Product",
                    "Price"
            );
            System.out.println("----------------------------------------");

            while (resultSet.next()) {
                String customer =
                        resultSet.getString("Customer");

                String product =
                        resultSet.getString("Product");

                int price =
                        resultSet.getInt("Price");

                System.out.printf(
                        "%-15s %-15s $%d%n",
                        customer,
                        product,
                        price
                );

                customerBills.put(
                        customer,
                        customerBills.getOrDefault(customer, 0) + price
                );
            }
        }

        System.out.println();
        System.out.println("Final Customer Bills");
        System.out.println("----------------------------");
        System.out.printf(
                "%-15s %s%n",
                "Customer",
                "Final Bill"
        );
        System.out.println("----------------------------");

        for (Map.Entry<String, Integer> entry
                : customerBills.entrySet()) {

            System.out.printf(
                    "%-15s $%d%n",
                    entry.getKey(),
                    entry.getValue()
            );
        }
    }
}