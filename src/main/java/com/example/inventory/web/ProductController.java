package com.example.inventory.web;

import com.example.inventory.model.Product;
import com.example.inventory.service.ProductService;
import com.example.inventory.web.dto.ProductRequest;
import com.example.inventory.web.dto.StockUpdateRequest;
import javax.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> list() {
        return productService.listAll();
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) {
        return productService.getById(id);
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest request) {
        Product toCreate = new Product();
        toCreate.setSku(request.getSku());
        toCreate.setName(request.getName());
        toCreate.setDescription(request.getDescription());
        toCreate.setPrice(request.getPrice());
        toCreate.setStock(request.getStock());
        Product created = productService.create(toCreate);
        return ResponseEntity.created(URI.create("/api/products/" + created.getId())).body(created);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        Product update = new Product();
        update.setSku(request.getSku());
        update.setName(request.getName());
        update.setDescription(request.getDescription());
        update.setPrice(request.getPrice());
        update.setStock(request.getStock());
        return productService.update(id, update);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }

    @PostMapping("/{id}/increase")
    public Product increase(@PathVariable Long id, @Valid @RequestBody StockUpdateRequest request) {
        return productService.increaseStock(id, request.getAmount());
    }

    @PostMapping("/{id}/decrease")
    public Product decrease(@PathVariable Long id, @Valid @RequestBody StockUpdateRequest request) {
        return productService.decreaseStock(id, request.getAmount());
    }
}


