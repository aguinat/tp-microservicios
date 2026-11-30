package productservice.dto;

import productservice.entity.ProductType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record ProductRequestDTO(
        @NotNull Long customerId,
        @NotNull ProductType type,
        @NotBlank String name,
        @NotNull @PositiveOrZero BigDecimal amount) {
}
