package productservice.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id del cliente en customer-service (no hay FK: son bases distintas). */
    private Long customerId;

    @Enumerated(EnumType.STRING)
    private ProductType type;

    private String name;

    private BigDecimal amount;

    public Product() {
    }

    public Product(Long customerId, ProductType type, String name, BigDecimal amount) {
        this.customerId = customerId;
        this.type = type;
        this.name = name;
        this.amount = amount;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public ProductType getType() { return type; }
    public void setType(ProductType type) { this.type = type; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
