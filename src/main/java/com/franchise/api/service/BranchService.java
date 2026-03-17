package com.franchise.api.service;

import com.franchise.api.entity.Branch;
import com.franchise.api.exception.ResourceNotFoundException;
import com.franchise.api.repository.BranchRepository;
import com.franchise.api.repository.FranchiseRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class BranchService {

    private final BranchRepository branchRepository;
    private final FranchiseRepository franchiseRepository;

    public BranchService(BranchRepository branchRepository,
                          FranchiseRepository franchiseRepository) {
        this.branchRepository = branchRepository;
        this.franchiseRepository = franchiseRepository;
    }

    public Mono<Branch> addBranchToFranchise(Long franchiseId, String branchName) {
        return franchiseRepository.findById(franchiseId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Franchise", franchiseId)))
                .flatMap(franchise -> {
                    Branch branch = new Branch(branchName, franchiseId);
                    return branchRepository.save(branch);
                });
    }

    public Mono<Branch> findById(Long id) {
        return branchRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Branch", id)));
    }

    public Mono<Branch> updateName(Long branchId, String newName) {
        return findById(branchId)
                .flatMap(branch -> {
                    branch.setName(newName);
                    return branchRepository.save(branch);
                });
    }
}
