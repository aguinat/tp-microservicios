package productservice.mapper;

import productservice.dto.ProductRequestDTO;
import productservice.dto.ProductResponseDTO;
import productservice.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductResponseDTO toResponse(Product product);

    @Mapping(target = "id", ignore = true)   // el id lo genera la base
    Product toEntity(ProductRequestDTO dto);
}
