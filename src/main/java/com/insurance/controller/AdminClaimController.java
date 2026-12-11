package com.insurance.controller;

import com.insurance.dto.ClaimDecisionRequest;
import com.insurance.dto.ClaimResponse;
import com.insurance.model.ClaimStatus;
import com.insurance.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/claims")
public class AdminClaimController {

    private final ClaimService claimService;

    public AdminClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @GetMapping
    public List<ClaimResponse> getClaims(@RequestParam(required = false) ClaimStatus status) {
        return claimService.allClaims(status);
    }

    @PutMapping("/{id}/decision")
    public ClaimResponse decide(@PathVariable Long id, @Valid @RequestBody ClaimDecisionRequest request) {
        return claimService.decide(id, request);
    }
}
