package customerservice.service;

import customerservice.client.ProductClient;
import customerservice.dto.CustomerRequestDTO;
import customerservice.dto.CustomerResponseDTO;
import customerservice.dto.ProductDTO;
import customerservice.entity.Customer;
import customerservice.exception.CustomerNotFoundException;
import customerservice.exception.DuplicateDocumentException;
import customerservice.exception.ProductServiceIntegrationException;
import customerservice.exception.ProductServiceUnavailableException;
import customerservice.mapper.CustomerMapper;
import customerservice.repository.CustomerRepository;
import feign.FeignException;
import feign.RetryableException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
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
        return saveOrFailOnDuplicate(mapper.toEntity(dto), dto.document());
    }

    public CustomerResponseDTO update(Long id, CustomerRequestDTO dto) {
        Customer customer = getOrThrow(id);

        // Solo hay que validar si el documento cambia: el actual no colisiona consigo mismo.
        boolean cambiaDocumento = !dto.document().equals(customer.getDocument());
        if (cambiaDocumento && repository.existsByDocument(dto.document())) {
            throw new DuplicateDocumentException(dto.document());
        }

        mapper.updateEntity(dto, customer);
        return saveOrFailOnDuplicate(customer, dto.document());
    }

    public List<ProductDTO> findProducts(Long id) {
        if (!repository.existsById(id)) {   // si el cliente no existe, corta aca con 404
            throw new CustomerNotFoundException(id);
        }
        try {
            return productClient.getProductsByCustomer(id);

            // El orden importa: de la subclase mas especifica a la mas general.
        } catch (RetryableException e) {
            // No se pudo conectar con product-service, o hubo timeout.
            throw new ProductServiceUnavailableException(id, e);
        } catch (FeignException.FeignClientException e) {
            // Respondio 4xx: nuestra peticion no es valida para el.
            throw new ProductServiceIntegrationException(id, e.status(), e);
        } catch (FeignException.FeignServerException e) {
            // Respondio 5xx, o el balanceador no encontro instancias registradas.
            throw new ProductServiceUnavailableException(id, e);
        } catch (FeignException e) {
            // Cualquier otro fallo de Feign se trata como indisponibilidad.
            throw new ProductServiceUnavailableException(id, e);
        }
    }

    private Customer getOrThrow(Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }

    /**
     * Red de seguridad ante colisiones concurrentes: entre el existsByDocument y el guardado,
     * otra peticion pudo insertar ese mismo documento. saveAndFlush fuerza el INSERT o UPDATE
     * ahora, para que la violacion de la restriccion unica se capture aca y no escale a un 500.
     */
    private CustomerResponseDTO saveOrFailOnDuplicate(Customer customer, String document) {
        try {
            return mapper.toResponse(repository.saveAndFlush(customer));
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateDocumentException(document);
        }
    }
}
