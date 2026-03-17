package com.franchise.api.service;

import com.franchise.api.entity.Product;
import com.franchise.api.exception.ResourceNotFoundException;
import com.franchise.api.repository.BranchRepository;
import com.franchise.api.repository.ProductRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final BranchRepository branchRepository;

    public ProductService(ProductRepository productRepository,
                           BranchRepository branchRepository) {
        this.productRepository = productRepository;
        this.branchRepository = branchRepository;
    }

    public Mono<Product> addProductToBranch(Long branchId, String name, Integer stock) {
        return branchRepository.findById(branchId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Branch", branchId)))
                .flatMap(branch -> {
                    Product product = new Product(name, stock, branchId);
                    return productRepository.save(product);
                });
    }

    public Mono<Void> deleteProduct(Long branchId, Long productId) {
        return productRepository.findById(productId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", productId)))
                .flatMap(product -> {
                    if (!product.getBranchId().equals(branchId)) {
                        return Mono.error(new ResourceNotFoundException(
                                String.format("Product %d does not belong to Branch %d", productId, branchId)));
                    }
                    return productRepository.deleteById(productId);
                });
    }

    public Mono<Product> updateStock(Long productId, Integer newStock) {
        return productRepository.findById(productId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", productId)))
                .flatMap(product -> {
                    product.setStock(newStock);
                    return productRepository.save(product);
                });
    }

    public Mono<Product> updateName(Long productId, String newName) {
        return productRepository.findById(productId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product", productId)))
                .flatMap(product -> {
                    product.setName(newName);
                    return productRepository.save(product);
                });
    }
}
