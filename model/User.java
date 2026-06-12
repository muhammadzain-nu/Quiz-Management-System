package model;

/**
 * Abstract base class representing a system user.
 * Demonstrates: Encapsulation (private fields + getters/setters), Abstraction (abstract method)
 */
public abstract class User {

    // Encapsulated fields (private)
    private int    id;
    private String username;
    private String password;
    private String role;

    // --- Constructors ---
    public User() {}

    public User(int id, String username, String password, String role) {
        this.id       = id;
        this.username = username;
        this.password = password;
        this.role     = role;
    }

    // --- Abstract method (Abstraction) ---
    /**
     * Each concrete subclass must declare its role.
     * Demonstrates: Abstraction & Polymorphism (method overriding)
     */
    public abstract String getRole();

    // --- Getters and Setters (Encapsulation) ---
    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }

    public String getUsername()                  { return username; }
    public void   setUsername(String username)   { this.username = username; }

    public String getPassword()                  { return password; }
    public void   setPassword(String password)   { this.password = password; }

    public String getRoleField()                 { return role; }
    public void   setRoleField(String role)      { this.role = role; }

    // --- toString for file serialization ---
    @Override
    public String toString() {
        return id + "|" + username + "|" + password + "|" + getRole();
    }
}
