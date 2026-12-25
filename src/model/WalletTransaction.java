package model;

// Child class extending BaseTransaction
public class WalletTransaction extends BaseTransaction {

    private String transactionType;

    public WalletTransaction(double amount, String transactionType) {
        super(amount);
        this.transactionType = transactionType;
    }

    // Overriding the parent class method
    @Override
    public String getTransactionDetails() {
        return transactionType + " : Rs. " + amount;
    }
}