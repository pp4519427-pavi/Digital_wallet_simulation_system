package service;

import dao.WalletDAO;

public class WalletService implements WalletOperations {

    private WalletDAO walletDAO;

    // Constructor
    public WalletService() {
        walletDAO = new WalletDAO();
    }

    // View wallet balance
    @Override 
    public double checkBalance(int userId) {

        return walletDAO.getBalance(userId);
    }

    // Add simulated money
    @Override 
    public boolean addMoney(int userId, double amount) {

        if (amount <= 0) {
            System.out.println("Amount must be greater than zero!");
            return false;
        }

        return walletDAO.addMoney(userId, amount);
    }
}

