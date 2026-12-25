import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestConnection {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/digital_wallet";
        String username = "root";
        String password = "Pavithra2007";

        try {
            Connection connection = DriverManager.getConnection(
                url, username, password
            );

            System.out.println("Database connected successfully!");
            System.out.println("Digital Wallet System is ready!");

            connection.close();

        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}

