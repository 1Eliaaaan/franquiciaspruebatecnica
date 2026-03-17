package com.franchise.api.controller;

import com.franchise.api.dto.NameUpdateRequest;
import com.franchise.api.dto.ProductRequest;
import com.franchise.api.entity.Product;
import com.franchise.api.service.BranchService;
import com.franchise.api.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/branches")
public class BranchController {

    private final BranchService branchService;
    private final ProductService productService;

    public BranchController(BranchService branchService,
                             ProductService productService) {
        this.branchService = branchService;
        this.productService = productService;
    }

    // Endpoint #3: Add a new product to a branch
    @PostMapping("/{branchId}/products")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Product> addProduct(@PathVariable Long branchId,
                                     @Valid @RequestBody ProductRequest request) {
        return productService.addProductToBranch(branchId, request.getName(), request.getStock());
    }

    // Endpoint #4: Delete a product from a branch
    @DeleteMapping("/{branchId}/products/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteProduct(@PathVariable Long branchId,
                                     @PathVariable Long productId) {
        return productService.deleteProduct(branchId, productId);
    }

    // Endpoint #8: Update branch name
    @PatchMapping("/{branchId}/name")
    public Mono<com.franchise.api.entity.Branch> updateBranchName(@PathVariable Long branchId,
                                                                    @Valid @RequestBody NameUpdateRequest request) {
        return branchService.updateName(branchId, request.getName());
    }
}
