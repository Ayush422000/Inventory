package com.example.inventory.web;

import com.example.inventory.InventoryApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = InventoryApplication.class)
@AutoConfigureMockMvc
public class ProductControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listProducts_ok() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    void createAndUpdate_ok() throws Exception {
        String json = "{\"sku\":\"SKU-NEW\",\"name\":\"New\",\"description\":\"Desc\",\"price\":9.99,\"stock\":3}";
        String location = mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader("Location");

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("SKU-NEW"));

        String updateJson = "{\"sku\":\"SKU-NEW\",\"name\":\"Updated\",\"description\":\"D\",\"price\":19.99,\"stock\":5}";
        mockMvc.perform(put(location).contentType(MediaType.APPLICATION_JSON).content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    void stockEndpoints_validation() throws Exception {
        mockMvc.perform(post("/api/products/1/increase").contentType(MediaType.APPLICATION_JSON).content("{\"amount\":1}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/products/1/decrease").contentType(MediaType.APPLICATION_JSON).content("{\"amount\":9999}"))
                .andExpect(status().isBadRequest());
    }
}


