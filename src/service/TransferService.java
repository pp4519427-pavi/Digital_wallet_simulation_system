package service;

import dao.TransferDAO;

public class TransferService {

    private TransferDAO transferDAO;

    // Constructor
    public TransferService() {
        transferDAO = new TransferDAO();
    }

    // Transfer simulated money
    public boolean transferMoney(int senderId, int receiverId,
                                 double amount) {

        if (senderId <= 0 || receiverId <= 0) {
            System.out.println("Invalid user ID!");
            return false;
        }

        if (senderId == receiverId) {
            System.out.println("Cannot transfer money to yourself!");
            return false;
        }

        if (amount <= 0) {
            System.out.println("Amount must be greater than zero!");
            return false;
        }

        return transferDAO.transferMoney(
                senderId, receiverId, amount
        );
    }
}

