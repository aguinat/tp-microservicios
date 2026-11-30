package customerservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record CustomerRequestDTO(
        @NotBlank String name,
        @NotBlank String document,
        @NotBlank @Email String email,
        @NotNull @PositiveOrZero BigDecimal balance) {
}
