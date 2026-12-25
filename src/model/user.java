package model;

public class user {

    // User details
    private int userId;
    private String fullName;
    private String email;
    private String phone;
    private String passwordHash;

    // Constructor
    public user(int userId, String fullName, String email,
                String phone, String passwordHash) {

        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
    }
public int getUserId() {
return userId;
}

public String getFullName() {
    return fullName;
}

public void setFullName(String fullName) {
    this.fullName = fullName;
}

public String getEmail() {
    return email;
}

public String getPhone() {
    return phone;
}
public String getPasswordHash() {
    return passwordHash;
}

public void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
}
}

