/** Unchecked wrapper used when a JDBC operation fails. */
public final class InventoryDataAccessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public InventoryDataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
