package com.example.ecommerce.cart;

import com.example.ecommerce.product.*;
import com.example.ecommerce.user.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartItemRepository cart;private final ProductRepository products;private final UserRepository users;
    public CartController(CartItemRepository cart,ProductRepository products,UserRepository users){this.cart=cart;this.products=products;this.users=users;}
    public record AddItemRequest(@NotNull Long productId,@Min(1) int quantity){}
    public record CartLine(Long productId,String name,BigDecimal unitPrice,int quantity,BigDecimal subtotal){}
    @GetMapping public List<CartLine> get(Authentication auth){Long uid=user(auth).getId();return cart.findByUserId(uid).stream().map(i->new CartLine(i.getProduct().getId(),i.getProduct().getName(),i.getProduct().getPrice(),i.getQuantity(),i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))).toList();}
    @PostMapping("/items") @ResponseStatus(HttpStatus.CREATED)
    public List<CartLine> add(@Valid @RequestBody AddItemRequest request,Authentication auth){
        User user=user(auth);Product product=products.findById(request.productId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));
        if(request.quantity()>product.getStock())throw new ResponseStatusException(HttpStatus.CONFLICT,"Requested quantity exceeds available stock");
        CartItem item=cart.findByUserIdAndProductId(user.getId(),product.getId()).orElseGet(()->new CartItem(user,product,0));item.addQuantity(request.quantity());
        if(item.getQuantity()>product.getStock())throw new ResponseStatusException(HttpStatus.CONFLICT,"Cart quantity exceeds available stock");cart.save(item);return get(auth);
    }
    @DeleteMapping("/items/{productId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long productId,Authentication auth){cart.deleteByUserIdAndProductId(user(auth).getId(),productId);}
    private User user(Authentication auth){return users.findByEmail(auth.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));}
}
