package com.example.ecommerce.order;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="order_items")
public class OrderItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private Long productId;
    @Column(nullable=false,length=160) private String productName;
    @Column(nullable=false) private int quantity;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal unitPrice;
    protected OrderItem() {}
    public OrderItem(Long productId,String productName,int quantity,BigDecimal unitPrice){this.productId=productId;this.productName=productName;this.quantity=quantity;this.unitPrice=unitPrice;}
    public Long getId(){return id;} public Long getProductId(){return productId;} public String getProductName(){return productName;}
    public int getQuantity(){return quantity;} public BigDecimal getUnitPrice(){return unitPrice;}
}
