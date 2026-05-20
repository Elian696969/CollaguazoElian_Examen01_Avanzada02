package edu.espe.springlab.dto;

import jakarta.validation.constraints.*;

public class DeviceRequestData {
    @NotBlank @Size(min = 3, max = 50)
    private String serial;

    @NotBlank @Size(min = 3, max = 120)
    private String name;

    @NotBlank @Size(max = 100)
    private String category;

    @NotNull @Min(0)
    private Integer stock;

    public String getSerial() {
        return serial;
    }

    public void setSerial(String serial) {
        this.serial = serial;
    }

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
}
