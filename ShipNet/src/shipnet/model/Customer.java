package shipnet.model;

/**
 * A person who can send or receive shipments.
 *
 * The id identifies the customer, so it is final and has no setter, and
 * equals() and hashCode() use only the id. Name, phone and address may change,
 * so they have setters that validate the new value.
 */
public class Customer implements Comparable<Customer> {

    private final int id;
    private String name;
    private String phone;
    private Address address;

    public Customer(int id, String name, String phone, Address address) {
        if (id <= 0) {
            throw new IllegalArgumentException("Customer ID must be positive.");
        }
        this.id = id;
        setName(name);
        setPhone(phone);
        setAddress(address);
    }

    public final void setName(String name) {
        this.name = Validator.requireText(name, "Customer name");
    }

    /**
     * Spaces and dashes are allowed when typing ("+355 69 123 4567") and are
     * removed before the number is checked and stored.
     */
    public final void setPhone(String phone) {
        String cleaned = Validator.requireText(phone, "Phone").replaceAll("[\\s-]", "");
        if (!cleaned.matches("\\+?[0-9]{8,15}")) {
            throw new IllegalArgumentException(
                    "Phone number must contain 8-15 digits (optionally starting with +).");
        }
        this.phone = cleaned;
    }

    public final void setAddress(Address address) {
        this.address = Validator.requireNonNull(address, "Customer address");
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public Address getAddress() {
        return address;
    }

    /** Customers sort alphabetically by name. */
    @Override
    public int compareTo(Customer other) {
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Customer)) {
            return false;
        }
        return this.id == ((Customer) obj).id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Customer #" + id + " | " + name + " | " + phone + " | " + address;
    }
}
