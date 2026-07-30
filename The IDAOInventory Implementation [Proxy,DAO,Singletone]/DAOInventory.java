import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javax.sql.DataSource;

/** Thread-safe singleton JDBC implementation of {@link IDAOInventory}. */
public final class DAOInventory implements IDAOInventory {
    private static volatile DAOInventory instance;
    private final DataSource dataSource;

    private DAOInventory(DataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource must not be null");
    }

    /** Initializes the singleton once. Repeated calls must use the same DataSource object. */
    public static DAOInventory initialize(DataSource dataSource) {
        Objects.requireNonNull(dataSource, "dataSource must not be null");
        DAOInventory current = instance;
        if (current == null) {
            synchronized (DAOInventory.class) {
                current = instance;
                if (current == null) {
                    current = new DAOInventory(dataSource);
                    instance = current;
                }
            }
        } else if (current.dataSource != dataSource) {
            throw new IllegalStateException("DAOInventory is already initialized with another DataSource");
        }
        return current;
    }

    public static DAOInventory getInstance() {
        DAOInventory current = instance;
        if (current == null) {
            throw new IllegalStateException("Call DAOInventory.initialize(dataSource) first");
        }
        return current;
    }

    @Override
    public List<Product> findAllProducts() {
        String sql = "SELECT id, name, description, price, quantity, supplier_id FROM products ORDER BY id";
        List<Product> products = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) products.add(mapProduct(rows));
            return Collections.unmodifiableList(products);
        } catch (SQLException error) {
            throw failure("find all products", error);
        }
    }

    @Override
    public Optional<Product> findProductById(int productId) {
        requireId(productId);
        String sql = "SELECT id, name, description, price, quantity, supplier_id FROM products WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(mapProduct(rows)) : Optional.empty();
            }
        } catch (SQLException error) {
            throw failure("find product " + productId, error);
        }
    }

    @Override
    public List<Supplier> findAllSuppliers() {
        String sql = "SELECT id, name, contact_info FROM suppliers ORDER BY id";
        List<Supplier> suppliers = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) suppliers.add(mapSupplier(rows));
            return Collections.unmodifiableList(suppliers);
        } catch (SQLException error) {
            throw failure("find all suppliers", error);
        }
    }

    @Override
    public Optional<Supplier> findSupplierById(int supplierId) {
        requireId(supplierId);
        String sql = "SELECT id, name, contact_info FROM suppliers WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, supplierId);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(mapSupplier(rows)) : Optional.empty();
            }
        } catch (SQLException error) {
            throw failure("find supplier " + supplierId, error);
        }
    }

    @Override
    public Product saveProduct(Product product) {
        Objects.requireNonNull(product, "product must not be null");
        String update = "UPDATE products SET name=?, description=?, price=?, quantity=?, supplier_id=? WHERE id=?";
        String insert = "INSERT INTO products (name, description, price, quantity, supplier_id, id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = dataSource.getConnection()) {
            int changed = writeProduct(connection, update, product);
            if (changed == 0) writeProduct(connection, insert, product);
            return product;
        } catch (SQLException error) {
            throw failure("save product " + product.getId(), error);
        }
    }

    private int writeProduct(Connection connection, String sql, Product product) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getName());
            statement.setString(2, product.getDescription());
            statement.setBigDecimal(3, product.getPrice());
            statement.setInt(4, product.getQuantity());
            statement.setInt(5, product.getSupplier().getId());
            statement.setInt(6, product.getId());
            return statement.executeUpdate();
        }
    }

    @Override
    public Supplier saveSupplier(Supplier supplier) {
        Objects.requireNonNull(supplier, "supplier must not be null");
        String update = "UPDATE suppliers SET name=?, contact_info=? WHERE id=?";
        String insert = "INSERT INTO suppliers (name, contact_info, id) VALUES (?, ?, ?)";
        try (Connection connection = dataSource.getConnection()) {
            int changed = writeSupplier(connection, update, supplier);
            if (changed == 0) writeSupplier(connection, insert, supplier);
            return supplier;
        } catch (SQLException error) {
            throw failure("save supplier " + supplier.getId(), error);
        }
    }

    private int writeSupplier(Connection connection, String sql, Supplier supplier) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, supplier.getName());
            statement.setString(2, supplier.getContactInfo());
            statement.setInt(3, supplier.getId());
            return statement.executeUpdate();
        }
    }

    @Override
    public boolean deleteProduct(int productId) {
        return delete("DELETE FROM products WHERE id = ?", productId, "product");
    }

    @Override
    public boolean deleteSupplier(int supplierId) {
        return delete("DELETE FROM suppliers WHERE id = ?", supplierId, "supplier");
    }

    private boolean delete(String sql, int id, String entity) {
        requireId(id);
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException error) {
            throw failure("delete " + entity + " " + id, error);
        }
    }

    private Product mapProduct(ResultSet rows) throws SQLException {
        int supplierId = rows.getInt("supplier_id");
        Supplier proxy = new SupplierProxy(supplierId, this::loadSupplier);
        return new Product(rows.getInt("id"), rows.getString("name"),
                rows.getString("description"), rows.getBigDecimal("price"),
                rows.getInt("quantity"), proxy);
    }

    private Supplier loadSupplier(int supplierId) {
        return findSupplierById(supplierId).orElseThrow(() ->
                new InventoryDataAccessException("Supplier " + supplierId + " does not exist", null));
    }

    private static Supplier mapSupplier(ResultSet rows) throws SQLException {
        return new Supplier(rows.getInt("id"), rows.getString("name"), rows.getString("contact_info"));
    }

    private static void requireId(int id) {
        Supplier.requirePositiveId(id);
    }

    private static InventoryDataAccessException failure(String operation, SQLException error) {
        return new InventoryDataAccessException("Could not " + operation, error);
    }
}
