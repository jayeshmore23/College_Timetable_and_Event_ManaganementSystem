package model;

/**
 * Represents a student entity.
 */
public class Student {
    private int id;
    private String name;
    private String className;  // e.g., "CS-A", "CS-B", "IT-A"
    private String email;
    private String phone;

    public Student() {}

    public Student(int id, String name, String className, String email, String phone) {
        this.id = id;
        this.name = name;
        this.className = className;
        this.email = email;
        this.phone = phone;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return name + " (" + className + ")";
    }
}
