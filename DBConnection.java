import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() {
        Connection con = null;
        try {
            String url = "jdbc:mysql://localhost:3306/management_system";
            String user = "root";
            String password = "Prabodh_1527";

            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, password);

            if(con != null) {
                System.out.println("Successfully connected to the database!");
            }
        } catch (Exception e) {
            System.out.println("Connection Failed! Error: " + e.getMessage());
            e.printStackTrace();
        }
        return con;
    }
}