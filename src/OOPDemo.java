import model.BaseTransaction;
import model.WalletTransaction;
import service.WalletOperations;
import service.WalletService;

public class OOPDemo {

    public static void main(String[] args) {

        // Interface implementation
        WalletOperations wallet = new WalletService();

        // Runtime polymorphism
        BaseTransaction transaction =
                new WalletTransaction(500, "ADD MONEY");

        System.out.println("Wallet OOP Demonstration");
        System.out.println("------------------------");
        System.out.println("Current Balance: Rs. " + wallet.checkBalance(4));

        System.out.println("Transaction: "
                + transaction.getTransactionDetails());

        System.out.println("Amount: Rs. "
                + transaction.getAmount());

        System.out.println("Interface implementation: Successful");
    }
}