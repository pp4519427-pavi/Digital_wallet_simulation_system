package model;

// Abstract parent class for transactions
public abstract class BaseTransaction {

    protected double amount;

    public BaseTransaction(double amount) {
        this.amount = amount;
    }

    // Abstract method
    public abstract String getTransactionDetails();

    // Normal method
    public double getAmount() {
        return amount;
    }
}