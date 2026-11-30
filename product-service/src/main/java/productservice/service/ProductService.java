package productservice.service;

import productservice.dto.ProductRequestDTO;
import productservice.dto.ProductResponseDTO;
import productservice.mapper.ProductMapper;
import productservice.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductService(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public ProductResponseDTO create(ProductRequestDTO dto) {
        return mapper.toResponse(repository.save(mapper.toEntity(dto)));
    }

    public List<ProductResponseDTO> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    /** Lista vacia si el cliente no tiene productos. */
    public List<ProductResponseDTO> findByCustomerId(Long customerId) {
        return repository.findByCustomerId(customerId).stream().map(mapper::toResponse).toList();
    }
}
