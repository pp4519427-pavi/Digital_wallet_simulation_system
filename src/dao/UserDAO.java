package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import model.user;

public class UserDAO {

    public boolean registerUser(user user) {

        String userSQL =
                "INSERT INTO users "
                + "(full_name, email, phone, password_hash) "
                + "VALUES (?, ?, ?, ?)";

        String walletSQL =
                "INSERT INTO wallets (user_id, balance) "
                + "VALUES (?, 0.00)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {
                int userId;

                // Step 1: Insert user
                try (PreparedStatement userStatement =
                        connection.prepareStatement(
                                userSQL, Statement.RETURN_GENERATED_KEYS)) {

                    userStatement.setString(1, user.getFullName());
                    userStatement.setString(2, user.getEmail());
                    userStatement.setString(3, user.getPhone());
                    userStatement.setString(4, user.getPasswordHash());

                    int rows = userStatement.executeUpdate();

                    if (rows == 0) {
                        connection.rollback();
                        return false;
                    }

                    // Get newly generated user ID
                    try (ResultSet keys =
                            userStatement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            connection.rollback();
                            return false;
                        }

                        userId = keys.getInt(1);
                    }
                }

                // Step 2: Create wallet for that user
                try (PreparedStatement walletStatement =
                        connection.prepareStatement(walletSQL)) {

                    walletStatement.setInt(1, userId);
                    walletStatement.executeUpdate();
                }

                // Step 3: Save both operations
                connection.commit();

                System.out.println("User registered successfully!");
                System.out.println("Wallet created successfully!");

                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {

            System.out.println("Registration failed!");
            e.printStackTrace();

            return false;
        }
    }
}