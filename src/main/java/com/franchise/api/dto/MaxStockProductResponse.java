package com.franchise.api.dto;

/**
 * Response DTO for the max-stock-per-branch query (endpoint #6).
 * Includes the product details along with the branch name for context.
 */
public class MaxStockProductResponse {

    private Long productId;
    private String productName;
    private Integer stock;
    private Long branchId;
    private String branchName;

    public MaxStockProductResponse() {
    }

    public MaxStockProductResponse(Long productId, String productName, Integer stock,
                                    Long branchId, String branchName) {
        this.productId = productId;
        this.productName = productName;
        this.stock = stock;
        this.branchId = branchId;
        this.branchName = branchName;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }
}
