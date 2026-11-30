package customerservice.client;

import customerservice.dto.ProductDTO;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * name = nombre logico registrado en Eureka. NO agregar "url": anularia el descubrimiento.
 * El path tiene que coincidir con el endpoint real de product-service.
 */
@FeignClient(name = "product-service")
public interface ProductClient {

    @GetMapping("/products/customer/{customerId}")
    List<ProductDTO> getProductsByCustomer(@PathVariable("customerId") Long customerId);
}
