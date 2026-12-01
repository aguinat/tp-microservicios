package productservice.config;

import org.jspecify.annotations.NonNull;
import productservice.entity.Product;
import productservice.entity.ProductType;
import productservice.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final ProductRepository repository;

    public DataLoader(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String ... args) {
        // Datos de ejemplo. Los customerId 1, 2 y 3 se corresponden con los clientes
        // que carga customer-service: no hay FK entre servicios (cada uno tiene su propia base),
        // asi que la correspondencia se mantiene en forma manual.
        repository.saveAll(List.of(
                new Product(1L, ProductType.ACCOUNT, "Caja de ahorro", new BigDecimal("152300.50")),
                new Product(1L, ProductType.CARD, "Visa Gold", new BigDecimal("500000.00")),
                new Product(2L, ProductType.LOAN, "Prestamo personal", new BigDecimal("1200000.00")),
                new Product(3L, ProductType.INVESTMENT, "Plazo fijo 30 dias", new BigDecimal("250000.00"))));
        System.out.println("=== " + repository.count() + " productos cargados ===");
    }
}
