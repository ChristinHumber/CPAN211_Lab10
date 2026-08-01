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

    private static final String DB_URL = "jdbc:mysql://localhost:3306/cpan211";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Gurveer@singh12";

    private static final String STUDENT_NUMBER = "N01725494";


    public static void main(String[] args) {

        runLab();

    }


    private static void runLab() {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");


            Connection connection = DriverManager.getConnection(
                    DB_URL,
                    DB_USER,
                    DB_PASSWORD
            );


            createTable(connection);

            insertData(connection);

            printBills(connection);


            connection.close();


        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());

        }

    }



    private static void createTable(Connection connection) throws Exception {

        String sql = "DROP TABLE IF EXISTS "
                + STUDENT_NUMBER
                + "_Orders";


        Statement statement = connection.createStatement();

        statement.execute(sql);


        System.out.println("Old table removed.");

    }



    private static void insertData(Connection connection) throws Exception {


        InputStream input =
                Main.class.getClassLoader()
                        .getResourceAsStream("salesScripts.sql");


        BufferedReader reader =
                new BufferedReader(
                        new InputStreamReader(input)
                );


        StringBuilder sql = new StringBuilder();


        String line;


        while ((line = reader.readLine()) != null) {


            if (!line.trim().startsWith("--")) {

                sql.append(line);

            }

        }


        String[] queries =
                sql.toString().split(";");


        Statement statement =
                connection.createStatement();



        for (String query : queries) {


            if (!query.trim().isEmpty()) {


                query = query.replace(
                        "Sales",
                        STUDENT_NUMBER + "_Orders"
                );


                statement.execute(query);


            }

        }


        System.out.println("SQL file executed.");

    }



    private static void printBills(Connection connection) throws Exception {


        Map<String, Integer> bills = new HashMap<>();


        String sql =
                "SELECT Customer, Price FROM "
                + STUDENT_NUMBER
                + "_Orders";


        ResultSet result =
                connection.createStatement()
                        .executeQuery(sql);



        while (result.next()) {


            String customer =
                    result.getString("Customer");


            int price =
                    result.getInt("Price");



            bills.put(
                    customer,
                    bills.getOrDefault(customer, 0) + price
            );


        }



        System.out.println("\nFinal Customer Bills:");



        for (Map.Entry<String, Integer> entry : bills.entrySet()) {


            System.out.println(
                    entry.getKey()
                    + " : $"
                    + entry.getValue()
            );


        }

    }

}