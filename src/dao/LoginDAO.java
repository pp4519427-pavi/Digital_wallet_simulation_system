package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.user;

public class LoginDAO {

    public user findUserByEmail(String email) {

        String sql =
                "SELECT * FROM users WHERE email = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return null;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setString(1, email);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {

                        user user = new user(
                                result.getInt("user_id"),
                                result.getString("full_name"),
                                result.getString("email"),
                                result.getString("phone"),
                                result.getString("password_hash")
                        );

                        return user;
                    }
                }
            }

        } catch (SQLException e) {

            System.out.println("Unable to find user!");
            e.printStackTrace();
        }

        return null;
    }
}