package csd230.lab1.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity
@Table(name = "products")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "product_type", discriminatorType = DiscriminatorType.STRING)
@JsonIgnoreProperties({"carts", "orders"})
public abstract class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    @Column(nullable = false)
    private double price;

    @ManyToMany(mappedBy = "products")
    @JsonIgnore
    private Set<CartEntity> carts = new HashSet<>();
    @ManyToMany(mappedBy = "products")
    @JsonIgnore
    private Set<OrderEntity> orders = new HashSet<>();

    protected ProductEntity() {
    }

    protected ProductEntity(String name, String description, double price) {
        this.name = name;
        this.description = description;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
    @JsonIgnore
    public Set<CartEntity> getCarts() {
        return carts;
    }

    protected void setCarts(Set<CartEntity> carts) {
        this.carts = carts;
    }

    public Set<OrderEntity> getOrders() {
        return orders;
    }
}
