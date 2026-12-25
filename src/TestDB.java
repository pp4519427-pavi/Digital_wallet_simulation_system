import dao.DBConnection;
import java.sql.Connection;

public class TestDB {

    public static void main(String[] args) {

        Connection connection = DBConnection.getConnection();

        if (connection != null) {
            System.out.println("Database connected successfully!");
            System.out.println("DBConnection class is working!");
            
            try {
                connection.close();
            } catch (Exception e) {
                e.printStackTrace();
            }

        } else {
            System.out.println("Connection unsuccessful!");
        }
    }
}

