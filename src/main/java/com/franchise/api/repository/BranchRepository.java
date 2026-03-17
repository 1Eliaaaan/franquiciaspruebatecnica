package com.franchise.api.repository;

import com.franchise.api.entity.Branch;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface BranchRepository extends ReactiveCrudRepository<Branch, Long> {

    Flux<Branch> findByFranchiseId(Long franchiseId);

    @Query("SELECT COUNT(*) > 0 FROM branch WHERE id = :branchId AND franchise_id = :franchiseId")
    reactor.core.publisher.Mono<Boolean> existsByIdAndFranchiseId(Long branchId, Long franchiseId);
}
