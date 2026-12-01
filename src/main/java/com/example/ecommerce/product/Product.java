package com.example.ecommerce.product;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name="products", indexes=@Index(name="idx_product_name", columnList="name"))
public class Product {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, length=160) private String name;
    @Column(nullable=false, length=3000) private String description;
    @Column(nullable=false, precision=12, scale=2) private BigDecimal price;
    @Column(nullable=false) private int stock;
    @Column(nullable=false, updatable=false) private Instant createdAt=Instant.now();
    protected Product() {}
    public Product(String name,String description,BigDecimal price,int stock){this.name=name;this.description=description;this.price=price;this.stock=stock;}
    public Long getId(){return id;} public String getName(){return name;} public String getDescription(){return description;}
    public BigDecimal getPrice(){return price;} public int getStock(){return stock;} public Instant getCreatedAt(){return createdAt;}
    public void update(String name,String description,BigDecimal price,int stock){this.name=name;this.description=description;this.price=price;this.stock=stock;}
    public void decrementStock(int quantity){if(quantity>stock) throw new IllegalArgumentException("Insufficient stock"); stock-=quantity;}
}
