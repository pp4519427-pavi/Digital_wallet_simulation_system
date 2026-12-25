package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TransferDAO {

    public boolean transferMoney(int senderId, int receiverId,
                                 double amount) {

        if (senderId <= 0 || receiverId <= 0 ||
            senderId == receiverId || amount <= 0) {
            return false;
        }

        BigDecimal transferAmount = BigDecimal.valueOf(amount);

        String findWallet =
                "SELECT wallet_id, balance FROM wallets "
              + "WHERE user_id = ? FOR UPDATE";

        String updateBalance =
                "UPDATE wallets SET balance = balance - ? "
              + "WHERE wallet_id = ? AND balance >= ?";

        String addBalance =
                "UPDATE wallets SET balance = balance + ? "
              + "WHERE wallet_id = ?";

        String insertTransaction =
                "INSERT INTO transactions "
              + "(wallet_id, related_wallet_id, transaction_type, "
              + "amount, description, status) "
              + "VALUES (?, ?, 'TRANSFER', ?, ?, 'SUCCESS')";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            connection.setAutoCommit(false);

            try {
                int senderWalletId;
                int receiverWalletId;
                BigDecimal senderBalance;

                // Find and lock sender wallet
                try (PreparedStatement statement =
                        connection.prepareStatement(findWallet)) {

                    statement.setInt(1, senderId);

                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }

                        senderWalletId = result.getInt("wallet_id");
                        senderBalance =
                                result.getBigDecimal("balance");
                    }
                }

                // Find and lock receiver wallet
                try (PreparedStatement statement =
                        connection.prepareStatement(findWallet)) {

                    statement.setInt(1, receiverId);

                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }

                        receiverWalletId = result.getInt("wallet_id");
                    }
                }

                // Check sufficient balance
                if (senderBalance.compareTo(transferAmount) < 0) {
                    connection.rollback();
                    return false;
                }

                // Deduct money from sender
                try (PreparedStatement statement =
                        connection.prepareStatement(updateBalance)) {

                    statement.setBigDecimal(1, transferAmount);
                    statement.setInt(2, senderWalletId);
                    statement.setBigDecimal(3, transferAmount);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                // Add money to receiver
                try (PreparedStatement statement =
                        connection.prepareStatement(addBalance)) {

                    statement.setBigDecimal(1, transferAmount);
                    statement.setInt(2, receiverWalletId);

                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return false;
                    }
                }

                // Record sender transaction
                try (PreparedStatement statement =
                        connection.prepareStatement(insertTransaction)) {

                    statement.setInt(1, senderWalletId);
                    statement.setInt(2, receiverWalletId);
                    statement.setBigDecimal(3, transferAmount);
                    statement.setString(4, "Money sent");

                    statement.executeUpdate();
                }

                // Record receiver transaction
                try (PreparedStatement statement =
                        connection.prepareStatement(insertTransaction)) {

                    statement.setInt(1, receiverWalletId);
                    statement.setInt(2, senderWalletId);
                    statement.setBigDecimal(3, transferAmount);
                    statement.setString(4, "Money received");

                    statement.executeUpdate();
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
            System.out.println("Money transfer failed!");
            e.printStackTrace();
            return false;
        }
    }
}

