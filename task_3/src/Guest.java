package task_3.src;

/**
 * Guest
 * -----
 * A simple record of whom a reservation belongs to.
 */
public class Guest {
    private final String name;
    private final String email;
    private final String phone;

    public Guest(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return name + " (" + email + ", " + phone + ")";
    }
}
