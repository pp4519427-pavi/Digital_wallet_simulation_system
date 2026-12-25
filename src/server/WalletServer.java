package server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import dao.WalletDAO;
import model.Transaction;
import service.TransactionService;
import java.util.List;

import dao.LoginDAO;
import model.user;

import service.UserService;
import service.WalletService;
import service.TransferService;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import java.net.InetSocketAddress;
import java.net.URLDecoder;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.math.BigDecimal;

import java.util.HashMap;
import java.util.Map;

public class WalletServer {

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        UserService userService = new UserService();
        WalletService walletService = new WalletService();

        // ==============================
        // 1. USER REGISTRATION
        // ==============================

        server.createContext("/api/register", exchange -> {

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendText(exchange, 405, "POST method required.");
                return;
            }

            try {
                Map<String, String> data = readFormData(exchange);

                String fullName = data.get("fullName");
                String email = data.get("email");
                String phone = data.get("phone");
                String password = data.get("password");

                if (isEmpty(fullName) || isEmpty(email)
                    || isEmpty(phone) || isEmpty(password)) {

                    sendText(exchange, 400, "Please fill all fields.");
                    return;
                }

                user user = new user(
                    0, fullName, email, phone, password
                );

                boolean success = userService.registerUser(user);

                if (success) {
                    sendText(exchange, 200,
                        "Registration successful!");
                } else {
                    sendText(exchange, 400,
                        "Registration failed. Email or phone may already exist.");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendText(exchange, 400, "Registration failed.");
            }
        });


        // ==============================
        // 2. USER LOGIN
        // ==============================

        server.createContext("/api/login", exchange -> {

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendText(exchange, 405, "POST method required.");
                return;
            }

            try {
                Map<String, String> data = readFormData(exchange);

                String email = data.get("email");
                String password = data.get("password");

                user user = userService.loginUser(email, password);

                if (user != null) {

                    String response = "SUCCESS|"
                        + user.getUserId() + "|"
                        + encode(user.getFullName()) + "|"
                        + encode(user.getEmail()) + "|"
                        + encode(user.getPhone());

                    sendText(exchange, 200, response);

                } else {
                    sendText(exchange, 401,
                        "Invalid email or password.");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendText(exchange, 400, "Login failed.");
            }
        });


        // ==============================
        // 3. CHECK WALLET BALANCE
        // ==============================

        server.createContext("/api/balance", exchange -> {

            try {
                Map<String, String> data =
                    readQueryData(exchange.getRequestURI().getRawQuery());

                int userId = Integer.parseInt(data.get("userId"));

                double balance = walletService.checkBalance(userId);

                if (balance < 0) {
                    sendText(exchange, 400, "Unable to get balance.");
                } else {
                    sendText(exchange, 200,
                        String.valueOf(balance));
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendText(exchange, 400, "Invalid user details.");
            }
        });


        // ==============================
        // 4. ADD MONEY
        // ==============================

        server.createContext("/api/add-money", exchange -> {

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendText(exchange, 405, "POST method required.");
                return;
            }

            try {
                Map<String, String> data = readFormData(exchange);

                int userId = Integer.parseInt(data.get("userId"));
                BigDecimal amount = new BigDecimal(data.get("amount"));

                if (amount.compareTo(BigDecimal.ZERO) <= 0
                    || amount.scale() > 2
                    || amount.precision() > 12) {

                    sendText(exchange, 400, "Invalid amount.");
                    return;
                }

                boolean success = walletService.addMoney(
                    userId, amount.doubleValue()
                );

                if (success) {
                    sendText(exchange, 200,
                        "Money added successfully!");
                } else {
                    sendText(exchange, 400,
                        "Unable to add money.");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendText(exchange, 400, "Invalid amount or user details.");
            }
        });


        // ==============================
        // 5. TRANSFER MONEY
        // ==============================

        server.createContext("/api/transfer", exchange -> {

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                sendText(exchange, 405, "POST method required.");
                return;
            }

            try {
                Map<String, String> data = readFormData(exchange);

                int senderId = Integer.parseInt(data.get("senderId"));
                String receiverEmail = data.get("receiverEmail");

                BigDecimal amount =
                    new BigDecimal(data.get("amount"));

                if (isEmpty(receiverEmail)
                    || amount.compareTo(BigDecimal.ZERO) <= 0
                    || amount.scale() > 2
                    || amount.precision() > 12) {

                    sendText(exchange, 400,
                        "Invalid transfer details.");
                    return;
                }

                LoginDAO loginDAO = new LoginDAO();

                user receiver =
                    loginDAO.findUserByEmail(receiverEmail);

                if (receiver == null) {
                    sendText(exchange, 404,
                        "Receiver account not found.");
                    return;
                }

                TransferService transferService =
                    new TransferService();

                boolean success = transferService.transferMoney(
                    senderId,
                    receiver.getUserId(),
                    amount.doubleValue()
                );

                if (success) {
                    sendText(exchange, 200,
                        "Money transferred successfully!");
                } else {
                    sendText(exchange, 400,
                        "Transfer failed. Check your balance and receiver details.");
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendText(exchange, 400,
                    "Transfer could not be completed.");
            }
        });

        // ==============================
        // 6. VIEW TRANSACTION HISTORY
        // ==============================

        server.createContext("/api/transactions", exchange -> {

            try {
                Map<String, String> data =
                    readQueryData(exchange.getRequestURI().getRawQuery());

                int userId = Integer.parseInt(data.get("userId"));

                WalletDAO walletDAO = new WalletDAO();
                int walletId = walletDAO.getWalletId(userId);

                if (walletId <= 0) {
                    sendText(exchange, 400, "Wallet not found.");
                    return;
                }

                TransactionService transactionService =
                    new TransactionService();

                List<Transaction> transactions =
                    transactionService.getTransactionHistory(walletId);

                StringBuilder response = new StringBuilder();

                for (Transaction transaction : transactions) {

                    response.append(transaction.getTransactionType())
                        .append("|")
                        .append(transaction.getAmount())
                        .append("|")
                        .append(transaction.getDescription())
                        .append("|")
                        .append(transaction.getStatus())
                        .append("\n");
                }

                sendText(exchange, 200, response.toString());

            } catch (Exception e) {
                e.printStackTrace();
                sendText(exchange, 400,
                    "Unable to retrieve transactions.");
            }
        });
        // ==============================
        // 6. SERVE FRONTEND PAGES
        // ==============================

        server.createContext("/", exchange -> {

            try {
                String frontendPath =
                    "C:/Users/pavithra/OneDrive/Desktop/DigitalWalletSystem/src/frontend";

                String requestedPath =
                    exchange.getRequestURI().getPath();

                if (requestedPath.equals("/")) {
                    requestedPath = "/index.html";
                }

                Path root = new File(frontendPath)
                    .toPath().toAbsolutePath().normalize();

                Path filePath = root.resolve(
                    requestedPath.substring(1)
                ).normalize();

                if (!filePath.startsWith(root)
                    || !Files.exists(filePath)
                    || Files.isDirectory(filePath)) {

                    sendText(exchange, 404, "Page not found.");
                    return;
                }

                String contentType =
                    Files.probeContentType(filePath);

                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                byte[] fileBytes = Files.readAllBytes(filePath);

                exchange.getResponseHeaders().set(
                    "Content-Type", contentType
                );

                exchange.sendResponseHeaders(200, fileBytes.length);

                try (OutputStream output =
                    exchange.getResponseBody()) {

                    output.write(fileBytes);
                }

            } catch (Exception e) {
                e.printStackTrace();
                sendText(exchange, 500,
                    "Unable to load page.");
            }
        });


        // ==============================
        // START SERVER
        // ==============================

        server.start();

        System.out.println("==============================");
        System.out.println("   DIGITAL WALLET SYSTEM");
        System.out.println("==============================");
        System.out.println("Server started successfully!");
        System.out.println("Open: http://localhost:8080");
    }


    // ==============================
    // READ FORM DATA
    // ==============================

    private static Map<String, String> readFormData(
        HttpExchange exchange
    ) throws IOException {

        InputStream input = exchange.getRequestBody();

        String body = new String(
            input.readAllBytes(),
            StandardCharsets.UTF_8
        );

        return readQueryData(body);
    }


    // ==============================
    // READ URL PARAMETERS
    // ==============================

    private static Map<String, String> readQueryData(String query)
        throws IOException {

        Map<String, String> data = new HashMap<>();

        if (query == null || query.isEmpty()) {
            return data;
        }

        String[] pairs = query.split("&");

        for (String pair : pairs) {

            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                parts[0], StandardCharsets.UTF_8
            );

            String value = "";

            if (parts.length > 1) {
                value = URLDecoder.decode(
                    parts[1], StandardCharsets.UTF_8
                );
            }

            data.put(key, value);
        }

        return data;
    }


    // ==============================
    // ENCODE TEXT
    // ==============================

    private static String encode(String value) {

        try {
            return java.net.URLEncoder.encode(
                value, StandardCharsets.UTF_8
            );
        } catch (Exception e) {
            return "";
        }
    }


    // ==============================
    // CHECK EMPTY VALUES
    // ==============================

    private static boolean isEmpty(String value) {

        return value == null || value.trim().isEmpty();
    }


    // ==============================
    // SEND RESPONSE
    // ==============================

    private static void sendText(
        HttpExchange exchange,
        int statusCode,
        String message
    ) throws IOException {

        byte[] response = message.getBytes(
            StandardCharsets.UTF_8
        );

        exchange.getResponseHeaders().set(
            "Content-Type", "text/plain; charset=UTF-8"
        );

        exchange.sendResponseHeaders(
            statusCode, response.length
        );

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }

}