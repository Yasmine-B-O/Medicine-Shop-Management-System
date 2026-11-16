package model;
import java.util.Objects;

public class User {
    private Integer appuserId;
    private String userRole;     // "Admin" | "Pharmacist"
    private String name;
    private String dob;
    private String mobileNumber;
    private String email;
    private String username;
    private String password;
    private String address;

    public User(){}

    public User(String userRole, String name, String dob, String mobileNumber,
                String email, String username, String password, String address) {
        this.userRole = userRole;
        this.name = name;
        this.dob = dob;
        this.mobileNumber = mobileNumber;
        this.email = email;
        this.username = username;
        this.password = password;
        this.address = address;
    }

    public Integer getAppuserId() { return appuserId; }
    public void setAppuserId(Integer appuserId) { this.appuserId = appuserId; }

    public String getUserRole() { return userRole; }
    public void setUserRole(String userRole) { this.userRole = userRole; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public String toString() {
        return "User{username='" + username + "', role='" + userRole + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return Objects.equals(username, user.username);
    }

    @Override
    public int hashCode() { return Objects.hash(username); }
}


