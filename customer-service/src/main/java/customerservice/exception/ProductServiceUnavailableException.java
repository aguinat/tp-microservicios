package customerservice.exception;

/**
 * product-service no esta disponible: no se pudo conectar, hubo timeout, Eureka no
 * tiene instancias registradas, o el servicio respondio con un error 5xx propio.
 * Es un fallo transitorio, asi que reintentar mas tarde puede funcionar.
 * Se traduce a 503 Service Unavailable.
 */
public class ProductServiceUnavailableException extends ProductServiceException {

    public ProductServiceUnavailableException(Long customerId, Throwable cause) {
        super("product-service no esta disponible para consultar los productos del cliente " + customerId,
                customerId, cause);
    }
}
