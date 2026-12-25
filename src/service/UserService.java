package service;

import dao.UserDAO;
import dao.LoginDAO;
import model.user;
import util.PasswordUtil;

public class UserService {

    private UserDAO userDAO;
    private LoginDAO loginDAO;

    // Constructor
    public UserService() {
        userDAO = new UserDAO();
        loginDAO = new LoginDAO();
    }

    // Register new user
    public boolean registerUser(user user) {

        if (user == null ||
            user.getFullName() == null ||
            user.getEmail() == null ||
            user.getPhone() == null ||
            user.getPasswordHash() == null) {

            return false;
        }

        if (user.getFullName().isBlank() ||
            user.getEmail().isBlank() ||
            user.getPhone().isBlank() ||
            user.getPasswordHash().isBlank()) {

            return false;
        }

        // Hash the password
        String hashedPassword =
                PasswordUtil.hashPassword(user.getPasswordHash());

        user.setPasswordHash(hashedPassword);

        // Save user and create wallet
        return userDAO.registerUser(user);
    }

    // Login existing user
    public user loginUser(String email, String password) {

        if (email == null || email.isBlank() ||
            password == null || password.isBlank()) {

            return null;
        }

        // Find user by email
        user user = loginDAO.findUserByEmail(email);

        if (user == null) {
            System.out.println("User not found!");
            return null;
        }

        // Verify password
        boolean valid = PasswordUtil.verifyPassword(
                password,
                user.getPasswordHash()
        );

        if (valid) {
            System.out.println("Login successful!");
            return user;
        }

        System.out.println("Incorrect password!");
        return null;
    }
}