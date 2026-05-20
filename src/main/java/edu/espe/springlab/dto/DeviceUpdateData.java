package edu.espe.springlab.dto;

import jakarta.validation.constraints.*;

public class DeviceUpdateData {
    @Size(min = 3, max = 120)
    private String name;

    @Size(max = 100)
    private String category;

    @Min(0)
    private Integer stock;

    private Boolean available;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Boolean getAvailable() {
        return available;
    }

    public void setAvailable(Boolean available) {
        this.available = available;
    }
}
