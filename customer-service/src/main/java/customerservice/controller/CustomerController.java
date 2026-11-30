package customerservice.controller;

import customerservice.dto.CustomerRequestDTO;
import customerservice.dto.CustomerResponseDTO;
import customerservice.dto.ProductDTO;
import customerservice.service.CustomerService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponseDTO create(@Valid @RequestBody CustomerRequestDTO dto) {
        return service.create(dto);
    }

    @GetMapping
    public List<CustomerResponseDTO> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CustomerResponseDTO findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public CustomerResponseDTO update(@PathVariable Long id, @Valid @RequestBody CustomerRequestDTO dto) {
        return service.update(id, dto);
    }

    // Integracion completa: customer-service -> Eureka -> Feign -> product-service
    @GetMapping("/{id}/products")
    public List<ProductDTO> findProducts(@PathVariable Long id) {
        return service.findProducts(id);
    }
}
