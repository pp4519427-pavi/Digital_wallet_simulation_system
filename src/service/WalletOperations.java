package service;

// Interface for wallet operations
public interface WalletOperations {

    double checkBalance(int userId);

    boolean addMoney(int userId, double amount);

}