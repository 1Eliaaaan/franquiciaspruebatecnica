package com.franchise.api.dto;

import jakarta.validation.constraints.NotBlank;

public class FranchiseRequest {

    @NotBlank(message = "Franchise name is required")
    private String name;

    public FranchiseRequest() {
    }

    public FranchiseRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
