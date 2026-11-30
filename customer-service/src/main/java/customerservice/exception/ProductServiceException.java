package customerservice.exception;

public class ProductServiceException extends RuntimeException {

    public ProductServiceException(Long customerId, Throwable cause) {
        super("No se pudieron obtener los productos del cliente " + customerId, cause);
    }
}
