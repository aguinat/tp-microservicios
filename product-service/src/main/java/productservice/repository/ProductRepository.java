package productservice.repository;

import productservice.entity.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // Spring arma el SQL leyendo el nombre del metodo
    List<Product> findByCustomerId(Long customerId);
}
