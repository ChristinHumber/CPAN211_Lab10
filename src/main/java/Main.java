import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class Main {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/cpan211_lab10";

    private static final String DB_USER = "root";

    private static final String DB_PASSWORD = "password";

    private static final String STUDENT_NUMBER = "n01727992";

    public static void main(String[] args) {

        Main app = new Main();
        app.run();
    }

    private void run() {

        String tableName = STUDENT_NUMBER + "_Orders";

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection connection =
                    DriverManager.getConnection(
                            DB_URL,
                            DB_USER,
                            DB_PASSWORD);

            createTable(connection, tableName);

            executeSqlScript(connection);

            printCustomerBills(connection, tableName);

            connection.close();

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }

    private void createTable(Connection connection,
                             String tableName) {

        try {

            String sql =
                    "CREATE TABLE IF NOT EXISTS "
                            + tableName +
                            " ("
                            + "id INT AUTO_INCREMENT PRIMARY KEY,"
                            + "customer_name VARCHAR(100),"
                            + "amount DOUBLE"
                            + ")";

            Statement statement =
                    connection.createStatement();

            statement.execute(sql);

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    private void executeSqlScript(Connection connection) {

        try {

            InputStream inputStream =
                    getClass()
                            .getClassLoader()
                            .getResourceAsStream(
                                    "salesScripts.sql");

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    inputStream));

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (!line.isEmpty()) {

                    Statement statement =
                            connection.createStatement();

                    statement.execute(line);
                }
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    private void printCustomerBills(Connection connection,
                                    String tableName) {

        try {

            String query =
                    "SELECT customer_name, amount FROM "
                            + tableName;

            Statement statement =
                    connection.createStatement();

            ResultSet resultSet =
                    statement.executeQuery(query);

            Map<String, Double> totals =
                    new HashMap<>();

            while (resultSet.next()) {

                String customer =
                        resultSet.getString(
                                "customer_name");

                double amount =
                        resultSet.getDouble(
                                "amount");

                totals.put(
                        customer,
                        totals.getOrDefault(
                                customer,
                                0.0)
                                + amount
                );
            }

            System.out.println(
                    "\nCustomer Final Bills");

            for (Map.Entry<String, Double> entry
                    : totals.entrySet()) {

                System.out.println(
                        entry.getKey()
                                + " : $"
                                + entry.getValue());
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }
}