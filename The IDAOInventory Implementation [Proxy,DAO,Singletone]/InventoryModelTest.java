import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

/** Dependency-free smoke tests. Run with: java -ea InventoryModelTest */
public final class InventoryModelTest {
    public static void main(String[] args) {
        AtomicInteger loads = new AtomicInteger();
        SupplierProxy proxy = new SupplierProxy(7, id -> {
            loads.incrementAndGet();
            return new Supplier(id, "Acme", "orders@acme.test");
        });

        Product product = new Product(1, "Widget", "Test product",
                new BigDecimal("12.50"), 4, proxy);

        assert product.getSupplier() == proxy;
        assert product.getSupplier().getId() == 7;
        assert loads.get() == 0 : "reading supplier id must not load supplier";
        assert "Acme".equals(product.getSupplier().getName());
        assert loads.get() == 1;
        assert "orders@acme.test".equals(product.getSupplier().getContactInfo());
        assert loads.get() == 1 : "supplier must only load once";
        assert proxy.isLoaded();

        System.out.println("Inventory model tests passed");
    }
}
