import util.PasswordUtil;

public class TestPassword {

    public static void main(String[] args) {

        String password = "Wallet@123";

        // Generate password hash
        String hashedPassword =
                PasswordUtil.hashPassword(password);

        System.out.println("Password hashed successfully!");

        // Verify correct password
        boolean correct =
                PasswordUtil.verifyPassword(
                        "Wallet@123", hashedPassword);

        System.out.println("Correct password: " + correct);

        // Verify incorrect password
        boolean incorrect =
                PasswordUtil.verifyPassword(
                        "Wrong@123", hashedPassword);

        System.out.println("Wrong password: " + incorrect);
    }
}