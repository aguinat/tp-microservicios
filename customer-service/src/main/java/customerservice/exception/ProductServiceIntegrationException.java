package customerservice.exception;

/**
 * product-service respondio con un error 4xx: la peticion que le enviamos no es
 * valida para el (path equivocado, parametro mal formado, contrato desactualizado).
 * No es indisponibilidad sino un defecto de integracion, asi que reintentar no sirve.
 * Se traduce a 502 Bad Gateway: el error no es del cliente que nos llamo.
 */
public class ProductServiceIntegrationException extends ProductServiceException {

    private final int remoteStatus;

    public ProductServiceIntegrationException(Long customerId, int remoteStatus, Throwable cause) {
        super("product-service rechazo la consulta de productos del cliente " + customerId
                + " con estado " + remoteStatus, customerId, cause);
        this.remoteStatus = remoteStatus;
    }

    public int getRemoteStatus() {
        return remoteStatus;
    }
}
