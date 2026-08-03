import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

// CPAN 211 Lab 10 - DB Connectivity
// Creates a student table, loads it from salesScripts.sql, then prints
// each customer's final bill using a Java Map instead of SQL SUM.
public class Main {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/cpan211?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    private static final String STUDENT_NUMBER = "n01742592";
    private static final String TABLE_NAME = STUDENT_NUMBER + "_Orders";
    private static final String SCRIPT_PATH = "src/main/resources/salesScripts.sql";

    public static void main(String[] args) {
        try (Connection conn = connect()) {
            createTable(conn);
            runScript(conn, SCRIPT_PATH);
            Map<String, Integer> bills = getFinalBills(conn);
            printBills(bills);
        } catch (Exception e) {
            System.out.println("Something went wrong: " + e.getMessage());
        }
    }

    // load the driver and connect to MySQL
    private static Connection connect() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found", e);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // create the student's table 
    private static void createTable(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DROP TABLE IF EXISTS " + TABLE_NAME);
            stmt.executeUpdate("CREATE TABLE " + TABLE_NAME + " ("
                    + "Customer VARCHAR(50), Product VARCHAR(50), Price INT)");
        }
    }

    // read salesScripts.sql and run only its INSERT statements
    private static void runScript(Connection conn, String path) throws SQLException, IOException {
        String content = Files.readString(Path.of(path));

        // drop comment lines first so they don't hide the real start of a statement
        StringBuilder noComments = new StringBuilder();
        for (String line : content.split("\n")) {
            if (!line.trim().startsWith("--")) {
                noComments.append(line).append("\n");
            }
        }

        String[] statements = noComments.toString().split(";");

        try (Statement stmt = conn.createStatement()) {
            for (String sql : statements) {
                String cleaned = sql.trim().replace("Sales", TABLE_NAME);
                if (cleaned.toUpperCase().startsWith("INSERT")) {
                    stmt.executeUpdate(cleaned);
                }
            }
        }
    }

    //  retrieve all records, and total them per customer with a Map
    private static Map<String, Integer> getFinalBills(Connection conn) throws SQLException {
        Map<String, Integer> bills = new LinkedHashMap<>();
        String query = "SELECT Customer, Price FROM " + TABLE_NAME;

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                String customer = rs.getString("Customer");
                int price = rs.getInt("Price");

                // add to the customer's running total instead of using SQL SUM
                bills.put(customer, bills.getOrDefault(customer, 0) + price);
            }
        }
        return bills;
    }

    //  print each customer once with their final bill
    private static void printBills(Map<String, Integer> bills) {
        System.out.println("Final Customer Bills:");
        for (String customer : bills.keySet()) {
            System.out.println(customer + ": $" + bills.get(customer));
        }
    }
}