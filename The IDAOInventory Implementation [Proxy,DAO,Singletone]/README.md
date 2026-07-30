# Inventory DAO

Java/JDBC implementation of DAO, virtual Proxy, and Singleton patterns for
`products` and `suppliers`.

## Use

1. Create tables using `schema.sql`.
2. Supply any JDBC `DataSource` and initialize once:

```java
IDAOInventory inventory = DAOInventory.initialize(dataSource);
```

Products returned by `findAllProducts()` and `findProductById(...)` contain a
`SupplierProxy`. Calling `getSupplier().getId()` does not query the database.
Calling supplier data methods such as `getName()` performs one lazy query and
caches the resulting `Supplier`.

## Build and smoke test

Keep generated classes outside source folder:

```powershell
javac -d .build-check *.java
java -ea -cp .build-check InventoryModelTest
```
