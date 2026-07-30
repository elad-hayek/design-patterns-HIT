import java.math.BigDecimal;
import java.util.Objects;

/** Product domain object. Every product always references a supplier. */
public final class Product {
    private final int id;
    private final String name;
    private final String description;
    private final BigDecimal price;
    private final int quantity;
    private final Supplier supplier;

    public Product(int id, String name, String description, BigDecimal price,
                   int quantity, Supplier supplier) {
        this.id = Supplier.requirePositiveId(id);
        this.name = Supplier.requireText(name, "name");
        this.description = description;
        this.price = Objects.requireNonNull(price, "price must not be null");
        if (price.signum() < 0) {
            throw new IllegalArgumentException("price must not be negative");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must not be negative");
        }
        this.quantity = quantity;
        this.supplier = Objects.requireNonNull(supplier, "supplier must not be null");
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public Supplier getSupplier() { return supplier; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        return other instanceof Product && id == ((Product) other).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name + "', price=" + price
                + ", quantity=" + quantity + ", supplierId=" + supplier.getId() + "}";
    }
}
