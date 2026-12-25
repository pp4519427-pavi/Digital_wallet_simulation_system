package service;

import dao.TransactionDAO;
import model.Transaction;
import java.util.List;

public class TransactionService {

    private TransactionDAO transactionDAO;

    // Constructor
    public TransactionService() {
        transactionDAO = new TransactionDAO();
    }

    // View transaction history
    public List<Transaction> getTransactionHistory(int walletId) {

        if (walletId <= 0) {
            System.out.println("Invalid wallet ID!");
            return List.of();
        }

        return transactionDAO.getTransactionHistory(walletId);
    }
}

