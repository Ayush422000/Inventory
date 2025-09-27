package com.example.inventory.service;

import com.example.inventory.exception.BadRequestException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<Product> listAll() {
        return productRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));
    }

    public Product create(Product product) {
        if (product.getId() != null) {
            throw new BadRequestException("New product must not have an id");
        }
        if (productRepository.existsBySku(product.getSku())) {
            throw new BadRequestException("SKU already exists: " + product.getSku());
        }
        if (product.getStock() < 0) {
            throw new BadRequestException("Stock cannot be negative");
        }
        return productRepository.save(product);
    }

    public Product update(Long id, Product update) {
        Product existing = getById(id);
        if (!existing.getSku().equals(update.getSku()) && productRepository.existsBySku(update.getSku())) {
            throw new BadRequestException("SKU already exists: " + update.getSku());
        }
        existing.setSku(update.getSku());
        existing.setName(update.getName());
        existing.setDescription(update.getDescription());
        existing.setPrice(update.getPrice());
        if (update.getStock() < 0) {
            throw new BadRequestException("Stock cannot be negative");
        }
        existing.setStock(update.getStock());
        return productRepository.save(existing);
    }

    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new NotFoundException("Product not found: " + id);
        }
        productRepository.deleteById(id);
    }

    public Product increaseStock(Long id, int amount) {
        if (amount <= 0) {
            throw new BadRequestException("Increase amount must be positive");
        }
        Product product = getById(id);
        product.setStock(product.getStock() + amount);
        return productRepository.save(product);
    }

    public Product decreaseStock(Long id, int amount) {
        if (amount <= 0) {
            throw new BadRequestException("Decrease amount must be positive");
        }
        Product product = getById(id);
        int newStock = product.getStock() - amount;
        if (newStock < 0) {
            throw new BadRequestException("Insufficient stock. Current: " + product.getStock());
        }
        product.setStock(newStock);
        return productRepository.save(product);
    }
}


