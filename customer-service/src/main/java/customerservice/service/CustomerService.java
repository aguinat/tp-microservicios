package customerservice.service;

import customerservice.client.ProductClient;
import customerservice.dto.CustomerRequestDTO;
import customerservice.dto.CustomerResponseDTO;
import customerservice.dto.ProductDTO;
import customerservice.entity.Customer;
import customerservice.exception.CustomerNotFoundException;
import customerservice.exception.DuplicateDocumentException;
import customerservice.exception.ProductServiceException;
import customerservice.mapper.CustomerMapper;
import customerservice.repository.CustomerRepository;
import feign.FeignException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerMapper mapper;
    private final ProductClient productClient;

    public CustomerService(CustomerRepository repository, CustomerMapper mapper, ProductClient productClient) {
        this.repository = repository;
        this.mapper = mapper;
        this.productClient = productClient;
    }

    public List<CustomerResponseDTO> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    public CustomerResponseDTO findById(Long id) {
        return mapper.toResponse(getOrThrow(id));
    }

    public CustomerResponseDTO create(CustomerRequestDTO dto) {
        if (repository.existsByDocument(dto.document())) {
            throw new DuplicateDocumentException(dto.document());
        }
        return mapper.toResponse(repository.save(mapper.toEntity(dto)));
    }

    public CustomerResponseDTO update(Long id, CustomerRequestDTO dto) {
        Customer customer = getOrThrow(id);
        mapper.updateEntity(dto, customer);
        return mapper.toResponse(repository.save(customer));
    }

    public List<ProductDTO> findProducts(Long id) {
        if (!repository.existsById(id)) {   // si el cliente no existe, corta aca con 404
            throw new CustomerNotFoundException(id);
        }
        try {
            return productClient.getProductsByCustomer(id);
        } catch (FeignException e) {
            throw new ProductServiceException(id, e);
        }
    }

    private Customer getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }
}
