package customerservice.mapper;

import customerservice.dto.CustomerRequestDTO;
import customerservice.dto.CustomerResponseDTO;
import customerservice.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    CustomerResponseDTO toResponse(Customer customer);

    @Mapping(target = "id", ignore = true)   // el id lo genera la base
    Customer toEntity(CustomerRequestDTO dto);

    @Mapping(target = "id", ignore = true)
    void updateEntity(CustomerRequestDTO dto, @MappingTarget Customer customer);
}
