/** Loads a supplier for a lazy {@link SupplierProxy}. */
@FunctionalInterface
public interface SupplierLoader {
    Supplier load(int supplierId);
}
