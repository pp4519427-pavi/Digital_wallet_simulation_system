package model;

public class Transaction {

    private int transactionId;
    private int walletId;
    private String transactionType;
    private double amount;
    private String description;
    private String status;

    // Constructor
    public Transaction(int transactionId, int walletId,
                       String transactionType, double amount,
                       String description, String status) {

        this.transactionId = transactionId;
        this.walletId = walletId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.description = description;
        this.status = status;
    }

    // Getter methods
    public int getTransactionId() {
        return transactionId;
    }

    public int getWalletId() {
        return walletId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }
}

