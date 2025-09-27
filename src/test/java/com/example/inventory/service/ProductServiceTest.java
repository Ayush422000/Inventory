package com.example.inventory.service;

import com.example.inventory.exception.BadRequestException;
import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ProductServiceTest {

    private ProductRepository repository;
    private ProductService service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(ProductRepository.class);
        service = new ProductService(repository);
    }

    @Test
    void increaseStock_ok() {
        Product p = new Product();
        p.setId(1L);
        p.setSku("S1");
        p.setName("N");
        p.setPrice(new BigDecimal("1.00"));
        p.setStock(5);
        when(repository.findById(1L)).thenReturn(Optional.of(p));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        Product updated = service.increaseStock(1L, 3);
        assertEquals(8, updated.getStock());
    }

    @Test
    void decreaseStock_insufficient_throws() {
        Product p = new Product();
        p.setId(1L);
        p.setSku("S1");
        p.setName("N");
        p.setPrice(new BigDecimal("1.00"));
        p.setStock(2);
        when(repository.findById(1L)).thenReturn(Optional.of(p));

        assertThrows(BadRequestException.class, () -> service.decreaseStock(1L, 3));
    }
}


