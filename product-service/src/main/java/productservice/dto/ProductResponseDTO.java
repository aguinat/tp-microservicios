package productservice.dto;

import productservice.entity.ProductType;
import java.math.BigDecimal;

public record ProductResponseDTO(Long id, Long customerId, ProductType type, String name, BigDecimal amount) {
}
