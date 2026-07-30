import java.util.List;
import java.util.Optional;

/** Persistence boundary for products and suppliers. */
public interface IDAOInventory {
    List<Product> findAllProducts();
    Optional<Product> findProductById(int productId);
    List<Supplier> findAllSuppliers();
    Optional<Supplier> findSupplierById(int supplierId);
    Product saveProduct(Product product);
    Supplier saveSupplier(Supplier supplier);
    boolean deleteProduct(int productId);
    boolean deleteSupplier(int supplierId);
}
