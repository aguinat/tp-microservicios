package customerservice.dto;

import java.math.BigDecimal;

/** Refleja el JSON que devuelve product-service (los nombres de campo tienen que coincidir). */
public record ProductDTO(Long id, Long customerId, String type, String name, BigDecimal amount) {
}
