package customerservice.config;

import customerservice.entity.Customer;
import customerservice.repository.CustomerRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Carga clientes de ejemplo (la base H2 esta en memoria y arranca vacia). */
@Component
public class DataLoader implements CommandLineRunner {

    private final CustomerRepository repository;

    public DataLoader(CustomerRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                new Customer("Ana Gomez", "27301234567", "ana.gomez@mail.com", new BigDecimal("152300.50")),
                new Customer("Bruno Diaz", "20289876543", "bruno.diaz@mail.com", new BigDecimal("8400.00")),
                new Customer("Carla Peralta", "27354112233", "carla.peralta@mail.com", BigDecimal.ZERO)));
        System.out.println("=== " + repository.count() + " clientes cargados ===");
    }
}
