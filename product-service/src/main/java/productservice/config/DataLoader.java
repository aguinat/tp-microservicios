package productservice.config;

import productservice.entity.Product;
import productservice.entity.ProductType;
import productservice.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Carga productos de ejemplo (la base H2 esta en memoria y arranca vacia). */
@Component
public class DataLoader implements CommandLineRunner {

    private final ProductRepository repository;

    public DataLoader(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        // customerId 1, 2 y 3 coinciden con los clientes que carga customer-service
        repository.saveAll(List.of(
                new Product(1L, ProductType.ACCOUNT, "Caja de ahorro", new BigDecimal("152300.50")),
                new Product(1L, ProductType.CARD, "Visa Gold", new BigDecimal("500000.00")),
                new Product(2L, ProductType.LOAN, "Prestamo personal", new BigDecimal("1200000.00")),
                new Product(3L, ProductType.INVESTMENT, "Plazo fijo 30 dias", new BigDecimal("250000.00"))));
        System.out.println("=== " + repository.count() + " productos cargados ===");
    }
}
