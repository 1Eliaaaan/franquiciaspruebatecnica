package com.franchise.api.controller;

import com.franchise.api.dto.NameUpdateRequest;
import com.franchise.api.dto.StockUpdateRequest;
import com.franchise.api.entity.Product;
import com.franchise.api.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // Endpoint #5: Update product stock
    @PatchMapping("/{productId}/stock")
    public Mono<Product> updateStock(@PathVariable Long productId,
                                      @Valid @RequestBody StockUpdateRequest request) {
        return productService.updateStock(productId, request.getStock());
    }

    // Endpoint #9: Update product name
    @PatchMapping("/{productId}/name")
    public Mono<Product> updateProductName(@PathVariable Long productId,
                                            @Valid @RequestBody NameUpdateRequest request) {
        return productService.updateName(productId, request.getName());
    }
}
