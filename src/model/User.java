package model;

/**
 * Represents a user in the system (Admin, Student, or Faculty).
 */
public class User {
    private int id;
    private String username;
    private String password;
    private String role;       // "Admin", "Student", or "Faculty"
    private int refId;         // References student.id or faculty.id based on role

    public User() {}

    public User(int id, String username, String password, String role, int refId) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.refId = refId;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public int getRefId() { return refId; }
    public void setRefId(int refId) { this.refId = refId; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', role='" + role + "'}";
    }
}
