import java.util.Objects;

/**
 * Virtual proxy for a supplier. The id is available immediately; all other
 * data is loaded once, on first access.
 */
public final class SupplierProxy extends Supplier {
    private final SupplierLoader loader;
    private volatile Supplier target;

    public SupplierProxy(int supplierId, SupplierLoader loader) {
        super(supplierId);
        this.loader = Objects.requireNonNull(loader, "loader must not be null");
    }

    @Override
    public String getName() {
        return target().getName();
    }

    @Override
    public String getContactInfo() {
        return target().getContactInfo();
    }

    public boolean isLoaded() {
        return target != null;
    }

    private Supplier target() {
        Supplier current = target;
        if (current == null) {
            synchronized (this) {
                current = target;
                if (current == null) {
                    current = Objects.requireNonNull(loader.load(getId()), "loader returned null");
                    if (current.getId() != getId()) {
                        throw new IllegalStateException("loader returned supplier with a different id");
                    }
                    if (current instanceof SupplierProxy) {
                        throw new IllegalStateException("loader returned another proxy");
                    }
                    target = current;
                }
            }
        }
        return current;
    }

    @Override
    public String toString() {
        return target().toString();
    }
}
