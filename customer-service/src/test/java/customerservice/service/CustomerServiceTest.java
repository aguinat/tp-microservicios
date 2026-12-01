package customerservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import customerservice.client.ProductClient;
import customerservice.dto.CustomerRequestDTO;
import customerservice.entity.Customer;
import customerservice.exception.CustomerNotFoundException;
import customerservice.exception.DuplicateDocumentException;
import customerservice.exception.ProductServiceIntegrationException;
import customerservice.exception.ProductServiceUnavailableException;
import customerservice.mapper.CustomerMapper;
import customerservice.repository.CustomerRepository;
import feign.FeignException;
import feign.RetryableException;
import java.math.BigDecimal;
import java.util.Optional;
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

    private Customer cliente(Long id, String documento) {
        Customer c = new Customer("Ana Gomez", documento, "ana@mail.com", new BigDecimal("1000"));
        c.setId(id);
        return c;
    }

    private CustomerRequestDTO request(String documento) {
        return new CustomerRequestDTO("Ana Gomez", documento, "ana@mail.com", new BigDecimal("1000"));
    }

    // --- Cliente inexistente ---

    @Test
    void findById_clienteInexistente_lanzaNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void findProducts_clienteInexistente_lanzaNotFound() {
        when(repository.existsById(99L)).thenReturn(false);
        assertThrows(CustomerNotFoundException.class, () -> service.findProducts(99L));
        verify(productClient, never()).getProductsByCustomer(any());
    }

    // --- Distincion de los errores de Feign ---

    @Test
    void findProducts_sinConexion_traduceAIndisponible() {
        when(repository.existsById(1L)).thenReturn(true);
        when(productClient.getProductsByCustomer(1L)).thenThrow(mock(RetryableException.class));

        assertThrows(ProductServiceUnavailableException.class, () -> service.findProducts(1L));
    }

    @Test
    void findProducts_errorDelServicioRemoto_traduceAIndisponible() {
        when(repository.existsById(1L)).thenReturn(true);
        when(productClient.getProductsByCustomer(1L)).thenThrow(mock(FeignException.InternalServerError.class));

        assertThrows(ProductServiceUnavailableException.class, () -> service.findProducts(1L));
    }

    @Test
    void findProducts_peticionRechazada_traduceAErrorDeIntegracion() {
        FeignException.NotFound remoto = mock(FeignException.NotFound.class);
        when(remoto.status()).thenReturn(404);
        when(repository.existsById(1L)).thenReturn(true);
        when(productClient.getProductsByCustomer(1L)).thenThrow(remoto);

        ProductServiceIntegrationException ex = assertThrows(
                ProductServiceIntegrationException.class, () -> service.findProducts(1L));
        assertEquals(404, ex.getRemoteStatus());
    }

    // --- Documento duplicado ---

    @Test
    void create_documentoExistente_lanzaDuplicado() {
        when(repository.existsByDocument("20111222333")).thenReturn(true);

        assertThrows(DuplicateDocumentException.class, () -> service.create(request("20111222333")));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void update_documentoDeOtroCliente_lanzaDuplicado() {
        when(repository.findById(1L)).thenReturn(Optional.of(cliente(1L, "20111222333")));
        when(repository.existsByDocument("27999888777")).thenReturn(true);

        assertThrows(DuplicateDocumentException.class, () -> service.update(1L, request("27999888777")));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void update_mismoDocumento_noLoTomaComoDuplicado() {
        Customer existente = cliente(1L, "20111222333");
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.saveAndFlush(existente)).thenReturn(existente);

        service.update(1L, request("20111222333"));

        // Si el documento no cambia, preguntar si ya existe daria un falso positivo.
        verify(repository, never()).existsByDocument(any());
        verify(repository).saveAndFlush(existente);
    }
}
