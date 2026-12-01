package customerservice.exception;

/**
 * Base de los fallos al integrarse con product-service.
 * Las subclases distinguen la causa, para poder responder con el codigo HTTP
 * adecuado en lugar de devolver siempre 503.
 */
public abstract class ProductServiceException extends RuntimeException {

    private final Long customerId;

    protected ProductServiceException(String message, Long customerId, Throwable cause) {
        super(message, cause);
        this.customerId = customerId;
    }

    public Long getCustomerId() {
        return customerId;
    }
}
