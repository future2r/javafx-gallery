package name.ulbricht.javafx.gallery.pages.data;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.Locale;
import java.util.Random;

/// A person with JavaFX properties, used as sample row type by the table and list demos.
public class Person {

    /// The departments used by the generated sample persons.
    public static final List<String> DEPARTMENTS = List.of(
            "Development", "Design", "Marketing", "Sales", "Support", "Finance", "Human Resources");

    private static final String[] FIRST_NAMES = {
        "Emma", "Liam", "Olivia", "Noah", "Ava", "Elijah", "Sophia", "James", "Isabella", "Lucas",
        "Mia", "Mason", "Amelia", "Ethan", "Harper", "Logan", "Evelyn", "Oliver", "Abigail", "Jacob",
        "Emily", "Aiden", "Ella", "Henry", "Grace", "Leo", "Chloe", "Jack", "Lily", "Owen"};

    private static final String[] LAST_NAMES = {
        "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis", "Martinez", "Wilson",
        "Anderson", "Taylor", "Thomas", "Moore", "Jackson", "Martin", "Lee", "Thompson", "White", "Harris",
        "Clark", "Lewis", "Walker", "Hall", "Young", "King", "Wright", "Scott", "Green", "Baker"};

    private final StringProperty firstName = new SimpleStringProperty(this, "firstName");
    private final StringProperty lastName = new SimpleStringProperty(this, "lastName");
    private final StringProperty email = new SimpleStringProperty(this, "email");
    private final StringProperty department = new SimpleStringProperty(this, "department");
    private final IntegerProperty age = new SimpleIntegerProperty(this, "age");
    private final BooleanProperty active = new SimpleBooleanProperty(this, "active");

    /// Creates a person.
    ///
    /// @param firstName  first name
    /// @param lastName   last name
    /// @param email      e-mail address
    /// @param department department
    /// @param age        age in years
    /// @param active     `true` if the person is active
    public Person(final String firstName, final String lastName, final String email, final String department,
                  final int age, final boolean active) {
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setDepartment(department);
        setAge(age);
        setActive(active);
    }

    /// Creates a reproducible list of sample persons.
    ///
    /// @param count number of persons
    /// @return a new observable list
    public static ObservableList<Person> createSamples(final int count) {
        final var random = new Random(42);
        final ObservableList<Person> persons = FXCollections.observableArrayList();
        for (var i = 0; i < count; i++) {
            final var first = FIRST_NAMES[(i * 7 + random.nextInt(3)) % FIRST_NAMES.length];
            final var last = LAST_NAMES[(i * 11 + random.nextInt(5)) % LAST_NAMES.length];
            final var email = (first + "." + last).toLowerCase(Locale.ROOT) + "@example.com";
            final var department = DEPARTMENTS.get(random.nextInt(DEPARTMENTS.size()));
            persons.add(new Person(first, last, email, department,
                    20 + random.nextInt(45), random.nextInt(4) != 0));
        }
        return persons;
    }

    /// {@return the first and the last name, separated by a space}
    public String getFullName() {
        return getFirstName() + " " + getLastName();
    }

    /// Returns the initials, e.g. for an avatar.
    ///
    /// @return the first letters of first and last name; empty parts are skipped
    public String getInitials() {
        return firstLetter(getFirstName()) + firstLetter(getLastName());
    }

    private static String firstLetter(final String name) {
        return name == null || name.isEmpty() ? "" : name.substring(0, 1);
    }

    /// The first name of the person.
    ///
    /// @return the first name property
    public final StringProperty firstNameProperty() {
        return this.firstName;
    }

    public final String getFirstName() {
        return this.firstName.get();
    }

    /// Sets the first name.
    ///
    /// @param value the new first name
    public final void setFirstName(final String value) {
        this.firstName.set(value);
    }

    /// The last name of the person.
    ///
    /// @return the last name property
    public final StringProperty lastNameProperty() {
        return this.lastName;
    }

    public final String getLastName() {
        return this.lastName.get();
    }

    /// Sets the last name.
    ///
    /// @param value the new last name
    public final void setLastName(final String value) {
        this.lastName.set(value);
    }

    /// The e-mail address of the person.
    ///
    /// @return the email property
    public final StringProperty emailProperty() {
        return this.email;
    }

    public final String getEmail() {
        return this.email.get();
    }

    /// Sets the e-mail address.
    ///
    /// @param value the new e-mail address
    public final void setEmail(final String value) {
        this.email.set(value);
    }

    /// The department the person works in.
    ///
    /// @return the department property
    public final StringProperty departmentProperty() {
        return this.department;
    }

    public final String getDepartment() {
        return this.department.get();
    }

    /// Sets the department.
    ///
    /// @param value the new department
    public final void setDepartment(final String value) {
        this.department.set(value);
    }

    /// The age of the person in years.
    ///
    /// @return the age property
    public final IntegerProperty ageProperty() {
        return this.age;
    }

    public final int getAge() {
        return this.age.get();
    }

    /// Sets the age.
    ///
    /// @param value the new age
    public final void setAge(final int value) {
        this.age.set(value);
    }

    /// Whether the person is an active employee.
    ///
    /// @return the active property
    public final BooleanProperty activeProperty() {
        return this.active;
    }

    public final boolean isActive() {
        return this.active.get();
    }

    /// Sets whether the person is active.
    ///
    /// @param value whether the person is active
    public final void setActive(final boolean value) {
        this.active.set(value);
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
