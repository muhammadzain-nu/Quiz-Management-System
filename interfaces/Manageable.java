package interfaces;

/**
 * Interface that defines the CRUD contract for any manageable entity.
 * Demonstrates: Abstraction & Polymorphism (implemented by manager classes).
 *
 * Manager classes (UserManager, QuestionManager, ResultManager) will implement this interface.
 */
public interface Manageable {

    /** Add / create a new entity */
    void add();

    /** Update an existing entity */
    void update();

    /** Delete an entity by identifier */
    void delete();

    /** Display / list all entities */
    void viewAll();
}
