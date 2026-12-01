package com.example.ecommerce.cart;

import com.example.ecommerce.product.Product;
import com.example.ecommerce.user.User;
import jakarta.persistence.*;

@Entity
@Table(name="cart_items", uniqueConstraints=@UniqueConstraint(columnNames={"user_id","product_id"}), indexes=@Index(name="idx_cart_user", columnList="user_id"))
public class CartItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
    @ManyToOne(optional=false, fetch=FetchType.EAGER) @JoinColumn(name="product_id") private Product product;
    @Column(nullable=false) private int quantity;
    protected CartItem() {}
    public CartItem(User user,Product product,int quantity){this.user=user;this.product=product;this.quantity=quantity;}
    public Long getId(){return id;} public User getUser(){return user;} public Product getProduct(){return product;} public int getQuantity(){return quantity;}
    public void addQuantity(int quantity){this.quantity+=quantity;}
}
