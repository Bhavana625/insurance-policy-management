package com.insurance.controller;

import com.insurance.dto.ClaimRequest;
import com.insurance.dto.ClaimResponse;
import com.insurance.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse fileClaim(@Valid @RequestBody ClaimRequest request, Principal principal) {
        return claimService.fileClaim(principal.getName(), request);
    }

    @GetMapping
    public List<ClaimResponse> myClaims(Principal principal) {
        return claimService.myClaims(principal.getName());
    }
}
