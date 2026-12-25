package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class WalletDAO {

    // Get wallet ID using user ID
public int getWalletId(int userId) {

    String sql = "SELECT wallet_id FROM wallets WHERE user_id = ?";

    try (Connection connection = DBConnection.getConnection()) {

        if (connection == null) {
            return -1;
        }

        try (PreparedStatement statement =
                connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            var result = statement.executeQuery();

            if (result.next()) {
                return result.getInt("wallet_id");
            }
        }

    } catch (SQLException e) {
        System.out.println("Unable to retrieve wallet ID!");
        e.printStackTrace();
    }

    return -1;
}

    // 1. Get wallet balance
    public double getBalance(int userId) {

        String sql = "SELECT balance FROM wallets WHERE user_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return -1;
            }

            PreparedStatement statement =
                    connection.prepareStatement(sql);

            statement.setInt(1, userId);

            var result = statement.executeQuery();

            if (result.next()) {
                return result.getDouble("balance");
            }

        } catch (SQLException e) {
            System.out.println("Unable to retrieve balance!");
            e.printStackTrace();
        }

        return -1;
    }

    // 2. Add money and record the transaction
    public boolean addMoney(int userId, double amount) {

        if (amount <= 0) {
            return false;
        }

        String updateSQL =
                "UPDATE wallets SET balance = balance + ? WHERE user_id = ?";

        String transactionSQL =
                "INSERT INTO transactions "
                + "(wallet_id, transaction_type, amount, description, status) "
                + "SELECT wallet_id, 'ADD_MONEY', ?, 'Money added to wallet', 'SUCCESS' "
                + "FROM wallets WHERE user_id = ?";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {
                // Update wallet balance
                try (PreparedStatement updateStatement =
                        connection.prepareStatement(updateSQL)) {

                    updateStatement.setBigDecimal(1, BigDecimal.valueOf(amount));
                    updateStatement.setInt(2, userId);

                    int rows = updateStatement.executeUpdate();

                    if (rows == 0) {
                        connection.rollback();
                        return false;
                    }
                }

                // Insert transaction record
                try (PreparedStatement transactionStatement =
                        connection.prepareStatement(transactionSQL)) {

                    transactionStatement.setBigDecimal(
                            1, BigDecimal.valueOf(amount));

                    transactionStatement.setInt(2, userId);

                    int rows = transactionStatement.executeUpdate();

                    if (rows == 0) {
                        connection.rollback();
                        return false;
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.out.println("Unable to add money!");
            e.printStackTrace();
            return false;
        }
    }
}