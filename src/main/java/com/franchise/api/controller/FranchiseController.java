package com.franchise.api.controller;

import com.franchise.api.dto.BranchRequest;
import com.franchise.api.dto.FranchiseRequest;
import com.franchise.api.dto.MaxStockProductResponse;
import com.franchise.api.dto.NameUpdateRequest;
import com.franchise.api.entity.Branch;
import com.franchise.api.entity.Franchise;
import com.franchise.api.service.BranchService;
import com.franchise.api.service.FranchiseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/franchises")
public class FranchiseController {

    private final FranchiseService franchiseService;
    private final BranchService branchService;

    public FranchiseController(FranchiseService franchiseService,
                                BranchService branchService) {
        this.franchiseService = franchiseService;
        this.branchService = branchService;
    }

    // Endpoint #1: Add a new franchise
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Franchise> createFranchise(@Valid @RequestBody FranchiseRequest request) {
        return franchiseService.createFranchise(request.getName());
    }

    // Endpoint #2: Add a new branch to a franchise
    @PostMapping("/{franchiseId}/branches")
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<Branch> addBranch(@PathVariable Long franchiseId,
                                   @Valid @RequestBody BranchRequest request) {
        return branchService.addBranchToFranchise(franchiseId, request.getName());
    }

    // Endpoint #6: Get max stock product per branch for a franchise
    @GetMapping("/{franchiseId}/max-stock-products")
    public Flux<MaxStockProductResponse> getMaxStockProducts(@PathVariable Long franchiseId) {
        return franchiseService.getMaxStockProductsByFranchise(franchiseId);
    }

    // Endpoint #7: Update franchise name
    @PatchMapping("/{franchiseId}/name")
    public Mono<Franchise> updateFranchiseName(@PathVariable Long franchiseId,
                                                @Valid @RequestBody NameUpdateRequest request) {
        return franchiseService.updateName(franchiseId, request.getName());
    }
}
