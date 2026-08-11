import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class Main {

    private static final String DB_URL = "jdbc:mysql://127.0.0.1:3306/cpan211_lab10";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "@Talhahasan24";

    private static final String STUDENT_NUMBER = "n01692526";

    public static void main(String[] args) {

        System.out.println("CPAN 211 Lab 10 - DB Connectivity");

        String tableName = STUDENT_NUMBER + "_Orders";

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection connection = DriverManager.getConnection(
                    DB_URL,
                    DB_USER,
                    DB_PASSWORD);

            System.out.println("Connected to the database successfully.");

            Statement statement = connection.createStatement();

            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS " + tableName + " (" +
                            "Customer VARCHAR(50)," +
                            "Product VARCHAR(50)," +
                            "Price INT)"
            );

            statement.executeUpdate("DELETE FROM " + tableName);

            statement.executeUpdate(
                    "INSERT INTO " + tableName + " VALUES" +
                            "('Washington','Dress',119)," +
                            "('Adams','Shirt',55)," +
                            "('Adams','Tie',22)," +
                            "('Washington','Blouse',75)," +
                            "('Franklin','Hat',33)," +
                            "('Livingston','Gloves',19)," +
                            "('Livingston','Pants',89)," +
                            "('Read','Dress',99)"
            );

            ResultSet rs = statement.executeQuery(
                    "SELECT * FROM " + tableName);

            Map<String, Integer> customerBills = new LinkedHashMap<>();

            System.out.println("\n===== SALES RECORDS =====");

            while (rs.next()) {

                String customer = rs.getString("Customer");
                String product = rs.getString("Product");
                int price = rs.getInt("Price");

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

            System.out.println("\n===== FINAL CUSTOMER BILLS =====");

            for (Map.Entry<String, Integer> entry : customerBills.entrySet()) {

                System.out.printf(
                        "%-15s Total Bill: $%d%n",
                        entry.getKey(),
                        entry.getValue()
                );
            }

            rs.close();
            statement.close();
            connection.close();

        } catch (Exception e) {

            System.out.println("The program could not complete the operation.");
            System.out.println("Reason: " + e.getMessage());

        }
    }
}