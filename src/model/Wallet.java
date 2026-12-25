package model;

public class Wallet {

    private int walletId;
    private int userId;
    private double balance;

    // Constructor
    public Wallet(int walletId, int userId, double balance) {
        this.walletId = walletId;
        this.userId = userId;
        this.balance = balance;
    }

    // Getter methods
    public int getWalletId() {
        return walletId;
    }

    public int getUserId() {
        return userId;
    }

    public double getBalance() {
        return balance;
    }

    // Setter method
    public void setBalance(double balance) {
        this.balance = balance;
    }
}

