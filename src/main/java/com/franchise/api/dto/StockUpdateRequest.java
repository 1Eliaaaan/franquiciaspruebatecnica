package com.franchise.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class StockUpdateRequest {

    @NotNull(message = "Stock value is required")
    @Min(value = 0, message = "Stock must be zero or positive")
    private Integer stock;

    public StockUpdateRequest() {
    }

    public StockUpdateRequest(Integer stock) {
        this.stock = stock;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
