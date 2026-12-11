package com.insurance.controller;

import com.insurance.dto.PolicyResponse;
import com.insurance.service.PolicyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Public catalogue of policies. */
@RestController
@RequestMapping("/api/policies")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @GetMapping
    public List<PolicyResponse> getActivePolicies() {
        return policyService.getActivePolicies();
    }

    @GetMapping("/{id}")
    public PolicyResponse getPolicy(@PathVariable Long id) {
        return policyService.getPolicy(id);
    }
}
