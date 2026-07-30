import java.util.Objects;

/** Supplier domain object. */
public class Supplier {
    private final int id;
    private final String name;
    private final String contactInfo;

    public Supplier(int id, String name, String contactInfo) {
        this.id = requirePositiveId(id);
        this.name = requireText(name, "name");
        this.contactInfo = contactInfo;
    }

    /** Constructor reserved for a proxy whose remaining state is loaded later. */
    protected Supplier(int id) {
        this.id = requirePositiveId(id);
        this.name = null;
        this.contactInfo = null;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        return other instanceof Supplier && id == ((Supplier) other).getId();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Supplier{id=" + id + ", name='" + name + "', contactInfo='" + contactInfo + "'}";
    }

    protected static int requirePositiveId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("id must be positive");
        }
        return id;
    }

    protected static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}
