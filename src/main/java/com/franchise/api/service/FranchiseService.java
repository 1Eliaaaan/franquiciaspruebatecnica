package com.franchise.api.service;

import com.franchise.api.dto.MaxStockProductResponse;
import com.franchise.api.entity.Franchise;
import com.franchise.api.exception.ResourceNotFoundException;
import com.franchise.api.repository.FranchiseRepository;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class FranchiseService {

    private final FranchiseRepository franchiseRepository;
    private final DatabaseClient databaseClient;

    public FranchiseService(FranchiseRepository franchiseRepository,
                             DatabaseClient databaseClient) {
        this.franchiseRepository = franchiseRepository;
        this.databaseClient = databaseClient;
    }

    public Mono<Franchise> createFranchise(String name) {
        Franchise franchise = new Franchise(name);
        return franchiseRepository.save(franchise);
    }

    public Mono<Franchise> findById(Long id) {
        return franchiseRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Franchise", id)));
    }

    public Mono<Franchise> updateName(Long franchiseId, String newName) {
        return findById(franchiseId)
                .flatMap(franchise -> {
                    franchise.setName(newName);
                    return franchiseRepository.save(franchise);
                });
    }

    /**
     * Retrieves the product with the highest stock for each branch of a given franchise.
     * Uses ROW_NUMBER() window function to rank products per branch by stock descending,
     * then selects only rank 1 (the highest stock) per branch.
     */
    public Flux<MaxStockProductResponse> getMaxStockProductsByFranchise(Long franchiseId) {
        return findById(franchiseId)
                .thenMany(
                    databaseClient.sql("""
                        SELECT ranked.id AS product_id,
                               ranked.name AS product_name,
                               ranked.stock,
                               ranked.branch_id,
                               ranked.branch_name
                        FROM (
                            SELECT p.id, p.name, p.stock, p.branch_id,
                                   b.name AS branch_name,
                                   ROW_NUMBER() OVER (PARTITION BY p.branch_id ORDER BY p.stock DESC) AS rn
                            FROM product p
                            INNER JOIN branch b ON p.branch_id = b.id
                            WHERE b.franchise_id = :franchiseId
                        ) AS ranked
                        WHERE ranked.rn = 1
                        """)
                    .bind("franchiseId", franchiseId)
                    .map((row, metadata) -> new MaxStockProductResponse(
                            row.get("product_id", Long.class),
                            row.get("product_name", String.class),
                            row.get("stock", Integer.class),
                            row.get("branch_id", Long.class),
                            row.get("branch_name", String.class)
                    ))
                    .all()
                );
    }
}
