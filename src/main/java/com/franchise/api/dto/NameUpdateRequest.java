package com.franchise.api.dto;

import jakarta.validation.constraints.NotBlank;

public class NameUpdateRequest {

    @NotBlank(message = "Name is required")
    private String name;

    public NameUpdateRequest() {
    }

    public NameUpdateRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
