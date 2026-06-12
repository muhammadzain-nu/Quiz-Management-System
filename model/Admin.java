package model;

/**
 * Concrete subclass representing an Admin user.
 * Demonstrates: Inheritance (extends User), Method Overriding (getRole()).
 */
public class Admin extends User {

    // Admin-specific field
    private String department;

    // --- Constructors ---
    public Admin() {
        super();
    }

    public Admin(int id, String username, String password) {
        super(id, username, password, "ADMIN");
        this.department = "Administration";
    }

    public Admin(int id, String username, String password, String department) {
        super(id, username, password, "ADMIN");
        this.department = department;
    }

    // --- Method Overriding (Polymorphism) ---
    @Override
    public String getRole() {
        return "ADMIN";
    }

    // --- Admin-specific getter/setter (Encapsulation) ---
    public String getDepartment()                    { return department; }
    public void   setDepartment(String department)   { this.department = department; }

    @Override
    public String toString() {
        // Format: id|username|password|role|department
        return super.toString() + "|" + department;
    }
}
