package com.example.ecommerce.product;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductRepository products;
    public ProductController(ProductRepository products){this.products=products;}
    public record ProductRequest(@NotBlank @Size(max=160) String name,@NotBlank @Size(max=3000) String description,@NotNull @DecimalMin("0.01") BigDecimal price,@Min(0) int stock){}
    @GetMapping public List<Product> list(){return products.findAll();}
    @GetMapping("/{id}") public Product get(@PathVariable Long id){return products.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found"));}
    @PostMapping @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest request){return products.save(new Product(request.name(),request.description(),request.price(),request.stock()));}
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')")
    public Product update(@PathVariable Long id,@Valid @RequestBody ProductRequest request){Product p=get(id);p.update(request.name(),request.description(),request.price(),request.stock());return products.save(p);}
    @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){if(!products.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found");products.deleteById(id);}
}
