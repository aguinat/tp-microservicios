package customerservice.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import customerservice.client.ProductClient;
import customerservice.exception.CustomerNotFoundException;
import customerservice.exception.ProductServiceException;
import customerservice.mapper.CustomerMapper;
import customerservice.repository.CustomerRepository;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock CustomerRepository repository;
    @Mock CustomerMapper mapper;
    @Mock ProductClient productClient;
    @InjectMocks CustomerService service;

    @Test
    void findById_clienteInexistente_lanzaNotFound() {
        when(repository.findById(99L)).thenReturn(java.util.Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void findProducts_clienteInexistente_lanzaNotFound() {
        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(CustomerNotFoundException.class, () -> service.findProducts(99L));
    }

    @Test
    void findProducts_falloFeign_traduceAProductServiceException() {
        when(repository.existsById(1L)).thenReturn(true);
        when(productClient.getProductsByCustomer(1L)).thenThrow(mock(FeignException.class));
        assertThrows(ProductServiceException.class, () -> service.findProducts(1L));
    }
}
