package com.example.ecommerce.order;

import com.example.ecommerce.user.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="orders", indexes=@Index(name="idx_order_user_created",columnList="user_id,created_at"))
public class CustomerOrder {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="user_id") private User user;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal total;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private OrderStatus status=OrderStatus.PLACED;
    @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
    @OneToMany(cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER) @JoinColumn(name="order_id") private List<OrderItem> items=new ArrayList<>();
    protected CustomerOrder() {}
    public CustomerOrder(User user,BigDecimal total,List<OrderItem> items){this.user=user;this.total=total;this.items.addAll(items);}
    public Long getId(){return id;} public User getUser(){return user;} public BigDecimal getTotal(){return total;}
    public OrderStatus getStatus(){return status;} public Instant getCreatedAt(){return createdAt;} public List<OrderItem> getItems(){return items;}
}
