import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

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

    // TODO: Update connection details as per your MySQL local server settings
    private static final String DB_URL = "jdbc:mysql://localhost:3306/cpan211";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Dino119766!";
    
    // TODO: Set your actual student number
    private static final String STUDENT_NUMBER = "n01708732";
    
    public static Connection connectDatabase(){
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(DB_URL,DB_USER,DB_PASSWORD);
            System.out.println("Connected!");
            return conn;
        }
        catch(Exception e){
            e.printStackTrace();
            return null;
        }
    }
    
    public void executeScript(Connection conn){
        try{
            File file = new File("src/main/resources/salesScripts.sql");
            Scanner input = new Scanner(file);
            StringBuilder sql = new StringBuilder();
            while(input.hasNextLine()){
                sql.append(input.nextLine()).append("\n");
            }
            input.close();
            String[] commands = sql.toString().split(";");
            Statement stmt = conn.createStatement();
            for(String command : commands){
                command = command.trim();
                if(!command.isEmpty()){
                    stmt.execute(command);
                }
            }
            stmt.close();
        } catch(Exception e){
            e.printStackTrace();
        }
    }
    
    public void readSales(Connection conn){
        
        HashMap<String,Integer> bills = new HashMap<>();
        try{
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM n01708732_Orders");
            while(rs.next()){
                String customer = rs.getString("Customer");
                int price = rs.getInt("Price");
                bills.put(customer, bills.getOrDefault(customer,0)+price);
            }
            System.out.println("\nCustomer Bills");
            for(String customer : bills.keySet()){
                System.out.println(customer+" $"+bills.get(customer));
            }
            rs.close();
            stmt.close();
                    
        } catch(Exception e){
            e.printStackTrace();
        }
        
    }
    
    public static void main(String[] args) {
        // Implement the JDBC logic and Java collections aggregation here
        Main m = new Main();
        System.out.println("CPAN 211 Lab 10 - DB Connectivity");
        Connection conn = connectDatabase();
        try{
            if(conn != null){
                m.executeScript(conn);
                m.readSales(conn);
                conn.close();
            }
        }
        catch(Exception e){
            System.out.println("Database error: " + e.getMessage());
        }
    }
}
