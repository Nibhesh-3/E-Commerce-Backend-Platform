package com.example.ecommerce.order;

import com.example.ecommerce.cart.*;
import com.example.ecommerce.product.*;
import com.example.ecommerce.user.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Service
class OrderService {
    private final OrderRepository orders;private final CartItemRepository cart;private final ProductRepository products;private final UserRepository users;
    OrderService(OrderRepository orders,CartItemRepository cart,ProductRepository products,UserRepository users){this.orders=orders;this.cart=cart;this.products=products;this.users=users;}
    @Transactional public CustomerOrder checkout(String email){
        User user=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));List<CartItem> items=cart.findByUserId(user.getId());
        if(items.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cart is empty");
        BigDecimal total=BigDecimal.ZERO;List<OrderItem> snapshots=new ArrayList<>();
        for(CartItem item:items){Product p=products.findById(item.getProduct().getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"Product no longer exists"));
            if(item.getQuantity()>p.getStock())throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient stock for "+p.getName());
            p.decrementStock(item.getQuantity());products.save(p);total=total.add(p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            snapshots.add(new OrderItem(p.getId(),p.getName(),item.getQuantity(),p.getPrice()));}
        CustomerOrder order=orders.save(new CustomerOrder(user,total,snapshots));cart.deleteByUserId(user.getId());return order;
    }
}

@RestController
@RequestMapping("/api/orders")
class OrderController {
    private final OrderRepository orders;private final OrderService service;private final UserRepository users;
    OrderController(OrderRepository orders,OrderService service,UserRepository users){this.orders=orders;this.service=service;this.users=users;}
    @PostMapping("/checkout") @ResponseStatus(HttpStatus.CREATED) public CustomerOrder checkout(Authentication auth){return service.checkout(auth.getName());}
    @GetMapping public List<CustomerOrder> list(Authentication auth){User user=users.findByEmail(auth.getName()).orElseThrow();return orders.findByUserIdOrderByCreatedAtDesc(user.getId());}
    @GetMapping("/{id}") public CustomerOrder get(@PathVariable Long id,Authentication auth){User user=users.findByEmail(auth.getName()).orElseThrow();return orders.findByIdAndUserId(id,user.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));}
}
