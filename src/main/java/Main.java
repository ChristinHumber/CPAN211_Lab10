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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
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

    // Local MySQL server settings. createDatabaseIfNotExist lets the schema be
    // built on the first run rather than having to be created by hand beforehand.
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/cpan211?createDatabaseIfNotExist=true";
    private static final String DB_USER = "root";
    // TODO: set this to your local MySQL root password before running
    private static final String DB_PASSWORD = "password";

    private static final String STUDENT_NUMBER = "n01761948";

    /** The table this lab has to build, e.g. n01761948_Orders. */
    private static final String TABLE_NAME = STUDENT_NUMBER + "_Orders";

    /** The supplied script, read from the classpath so it works from Maven and from the IDE. */
    private static final String SCRIPT_NAME = "/salesScripts.sql";

    /** Table name used inside the script, swapped for TABLE_NAME before the script runs. */
    private static final String SCRIPT_TABLE = "Sales";

    public static void main(String[] args) {
        System.out.println("CPAN 211 Lab 10 - DB Connectivity");
        try {
            run();
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL driver was not found on the classpath: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Could not read " + SCRIPT_NAME + ": " + e.getMessage());
        }
    }

    /** Runs the lab from end to end. Every exception raised here is handled by main. */
    private static void run() throws ClassNotFoundException, SQLException, IOException {
        Class.forName("com.mysql.cj.jdbc.Driver");

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            System.out.println("Connected to " + DB_URL);
            rebuildTable(connection);
            printBills(totalPerCustomer(connection));
        }
    }

    /**
     * Drops any previous copy of the table, then replays the statements from
     * salesScripts.sql. Dropping first keeps the totals correct when the program
     * is run more than once.
     */
    private static void rebuildTable(Connection connection) throws SQLException, IOException {
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("DROP TABLE IF EXISTS " + TABLE_NAME);
            for (String sql : readScriptStatements()) {
                statement.executeUpdate(sql);
            }
        }
        System.out.println("Table " + TABLE_NAME + " created and populated from " + SCRIPT_NAME);
    }

    /**
     * Reads the script, strips its comments and splits it into single statements,
     * renaming the script's table to the one this lab has to create.
     */
    private static List<String> readScriptStatements() throws IOException {
        InputStream in = Main.class.getResourceAsStream(SCRIPT_NAME);
        if (in == null) {
            throw new IOException("the script is not on the classpath");
        }

        StringBuilder script = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int comment = line.indexOf("--");
                script.append(comment < 0 ? line : line.substring(0, comment)).append('\n');
            }
        }

        List<String> statements = new ArrayList<>();
        for (String part : script.toString().split(";")) {
            String sql = part.trim();
            if (!sql.isEmpty()) {
                statements.add(sql.replace(SCRIPT_TABLE, TABLE_NAME));
            }
        }
        return statements;
    }

    /**
     * Retrieves every row and adds the prices up per customer.
     * The totalling is done in Java with a Map rather than with SQL's SUM, which
     * is what keeps each customer down to a single entry.
     */
    private static Map<String, Integer> totalPerCustomer(Connection connection) throws SQLException {
        // LinkedHashMap so the customers print in the order they first appear
        Map<String, Integer> bills = new LinkedHashMap<>();

        try (Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT Customer, Product, Price FROM " + TABLE_NAME)) {
            while (rows.next()) {
                bills.merge(rows.getString("Customer"), rows.getInt("Price"), Integer::sum);
            }
        }
        return bills;
    }

    private static void printBills(Map<String, Integer> bills) {
        System.out.println();
        System.out.println("Final bills");
        System.out.println("-----------");
        for (Map.Entry<String, Integer> bill : bills.entrySet()) {
            System.out.printf("%-12s $%d%n", bill.getKey(), bill.getValue());
        }
    }
}
