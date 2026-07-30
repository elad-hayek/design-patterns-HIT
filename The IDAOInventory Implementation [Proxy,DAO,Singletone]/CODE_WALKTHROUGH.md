# Inventory DAO: Architecture and Line-by-Line Guide

## 1. Original assignment

> You should implement the IDAOInventory for working with the inventory relational database. The tables the inventory relational database holds are products and suppliers. Every product has a supplier. Every Product object should hold a reference to a Supplier object. However, in order to save memory, the Supplier object will be created when needed only. Till then, a SupplierProxy object will take its place. You should implement the Proxy design pattern. You should define the Product and the Supplier classes accordingly.
>
> when you check the code put the build artifects in a seperate folder

The implementation turns that prompt into these concrete responsibilities:

- Relational database access: `IDAOInventory` defines operations and `DAOInventory` implements them with JDBC.
- Required tables: `schema.sql` creates `products` and `suppliers`, including their foreign-key relationship.
- Product-to-supplier object relationship: every `Product` constructor requires a non-null `Supplier` reference.
- Memory-saving lazy creation: products read from the database initially contain a small `SupplierProxy`, not a fully populated `Supplier`.
- Proxy pattern: `SupplierProxy` is usable anywhere a `Supplier` is expected and loads the real object only when supplier details are requested.
- Lazy-load bridge: `SupplierLoader` lets the proxy request the real supplier without hard-coding JDBC logic into the domain model.
- Singleton pattern: `DAOInventory` exposes one shared, thread-safe DAO instance for one configured `DataSource`.
- Verification: `InventoryModelTest` proves that reading the supplier ID does not load the supplier and that detail access loads it exactly once.
- Separate build output: compilation uses `.build-check/`; no `.class` files are written beside source files.

## 2. Main object and database relationships

```text
products.supplier_id ──foreign key──> suppliers.id
        │                                  ▲
        │ JDBC row mapping                 │ first detail request
        ▼                                  │
     Product ──holds as Supplier──> SupplierProxy ──loads──> Supplier
                                         │
                                         └── SupplierLoader callback
                                                    │
                                                    ▼
                                              DAOInventory
```

`SupplierProxy extends Supplier`, so `Product` needs only one field type: `Supplier`. This is substitution at heart of Proxy pattern. Client code does not need separate branches for real suppliers and proxies.

## 3. Runtime flows

### Reading all products

1. Client calls `DAOInventory.findAllProducts()` through `IDAOInventory`.
2. DAO queries only `products`; it does not join or load full supplier rows.
3. `mapProduct(...)` reads `supplier_id` and creates a `SupplierProxy` holding that ID and a loader callback.
4. DAO creates `Product` with proxy in its `supplier` field.
5. Client receives products while supplier details remain unloaded.

### Lazy supplier access

1. `product.getSupplier()` returns proxy through declared `Supplier` type.
2. `getId()` uses inherited ID and performs no database query.
3. First call to `getName()`, `getContactInfo()`, or `toString()` calls proxy's `target()` method.
4. Proxy invokes `SupplierLoader`, which calls back into DAO.
5. DAO queries one supplier and returns real `Supplier`.
6. Proxy stores real object in `target`; future detail calls reuse it.

### Saving a product

1. `saveProduct(...)` rejects `null`.
2. DAO first runs `UPDATE` using product ID.
3. If no existing row changed, DAO runs `INSERT`.
4. Supplier foreign-key value comes from `product.getSupplier().getId()`; this does not force a proxy load.
5. Database foreign key ensures referenced supplier exists.

## 4. Reading conventions

- Line numbers match current source files.
- Blank lines only separate logical sections and have no runtime effect.
- A line containing `{` opens a scope; `}` closes it.
- Multi-line declarations or statements are sometimes explained as one range so their combined meaning remains clear.
- Every nonblank line belongs to a table row.
- “Prompt link” explains how code supports assignment or safe implementation around it.

---

## 5. `IDAOInventory.java` — DAO contract

This interface separates application code from JDBC details. A caller depends on operations, while `DAOInventory` supplies relational implementation.

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1 | Imports `List`, used when an operation returns every row of one entity type. | Inventory database contains collections of products and suppliers. |
| 2 | Imports `Optional`, used for ID lookups that may find no database row. | Relational lookup can legitimately return no match. |
| 4 | Javadoc identifies interface as persistence boundary for both tables. | Directly describes requested `IDAOInventory` role. |
| 5 | Declares public `IDAOInventory` interface. | Direct implementation of named assignment abstraction. |
| 6 | Requires implementations to return all products. | Reads `products` table. |
| 7 | Requires product lookup by ID and makes absence explicit with `Optional`. | Reads one possible `products` row. |
| 8 | Requires implementations to return all suppliers. | Reads `suppliers` table. |
| 9 | Requires supplier lookup by ID. Proxy loader uses this operation. | Enables lazy creation of real `Supplier`. |
| 10 | Requires create-or-update persistence for a product. | Provides write access to inventory. |
| 11 | Requires create-or-update persistence for a supplier. | Provides write access to supplier table. |
| 12 | Requires product deletion and reports whether a row existed. | Completes product CRUD. |
| 13 | Requires supplier deletion and reports whether a row existed. | Completes supplier CRUD; DB foreign key protects referenced suppliers. |
| 14 | Closes interface. | Structural. |

---

## 6. `SupplierLoader.java` — lazy-loading boundary

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1 | Javadoc says interface loads real supplier for lazy proxy. `{@link ...}` creates API-documentation link. | Connects proxy placeholder to eventual `Supplier` creation. |
| 2 | Marks interface functional: exactly one abstract method, therefore usable with lambda or method reference. | Keeps proxy independent from concrete DAO while allowing lazy callback. |
| 3 | Declares public loader interface. | Small abstraction between Proxy and database layer. |
| 4 | Declares operation receiving supplier ID and returning loaded `Supplier`. | ID stored by proxy is enough to fetch real supplier when needed. |
| 5 | Closes interface. | Structural. |

---

## 7. `InventoryDataAccessException.java` — JDBC failure boundary

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1 | Javadoc defines exception as unchecked JDBC error wrapper. | DAO must report database failures without leaking raw JDBC API throughout callers. |
| 2 | Declares final runtime exception class. `final` prevents behavior-changing subclasses. | Stable error type for requested inventory DAO. |
| 3 | Declares serialization version required by Java exception serialization. | Removes compiler warning and keeps class well formed. |
| 5 | Declares constructor accepting readable message and original cause. | Preserves both DAO operation context and underlying SQL error. |
| 6 | Passes message and cause to `RuntimeException`. | Enables standard exception chaining. |
| 7 | Closes constructor. | Structural. |
| 8 | Closes class. | Structural. |

---

## 8. `schema.sql` — relational model

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1 | Starts creation of `suppliers` table. | Prompt names suppliers as one of two inventory tables. |
| 2 | Adds integer primary key `id`; every supplier has unique identity. | Proxy retains this small value before real supplier loads. |
| 3 | Adds required supplier name up to 200 characters. | Supplies core real-object detail loaded lazily. |
| 4 | Adds optional contact information up to 500 characters. | Gives `Supplier` another useful lazily loaded property. |
| 5 | Ends supplier table statement. | Structural SQL. |
| 7 | Starts creation of `products` table. | Prompt names products as other inventory table. |
| 8 | Adds integer product primary key. | Supports DAO lookup, update, and delete by identity. |
| 9 | Adds required product name. | Maps to `Product.name`. |
| 10 | Adds optional product description. | Maps to `Product.description`. |
| 11 | Adds required fixed-precision nonnegative price. | Maps to `BigDecimal price` and mirrors Java validation. |
| 12 | Adds required nonnegative inventory quantity. | Maps to `Product.quantity` and mirrors Java validation. |
| 13 | Adds required `supplier_id`. `NOT NULL` means every product must have supplier. | Direct enforcement of “Every product has a supplier.” |
| 14–15 | Names and defines foreign key from `products.supplier_id` to `suppliers.id`. | Enforces product/supplier relational connection used by proxy. |
| 16 | Ends product table statement. | Structural SQL. |

---

## 9. `Product.java` — product domain object

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1 | Imports `BigDecimal`, exact decimal type appropriate for money. | Represents database `DECIMAL` product price without floating-point rounding. |
| 2 | Imports null-check helpers. | Keeps every created product valid. |
| 4 | Javadoc states product always references supplier. | Exact object relationship required by prompt. |
| 5 | Declares final `Product`; identity/value behavior cannot be altered by subclasses. | Defines requested Product class. |
| 6 | Stores immutable product ID. | Maps `products.id`. |
| 7 | Stores immutable product name. | Maps `products.name`. |
| 8 | Stores immutable optional description. | Maps `products.description`. |
| 9 | Stores immutable exact price. | Maps `products.price`. |
| 10 | Stores immutable stock quantity. | Maps `products.quantity`. |
| 11 | Stores immutable reference typed as `Supplier`. Runtime object may be real supplier or proxy. | Directly fulfills “Every Product object should hold a reference to a Supplier object.” |
| 13–14 | Declares constructor with every product column plus supplier association. | Guarantees complete domain object construction from row. |
| 15 | Validates positive ID using shared supplier helper, then stores it. | Rejects invalid relational identity. |
| 16 | Validates non-null, nonblank name, then stores it. | Mirrors required DB name column. |
| 17 | Stores description; `null` allowed like SQL column. | Maps optional database field. |
| 18 | Rejects null price and stores valid reference. | Mirrors `NOT NULL`. |
| 19 | Checks price sign. | Begins nonnegative-value validation. |
| 20 | Throws clear error for negative price. | Mirrors database `CHECK (price >= 0)`. |
| 21 | Closes price validation. | Structural. |
| 22 | Checks whether quantity is negative. | Begins stock validation. |
| 23 | Throws clear error for negative stock. | Mirrors database `CHECK (quantity >= 0)`. |
| 24 | Closes quantity validation. | Structural. |
| 25 | Stores validated quantity. | Completes inventory state. |
| 26 | Rejects null supplier and stores reference. A `SupplierProxy` passes because it extends `Supplier`. | Enforces required relationship while supporting Proxy pattern. |
| 27 | Closes constructor. | Structural. |
| 29 | Returns product ID. | Used by lookup persistence and identity. |
| 30 | Returns product name. | Exposes product data. |
| 31 | Returns description. | Exposes product data. |
| 32 | Returns exact price. | Exposes product data. |
| 33 | Returns quantity. | Exposes inventory data. |
| 34 | Returns `Supplier` reference. Caller need not know whether it is proxy. | Proxy transparency required by prompt. |
| 36 | Marks next method as override of `Object.equals`. | Standard domain-object identity behavior. |
| 37 | Declares equality method. | Allows meaningful product comparison. |
| 38 | Returns true immediately for same object reference. | Fast and correct equality case. |
| 39 | Returns true only when other object is Product with same ID. | Models relational primary-key identity. |
| 40 | Closes equality method. | Structural. |
| 42 | Marks hash method override. | Keeps Java equality/hash contract. |
| 43 | Creates hash from ID, same field used by equality. | Supports products in hash collections. |
| 45 | Marks string conversion override. | Provides useful diagnostics. |
| 46 | Starts `toString`. | Structural. |
| 47–48 | Builds readable product summary and uses only `supplier.getId()`. ID access does not lazy-load proxy. | Diagnostics preserve memory-saving behavior. |
| 49 | Closes `toString`. | Structural. |
| 50 | Closes class. | Structural. |

---

## 10. `Supplier.java` — real supplier domain object and proxy subject

`Supplier` has two jobs in Proxy structure: it represents fully loaded supplier data, and it supplies common type/API inherited by `SupplierProxy`.

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1 | Imports `Objects` for required-value checks. | Keeps supplier and proxy inputs valid. |
| 3 | Javadoc identifies supplier domain object. | Prompt explicitly requests Supplier class. |
| 4 | Declares public, non-final `Supplier`. It must remain inheritable so `SupplierProxy` can extend it. | Makes proxy substitutable for real supplier. |
| 5 | Stores immutable supplier ID. | Maps `suppliers.id`; proxy can retain this cheaply. |
| 6 | Stores immutable supplier name. | Maps `suppliers.name`; loaded only for real object. |
| 7 | Stores immutable contact details. | Maps `suppliers.contact_info`; loaded only for real object. |
| 9 | Declares public constructor for fully populated real suppliers. | DAO uses it after querying suppliers table. |
| 10 | Validates and stores positive ID. | Maintains valid database identity. |
| 11 | Validates and stores nonblank name. | Mirrors database `NOT NULL` name. |
| 12 | Stores optional contact information. | Mirrors nullable SQL column. |
| 13 | Closes real-object constructor. | Structural. |
| 15 | Javadoc explains special constructor is reserved for proxies with deferred data. | Documents core lazy-loading design. |
| 16 | Declares protected ID-only constructor. Outside callers cannot create incomplete suppliers, but subclass proxy can. | Lets placeholder exist without allocating/loading real supplier details. |
| 17 | Validates and stores supplier ID. | Proxy needs key later used by DAO query. |
| 18 | Sets inherited name field to null because detail is not loaded. | Saves supplier detail state until needed. |
| 19 | Sets inherited contact field to null for same reason. | Supports lazy creation. |
| 20 | Closes proxy constructor. | Structural. |
| 22 | Declares ID getter. | Both real supplier and proxy expose identity. |
| 23 | Returns stored ID directly. Proxy inherits this method without loading target. | Critical memory/lazy behavior: ID lookup performs no supplier query. |
| 24 | Closes getter. | Structural. |
| 26 | Declares supplier-name getter. | Common Subject operation overridden by proxy. |
| 27 | Returns loaded real supplier name. | Exposes `suppliers.name`. |
| 28 | Closes getter. | Structural. |
| 30 | Declares contact getter. | Common Subject operation overridden by proxy. |
| 31 | Returns loaded contact details. | Exposes `suppliers.contact_info`. |
| 32 | Closes getter. | Structural. |
| 34 | Marks equality override. | Standard domain identity behavior. |
| 35 | Declares equality operation. | Allows real suppliers and proxies to compare by identity. |
| 36 | Checks same object reference. | Fast equality path. |
| 37 | Returns true for same reference. | Standard equality rule. |
| 38 | Closes identity branch. | Structural. |
| 39 | Accepts any `Supplier` subclass and compares IDs through `getId()`. | Real Supplier and SupplierProxy with same DB ID are equal without loading details. |
| 40 | Closes equality method. | Structural. |
| 42 | Marks hash-code override. | Keeps equality/hash contract. |
| 43 | Starts hash method. | Structural. |
| 44 | Derives hash only from ID. | Matches equality and avoids proxy loading. |
| 45 | Closes hash method. | Structural. |
| 47 | Marks string conversion override. | Standard diagnostic representation. |
| 48 | Starts real supplier `toString`. | Structural. |
| 49 | Returns text containing ID, name, and contact data. Proxy overrides this to load real target first. | Real supplier displays all loaded details. |
| 50 | Closes `toString`. | Structural. |
| 52 | Declares protected shared positive-ID validator. | Both Product, Supplier, and proxy constructors reuse same identity rule. |
| 53 | Checks zero or negative ID. | Relational IDs are required to be positive by domain policy. |
| 54 | Throws descriptive input error. | Fails early before bad DAO operation. |
| 55 | Closes validation branch. | Structural. |
| 56 | Returns valid ID, enabling compact validate-and-assign expressions. | Supports constructor initialization. |
| 57 | Closes ID validator. | Structural. |
| 59 | Declares shared required-text validator. | Product and Supplier both require names. |
| 60 | Rejects null and includes field name in message. | Mirrors SQL `NOT NULL`. |
| 61 | Trims only for checking and detects empty/whitespace-only values. | Prevents semantically blank required names. |
| 62 | Throws descriptive blank-field error. | Maintains valid domain objects. |
| 63 | Closes blank check. | Structural. |
| 64 | Returns original valid text without silently changing user data. | Supports constructor assignment. |
| 65 | Closes text validator. | Structural. |
| 66 | Closes class. | Structural. |

---

## 11. `SupplierProxy.java` — virtual Proxy implementation

This is a **virtual proxy**: it delays construction/loading of an expensive real object. It has same public supplier API because it extends `Supplier`.

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1 | Imports null-check helper. | Validates loader and loaded result. |
| 3 | Opens class-level Javadoc. | Documentation structure. |
| 4–5 | Explains ID is immediately available but other data loads once on first access. | Exact lazy SupplierProxy behavior requested. |
| 6 | Closes Javadoc. | Structural. |
| 7 | Declares final `SupplierProxy` extending `Supplier`. `final` preserves loading guarantees. | Implements Proxy pattern and makes proxy usable as Supplier. |
| 8 | Stores immutable `SupplierLoader` callback. | Defers real creation to data-access mechanism. |
| 9 | Stores cached real supplier as `volatile`; threads see publication after load. Initially null means unloaded. | Enables lazy creation once while remaining thread-safe. |
| 11 | Declares constructor with lightweight supplier ID and loader. | Proxy contains minimum data needed until use. |
| 12 | Calls protected `Supplier(int)` constructor, storing ID without details. | Establishes Supplier substitutability while deferring real object. |
| 13 | Rejects null loader and stores callback. | Guarantees proxy can load when detail requested. |
| 14 | Closes constructor. | Structural. |
| 16 | Marks name getter override. | Replaces normal Supplier behavior with lazy proxy behavior. |
| 17 | Starts name getter. | Structural. |
| 18 | Gets cached/loaded target, then delegates name request. | First detail access creates real Supplier; later access reuses it. |
| 19 | Closes getter. | Structural. |
| 21 | Marks contact getter override. | Proxy intercepts second supplier-detail operation. |
| 22 | Starts contact getter. | Structural. |
| 23 | Gets target and delegates contact request. | Ensures lazy load then transparent behavior. |
| 24 | Closes getter. | Structural. |
| 26 | Declares observation helper used by tests or diagnostics. | Allows verification of assignment's lazy-load claim. |
| 27 | Returns true only after cached target exists; does not cause load. | Non-invasive verification of proxy state. |
| 28 | Closes helper. | Structural. |
| 30 | Declares private method that returns cached target or loads it. | Central Proxy-pattern control point. |
| 31 | Copies volatile field to local variable, reducing repeated volatile reads. | Efficient thread-safe lazy-load idiom. |
| 32 | Checks whether target is still absent. | Fast path skips synchronization after first load. |
| 33 | Locks this proxy so only one thread performs creation. | Prevents duplicate Supplier objects/queries under concurrency. |
| 34 | Reads target again after obtaining lock. | Another thread may have loaded it while current thread waited. |
| 35 | Checks target again inside lock. | Double-checked locking condition. |
| 36 | Calls loader with inherited ID, rejects null result, and stores it in local variable. | Actual moment real Supplier is created “when needed only.” |
| 37 | Verifies loader returned expected supplier ID. | Prevents proxy from representing wrong relational row. |
| 38 | Throws clear state error on mismatched ID. | Protects Product-to-Supplier association. |
| 39 | Closes ID validation. | Structural. |
| 40 | Rejects loader result that is another proxy. | Prevents proxy chains or recursive lazy loading. |
| 41 | Throws descriptive proxy-chain error. | Keeps target a real Supplier as prompt intends. |
| 42 | Closes proxy-result validation. | Structural. |
| 43 | Publishes loaded real supplier to volatile cache. | Makes all later operations reuse same object. |
| 44 | Closes inner unloaded check. | Structural. |
| 45 | Releases synchronization lock. | Structural/thread-control boundary. |
| 46 | Closes outer unloaded check. | Structural. |
| 47 | Returns real supplier local reference. | Completes transparent delegation. |
| 48 | Closes target method. | Structural. |
| 50 | Marks string conversion override. | Proxy intercepts request needing supplier detail. |
| 51 | Starts `toString`. | Structural. |
| 52 | Loads/reuses target and delegates full textual representation. | Avoids showing null placeholder fields as if real data. |
| 53 | Closes `toString`. | Structural. |
| 54 | Closes proxy class. | Structural. |

---

## 12. `InventoryModelTest.java` — Proxy smoke test

This test needs no database driver. It isolates lazy-loading contract using a lambda loader and counts its calls.

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1 | Imports `BigDecimal` for valid product price. | Constructs realistic Product. |
| 2 | Imports thread-safe integer counter. | Measures exactly how often loader runs. |
| 4 | Javadoc identifies dependency-free smoke test and assertion-enabled run command. | Documents verification approach. |
| 5 | Declares final test class. | Verification utility only. |
| 6 | Declares executable test entry point. | Allows testing without JUnit dependency. |
| 7 | Creates counter initialized to zero. | Represents number of real Supplier loads. |
| 8 | Creates proxy with supplier ID 7 and begins lambda loader. | Models placeholder initially taking Supplier's place. |
| 9 | Increments count whenever real object is requested. | Makes lazy behavior observable. |
| 10 | Creates and returns real Supplier matching requested ID. | Simulates DAO result. |
| 11 | Closes lambda and proxy construction. | Structural. |
| 13–14 | Creates Product whose supplier reference points to proxy and whose other data is valid. | Directly tests Product/Proxy relationship from prompt. |
| 16 | Confirms Product returns exact same proxy reference. | Proves Product holds Supplier-typed placeholder. |
| 17 | Confirms supplier ID is available through Product. | Proxy identity works before real load. |
| 18 | Confirms ID access left load count at zero. | Proves lazy/memory-saving behavior. |
| 19 | Requests name and confirms delegated real value. | Triggers first needed creation. |
| 20 | Confirms exactly one load occurred. | Verifies first detail access invokes loader. |
| 21 | Requests contact info and confirms value. | Tests another delegated Supplier operation. |
| 22 | Confirms second detail access did not load again. | Proves proxy caches real Supplier. |
| 23 | Confirms proxy reports loaded state. | Verifies completed transition from placeholder to cached target. |
| 25 | Prints success message when all enabled assertions pass. | Gives visible build-check result. |
| 26 | Closes main method. | Structural. |
| 27 | Closes test class. | Structural. |

---

## 13. `DAOInventory.java` — Singleton JDBC DAO

`DAOInventory` combines two design responsibilities:

- **DAO:** all SQL, JDBC resources, and row-to-object mapping stay behind `IDAOInventory`.
- **Singleton:** one configured object is shared through `initialize(...)` and `getInstance()`.

### Lines 1–45: imports and Singleton lifecycle

| Line(s) | What code does | Prompt link |
|---|---|---|
| 1 | Imports JDBC `Connection`, one session with relational database. | Core requested DB access. |
| 2 | Imports parameterized SQL statement type. | Enables safe product/supplier queries and writes. |
| 3 | Imports result cursor used to read query rows. | Converts relational rows into domain objects. |
| 4 | Imports checked JDBC failure type. | Allows DAO to catch database errors. |
| 5 | Imports mutable array-backed list. | Accumulates rows from all-record queries. |
| 6 | Imports collection utility used to make result lists unmodifiable. | Prevents callers mutating DAO result container accidentally. |
| 7 | Imports `List` interface exposed through DAO API. | Represents multiple products or suppliers. |
| 8 | Imports `Objects` validation helpers. | Rejects invalid DAO configuration/input. |
| 9 | Imports `Optional` for possibly absent single-row lookups. | Represents “not found” without null. |
| 10 | Imports JDBC `DataSource`, database-independent connection provider. | Lets IDAOInventory work with any JDBC relational DB/driver. |
| 12 | Javadoc identifies class as thread-safe Singleton JDBC implementation. | Folder/assignment patterns include Singleton and DAO. |
| 13 | Declares final class implementing `IDAOInventory`. | Supplies concrete requested inventory persistence implementation. |
| 14 | Holds sole static DAO reference. `volatile` makes thread reads/writes visible and supports double-checked locking. | Singleton instance storage. |
| 15 | Stores immutable connection provider for configured relational DB. | All DAO calls target same inventory data source. |
| 17 | Declares private constructor so callers cannot freely create DAO instances. | Enforces Singleton. |
| 18 | Rejects null data source, then stores it. | Singleton must always be capable of getting DB connections. |
| 19 | Closes constructor. | Structural. |
| 21 | Javadoc explains one-time initialization and repeated-call identity rule. | Documents Singleton lifecycle. |
| 22 | Declares static initialization/access method taking DB configuration. | Establishes sole IDAOInventory instance. |
| 23 | Rejects null data source before any Singleton logic. | Prevents unusable instance. |
| 24 | Copies volatile instance to local variable for efficient checks. | Thread-safe lazy Singleton idiom. |
| 25 | Checks whether Singleton is not initialized. | Creation happens only when first needed. |
| 26 | Locks class object so only one thread creates instance. | Prevents multiple DAO singletons. |
| 27 | Reads instance again after lock acquisition. | Another thread may have initialized it while current thread waited. |
| 28 | Rechecks absence inside lock. | Double-checked locking. |
| 29 | Calls private constructor with data source. | Creates sole configured JDBC DAO. |
| 30 | Publishes newly created DAO to volatile static field. | Completes Singleton initialization. |
| 31 | Closes inner null check. | Structural. |
| 32 | Releases class lock. | Structural/thread-control boundary. |
| 33 | If instance already exists, checks whether caller supplied different DataSource object. | Prevents silently changing DB behind Singleton. |
| 34 | Throws clear error when reconfiguration is attempted. | Preserves stable inventory database identity. |
| 35 | Closes reconfiguration branch. | Structural. |
| 36 | Returns initialized existing/new instance. | Gives caller `DAOInventory` implementing IDAOInventory. |
| 37 | Closes initialization method. | Structural. |
| 39 | Declares standard no-argument Singleton getter. | Allows shared access after configuration. |
| 40 | Copies volatile instance to local variable. | Efficient safe read. |
| 41 | Checks whether initialization was skipped. | Avoids null DAO use. |
| 42 | Throws actionable lifecycle error naming required call. | Makes missing DB setup clear. |
| 43 | Closes initialization check. | Structural. |
| 44 | Returns sole DAO instance. | Singleton access guarantee. |
| 45 | Closes getter. | Structural. |

### Lines 47–103: relational reads

| Line(s) | What code does | Prompt link |
|---|---|---|
| 47 | Marks method as `IDAOInventory` implementation. | Compiler verifies DAO contract. |
| 48 | Declares operation returning all products. | Reads requested products table. |
| 49 | Defines explicit-column query ordered by product ID. It deliberately does not join suppliers. | Avoids creating full Supplier objects while loading products. |
| 50 | Creates list that will collect mapped Product objects. | One object per relational row. |
| 51 | Opens try-with-resources and gets DB connection. | Starts safe JDBC operation. |
| 52 | Creates prepared statement from query. | Keeps SQL execution encapsulated in DAO. |
| 53 | Executes query and registers result set for automatic closing. | Retrieves products rows. |
| 54 | Advances through every row and maps each to Product. | Each mapped product receives SupplierProxy, not real Supplier. |
| 55 | Returns read-only view of completed products list. | Delivers inventory objects without exposing internal collector. |
| 56 | Catches any SQL failure from connection, statement, result, or mapping. | Centralizes DB error behavior. |
| 57 | Wraps JDBC error with operation context and throws it. | Caller sees useful IDAOInventory failure. |
| 58 | Closes catch block. | Structural. |
| 59 | Closes all-products method; resources close automatically first. | Safe JDBC resource lifecycle. |
| 61 | Marks next method as interface implementation. | DAO contract. |
| 62 | Declares one-product lookup by ID. | Reads requested products table selectively. |
| 63 | Validates positive product ID. | Rejects invalid relational identity before query. |
| 64 | Defines parameterized query for one product row. | `?` placeholder avoids concatenating input into SQL. |
| 65 | Opens connection under try-with-resources. | Ensures connection closes. |
| 66 | Creates prepared statement under same resource scope. | Ensures statement closes. |
| 67 | Binds requested product ID to first placeholder. | Selects correct row safely. |
| 68 | Executes query in nested resource scope. | Ensures result cursor closes before statement/connection. |
| 69 | If row exists, maps Product into `Optional`; otherwise returns empty `Optional`. | Cleanly represents found/not-found result. |
| 70 | Closes result-set scope. | Resource lifecycle. |
| 71 | Catches JDBC failures. | DAO error handling. |
| 72 | Wraps error with requested product ID. | Gives precise operation context. |
| 73 | Closes catch block. | Structural. |
| 74 | Closes product lookup. | Structural. |
| 76 | Marks all-suppliers method as interface implementation. | DAO contract. |
| 77 | Declares operation returning every fully loaded Supplier. | Direct supplier-table access, separate from product proxy creation. |
| 78 | Defines supplier query with explicit columns and deterministic ID order. | Reads real supplier data. |
| 79 | Creates mutable result collector. | Holds mapped Supplier objects. |
| 80 | Gets connection in automatic resource scope. | Safe DB access. |
| 81 | Creates prepared statement. | Encapsulated SQL execution. |
| 82 | Executes query and manages result set automatically. | Retrieves supplier rows. |
| 83 | Iterates rows and creates real Supplier for each. | This operation intentionally requests full suppliers. |
| 84 | Returns unmodifiable supplier list. | Protects result container. |
| 85 | Catches SQL failure. | DAO error handling. |
| 86 | Wraps failure with all-suppliers operation name. | Useful caller diagnostics. |
| 87 | Closes catch block. | Structural. |
| 88 | Closes all-suppliers method. | Structural. |
| 90 | Marks supplier-by-ID method as interface implementation. | DAO contract and proxy loading path. |
| 91 | Declares possible supplier lookup by ID. | Required operation for lazy real Supplier creation. |
| 92 | Validates supplier ID. | Prevents invalid query. |
| 93 | Defines parameterized one-supplier query. | Loads real supplier details only when asked. |
| 94 | Opens managed connection. | Safe JDBC access. |
| 95 | Creates managed prepared statement. | Safe SQL execution. |
| 96 | Binds supplier ID. | Selects supplier referenced by product/proxy. |
| 97 | Executes query in nested result-set scope. | Retrieves zero or one row. |
| 98 | Maps existing row to real Supplier, otherwise returns empty. | Provides lazy loader with concrete target or absence. |
| 99 | Closes result-set scope. | Resource lifecycle. |
| 100 | Catches JDBC failures. | DAO error handling. |
| 101 | Wraps error with supplier ID. | Precise lazy-load failure diagnostics. |
| 102 | Closes catch block. | Structural. |
| 103 | Closes supplier lookup. | Structural. |

### Lines 105–173: relational writes and deletes

| Line(s) | What code does | Prompt link |
|---|---|---|
| 105 | Marks save-product method as interface implementation. | DAO contract. |
| 106 | Declares create-or-update operation returning saved Product. | Writes requested products table. |
| 107 | Rejects null product. | Prevents meaningless JDBC work. |
| 108 | Defines parameterized update for every mutable product column, selected by ID. | Persists Product state and supplier relationship. |
| 109 | Defines parameterized insert including supplied product ID. | Creates product when no existing row matches. |
| 110 | Opens DB connection in automatic resource scope. | Ensures safe write-resource cleanup. |
| 111 | Attempts update and stores number of affected rows. | Implements update half of save/upsert behavior. |
| 112 | If update changed no row, runs insert. | Implements create half of save behavior. |
| 113 | Returns original immutable Product after successful persistence. | Convenient DAO API result. |
| 114 | Catches SQL errors such as foreign-key violation or connection failure. | Database enforces every product has valid supplier. |
| 115 | Wraps failure with product ID. | Precise write diagnostics. |
| 116 | Closes catch block. | Structural. |
| 117 | Closes save-product method. | Structural. |
| 119 | Declares private shared product-statement binder/executor; may pass SQL errors to caller. | Avoids duplicate update/insert binding logic. |
| 120 | Creates prepared statement and manages its closure. | Safe JDBC write. |
| 121 | Binds product name to parameter 1. | Maps `Product.name` to SQL. |
| 122 | Binds optional description to parameter 2. | Maps `Product.description`; JDBC handles null. |
| 123 | Binds exact decimal price to parameter 3. | Maps Product price without precision loss. |
| 124 | Binds quantity to parameter 4. | Maps inventory stock. |
| 125 | Binds supplier ID to parameter 5. Calling `getId()` on proxy does not load real Supplier. | Persists foreign key while preserving prompt's lazy-memory benefit. |
| 126 | Binds product ID to parameter 6. | Used as update predicate or inserted primary key. |
| 127 | Executes statement and returns affected-row count. | Lets caller decide whether insert is needed. |
| 128 | Closes statement scope. | Automatic resource cleanup. |
| 129 | Closes helper method. | Structural. |
| 131 | Marks save-supplier method as interface implementation. | DAO contract. |
| 132 | Declares create-or-update supplier operation. | Writes requested suppliers table. |
| 133 | Rejects null supplier. | Avoids invalid JDBC operation. |
| 134 | Defines parameterized supplier update selected by ID. | Persists real supplier details. |
| 135 | Defines supplier insert including supplied ID. | Creates missing supplier row. |
| 136 | Opens managed DB connection. | Safe resource lifecycle. |
| 137 | Attempts supplier update and records changed-row count. | Update half of save behavior. |
| 138 | Inserts when update found no row. | Create half of save behavior. |
| 139 | Returns saved supplier object. | Convenient DAO result. |
| 140 | Catches JDBC errors. | Handles DB failures uniformly. |
| 141 | Wraps failure with supplier ID. | Precise persistence diagnostics. |
| 142 | Closes catch block. | Structural. |
| 143 | Closes save-supplier method. | Structural. |
| 145 | Declares private supplier-statement binder/executor. | Shares insert/update parameter logic. |
| 146 | Creates managed prepared statement. | Safe parameterized SQL. |
| 147 | Binds supplier name. If argument is proxy, this detail access first loads real target. | Only real supplier details can be persisted. |
| 148 | Binds optional contact information. | Maps Supplier to relational column. |
| 149 | Binds supplier ID. | Update predicate or inserted primary key. |
| 150 | Executes statement and returns affected rows. | Supports save decision. |
| 151 | Closes statement scope. | Resource cleanup. |
| 152 | Closes helper method. | Structural. |
| 154 | Marks product-delete method as interface implementation. | DAO contract. |
| 155 | Declares product deletion by ID. | Completes CRUD for products. |
| 156 | Delegates generic deletion with product SQL and entity label. | Removes product row while sharing JDBC code. |
| 157 | Closes product-delete method. | Structural. |
| 159 | Marks supplier-delete method as interface implementation. | DAO contract. |
| 160 | Declares supplier deletion by ID. | Completes CRUD for suppliers. |
| 161 | Delegates generic deletion with supplier SQL and label. Database may reject deletion while products reference it. | Preserves “every product has supplier” via foreign key. |
| 162 | Closes supplier-delete method. | Structural. |
| 164 | Declares private generic delete helper. | Removes duplicate JDBC deletion logic. |
| 165 | Validates positive entity ID. | Rejects invalid relational key. |
| 166 | Opens managed DB connection. | Safe resource handling. |
| 167 | Creates managed prepared delete statement. | Safe SQL execution. |
| 168 | Binds entity ID. | Selects exact row without SQL concatenation. |
| 169 | Executes deletion and returns true when at least one row changed. | Reports whether target existed. |
| 170 | Catches JDBC failure. | Handles connection/constraint errors. |
| 171 | Wraps error with entity label and ID. | Gives precise delete diagnostics. |
| 172 | Closes catch block. | Structural. |
| 173 | Closes delete helper. | Structural. |

### Lines 175–199: object mapping, lazy loading, validation, and errors

| Line(s) | What code does | Prompt link |
|---|---|---|
| 175 | Declares row-to-Product mapper; JDBC errors pass to enclosing DAO method. | Converts relational products into required domain objects. |
| 176 | Reads only supplier foreign-key ID from current product row. | Keeps supplier representation lightweight initially. |
| 177 | Creates `SupplierProxy` with ID and method reference to this DAO's loader. Variable remains typed `Supplier`. | Central line implementing assignment's Proxy requirement. |
| 178–180 | Reads remaining product columns and constructs Product with proxy supplier reference. | Every Product holds Supplier reference, but real Supplier is deferred. |
| 181 | Closes mapper. | Structural. |
| 183 | Declares private loader compatible with `SupplierLoader`. | Bridges proxy to DAO without putting SQL inside proxy. |
| 184 | Calls supplier lookup and begins fallback for missing row. | Real Supplier created only when proxy requests it. |
| 185 | Throws data-access exception if product references nonexistent supplier. | Protects required Product/Supplier invariant even if DB data is corrupt. |
| 186 | Closes loader. | Structural. |
| 188 | Declares stateless row-to-Supplier mapper. | Creates real Supplier objects from suppliers table. |
| 189 | Reads supplier ID, name, contact info and calls full Supplier constructor. | This is actual real-object creation used after lazy request. |
| 190 | Closes supplier mapper. | Structural. |
| 192 | Declares local ID-validation adapter. | Gives DAO methods consistent validation entry. |
| 193 | Delegates to shared positive-ID rule. | Same identity invariant across domain and DAO. |
| 194 | Closes validation helper. | Structural. |
| 196 | Declares SQL-exception wrapper helper. | Centralizes JDBC-to-domain exception conversion. |
| 197 | Creates `InventoryDataAccessException` with operation text and original SQL cause. | Hides JDBC checked exceptions behind IDAOInventory boundary while retaining evidence. |
| 198 | Closes failure helper. | Structural. |
| 199 | Closes DAO class. | Structural. |

---

## 14. `README.md` — use and build instructions

`README.md` is documentation rather than executable code, but it is included for completeness because it was generated with implementation.

| Line(s) | What text does | Prompt link |
|---|---|---|
| 1 | Names project Inventory DAO. | Identifies assignment deliverable. |
| 3–4 | Summarizes Java/JDBC implementation and DAO, Proxy, Singleton patterns for both tables. | Maps solution to requested architecture. |
| 6 | Opens usage section. | Helps caller configure implementation. |
| 8 | Tells user to create relational tables from `schema.sql`. | Database prerequisite. |
| 9 | Introduces one-time DataSource initialization. | Singleton configuration prerequisite. |
| 11–13 | Shows Java call assigning initialized `DAOInventory` to `IDAOInventory` reference. | Demonstrates programming to DAO interface. |
| 15–16 | Explains product queries return `SupplierProxy`. | Documents lazy placeholder behavior. |
| 17–18 | Explains ID access is query-free while detail access performs one cached lazy query. | Direct explanation of memory-saving prompt requirement. |
| 20 | Opens build and smoke-test section. | Addresses requested code checking. |
| 22 | States generated classes stay outside source folder. | Directly addresses separate build-artifacts instruction. |
| 24–27 | Gives PowerShell compile and assertion-enabled test commands using `.build-check`. | Reproducible isolated verification. |

## 15. Pattern roles summarized

### DAO pattern

- Contract: `IDAOInventory`
- Concrete DAO: `DAOInventory`
- Data source: JDBC `DataSource` and relational tables
- Transfer/domain objects: `Product` and `Supplier`
- Benefit: callers never manage SQL, `Connection`, `PreparedStatement`, or `ResultSet`.

### Proxy pattern

- Subject/real type: `Supplier`
- Proxy: `SupplierProxy`
- Deferred creation mechanism: `SupplierLoader`
- Client holding subject: `Product`
- Real-object creator: `DAOInventory.loadSupplier(...)`
- Benefit: reading many products allocates only small proxies; full supplier details are queried and retained only for accessed suppliers.

### Singleton pattern

- Singleton class: `DAOInventory`
- Sole instance field: `private static volatile DAOInventory instance`
- Controlled creation: private constructor plus `initialize(DataSource)`
- Shared access: `getInstance()`
- Thread safety: volatile field, class lock, and double-checked locking.

## 16. Requirement traceability

| Prompt requirement | Implementation evidence |
|---|---|
| Implement `IDAOInventory` | `IDAOInventory.java` contract and `DAOInventory implements IDAOInventory`. |
| Work with relational database | JDBC `DataSource`, parameterized SQL, try-with-resources, row mappers. |
| Hold products and suppliers tables | `schema.sql`; DAO CRUD for both entity types. |
| Every product has supplier | SQL `supplier_id NOT NULL` foreign key; Product constructor rejects null supplier. |
| Product holds Supplier reference | `private final Supplier supplier`; `getSupplier()`. |
| Supplier created only when needed | Product row mapping creates only `SupplierProxy`; real Supplier query waits for detail getter. |
| SupplierProxy takes Supplier's place | `SupplierProxy extends Supplier`; Product field remains `Supplier`. |
| Implement Proxy pattern | Proxy overrides detail operations, delegates to cached lazy target, and validates target identity. |
| Define Product and Supplier | Immutable validated domain classes map database columns. |
| Separate build artifacts | `javac -d .build-check *.java`; source root contains no `.class` output. |

## 17. Verification result

Compilation and smoke test were run with:

```powershell
javac -Xlint:all -d .build-check *.java
java -ea -cp .build-check InventoryModelTest
```

Observed result:

```text
Inventory model tests passed
```

Compiler emitted no warnings. Eight `.class` files were generated under `.build-check/`, and zero `.class` files were generated in source directory.
