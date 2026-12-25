package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Transaction;

public class TransactionDAO {

    public List<Transaction> getTransactionHistory(int walletId) {

        List<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT * FROM transactions "
                   + "WHERE wallet_id = ? "
                   + "ORDER BY transaction_date DESC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return transactions;
            }

            try (PreparedStatement statement =
                    connection.prepareStatement(sql)) {

                statement.setInt(1, walletId);

                try (ResultSet result = statement.executeQuery()) {

                    while (result.next()) {

                        Transaction transaction = new Transaction(
                            result.getInt("transaction_id"),
                            result.getInt("wallet_id"),
                            result.getString("transaction_type"),
                            result.getDouble("amount"),
                            result.getString("description"),
                            result.getString("status")
                        );

                        transactions.add(transaction);
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Unable to retrieve transactions!");
            e.printStackTrace();
        }

        return transactions;
    }
}

