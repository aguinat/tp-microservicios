package productservice.controller;

import productservice.dto.ProductRequestDTO;
import productservice.dto.ProductResponseDTO;
import productservice.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponseDTO create(@Valid @RequestBody ProductRequestDTO dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<ProductResponseDTO> findAll() {
        return service.findAll();
    }

    // Este es el endpoint que consume Feign desde customer-service
    @GetMapping("/customer/{customerId}")
    public List<ProductResponseDTO> findByCustomer(@PathVariable Long customerId) {
        return service.findByCustomerId(customerId);
    }
}
