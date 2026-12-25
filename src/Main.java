import service.TransferService;
import service.WalletService;

public class Main {

    public static void main(String[] args) {

        System.out.println("==============================");
        System.out.println("    DIGITAL WALLET SYSTEM");
        System.out.println("==============================");

        TransferService transferService =
                new TransferService();

        WalletService walletService =
                new WalletService();

        // User IDs
        int senderId = 4;    // Test User
        int receiverId = 1;  // Asha

        // Display balances before transfer
        System.out.println("\nBEFORE TRANSFER");

        System.out.println("Test User: Rs. "
                + walletService.checkBalance(senderId));

        System.out.println("Asha: Rs. "
                + walletService.checkBalance(receiverId));

        // Transfer money
        System.out.println("\nTransferring Rs. 100...");

        boolean success = transferService.transferMoney(
                senderId, receiverId, 100
        );

        if (success) {
            System.out.println("Transfer successful!");
        } else {
            System.out.println("Transfer failed!");
        }

        // Display balances after transfer
        System.out.println("\nAFTER TRANSFER");

        System.out.println("Test User: Rs. "
                + walletService.checkBalance(senderId));

        System.out.println("Asha: Rs. "
                + walletService.checkBalance(receiverId));

        System.out.println("\n==============================");
    }
}