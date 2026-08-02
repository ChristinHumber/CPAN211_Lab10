import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {

    // MySQL connection details
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/cpan211_lab10";

    private static final String DB_USER = "root";

    // Replace this with your actual MySQL password
    private static final String DB_PASSWORD = "Avengers@0512";

    // Replace this with your actual Humber student number
    private static final String STUDENT_NUMBER = "n01757249";

    private static final String TABLE_NAME =
            STUDENT_NUMBER + "_Orders";

    public static void main(String[] args) {
        runLab();
    }

    private static void runLab() {
        try {
            loadDriver();

            try (Connection connection =
                         DriverManager.getConnection(
                                 DB_URL,
                                 DB_USER,
                                 DB_PASSWORD)) {

                System.out.println("Driver loaded successfully.");
                System.out.println("Connected to MySQL successfully.");

                createAndPopulateTable(connection);

                Map<String, Integer> customerBills =
                        retrieveCustomerBills(connection);

                printCustomerBills(customerBills);
            }

        } catch (Exception exception) {
            System.out.println("Program error: "
                    + exception.getMessage());
        }
    }

    private static void loadDriver()
            throws ClassNotFoundException {

        Class.forName("com.mysql.cj.jdbc.Driver");
    }

    private static void createAndPopulateTable(
            Connection connection) throws Exception {

        String script = readSqlScript();

        script = script.replace("Sales", TABLE_NAME);

        try (Statement statement =
                     connection.createStatement()) {

            statement.executeUpdate(
                    "DROP TABLE IF EXISTS " + TABLE_NAME);

            String[] sqlStatements = script.split(";");

            for (String sql : sqlStatements) {
                String cleanSql = sql.trim();

                if (!cleanSql.isEmpty()) {
                    statement.executeUpdate(cleanSql);
                }
            }
        }

        System.out.println(
                "Table created and populated: " + TABLE_NAME);
    }

    private static String readSqlScript()
            throws Exception {

        InputStream inputStream =
                Main.class.getClassLoader()
                        .getResourceAsStream("salesScripts.sql");

        if (inputStream == null) {
            throw new IllegalArgumentException(
                    "salesScripts.sql was not found.");
        }

        try (BufferedReader reader =
                     new BufferedReader(
                             new InputStreamReader(
                                     inputStream,
                                     StandardCharsets.UTF_8))) {

            return reader.lines()
                    .filter(line ->
                            !line.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));
        }
    }

    private static Map<String, Integer>
            retrieveCustomerBills(Connection connection)
            throws Exception {

        Map<String, Integer> customerBills =
                new LinkedHashMap<>();

        String sql =
                "SELECT Customer, Product, Price FROM "
                        + TABLE_NAME;

        try (Statement statement =
                     connection.createStatement();

             ResultSet resultSet =
                     statement.executeQuery(sql)) {

            System.out.println();
            System.out.println("SALES RECORDS");
            System.out.println(
                    "------------------------------------------");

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
                        price);

                customerBills.merge(
                        customer,
                        price,
                        Integer::sum);
            }
        }

        return customerBills;
    }

    private static void printCustomerBills(
            Map<String, Integer> customerBills) {

        System.out.println();
        System.out.println("FINAL CUSTOMER BILLS");
        System.out.println(
                "--------------------------------");

        for (Map.Entry<String, Integer> entry
                : customerBills.entrySet()) {

            System.out.printf(
                    "%-20s $%d%n",
                    entry.getKey(),
                    entry.getValue());
        }
    }
}