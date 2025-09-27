package com.example.inventory.web.dto;

import javax.validation.constraints.Min;

public class StockUpdateRequest {
    @Min(1)
    private int amount;

    public int getAmount() {
        return amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }
}


