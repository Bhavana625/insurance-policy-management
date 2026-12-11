package com.insurance.service;

import com.insurance.dto.PolicyRequest;
import com.insurance.dto.PolicyResponse;
import com.insurance.exception.InvalidOperationException;
import com.insurance.exception.ResourceNotFoundException;
import com.insurance.model.Policy;
import com.insurance.repository.PolicyRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PolicyService {

    private final PolicyRepository policyRepository;

    public PolicyService(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    @Transactional(readOnly = true)
    public List<PolicyResponse> getActivePolicies() {
        return policyRepository.findByActiveTrueOrderByIdAsc().stream().map(PolicyResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PolicyResponse> getAllPolicies() {
        return policyRepository.findAll(Sort.by("id")).stream().map(PolicyResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PolicyResponse getPolicy(Long id) {
        return PolicyResponse.from(findPolicy(id));
    }

    @Transactional
    public PolicyResponse create(PolicyRequest r) {
        Policy policy = new Policy(r.name().trim(), r.type(), r.description().trim(),
                r.basePremium(), r.coverageAmount(), r.durationYears());
        return PolicyResponse.from(policyRepository.save(policy));
    }

    @Transactional
    public PolicyResponse update(Long id, PolicyRequest r) {
        Policy policy = findPolicy(id);
        policy.setName(r.name().trim());
        policy.setType(r.type());
        policy.setDescription(r.description().trim());
        policy.setBasePremium(r.basePremium());
        policy.setCoverageAmount(r.coverageAmount());
        policy.setDurationYears(r.durationYears());
        return PolicyResponse.from(policy); // saved automatically by JPA dirty checking
    }

    /** Soft delete: existing customers keep their policy, new customers can't buy it. */
    @Transactional
    public void deactivate(Long id) {
        findPolicy(id).setActive(false);
    }

    public Policy findPolicy(Long id) {
        return policyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found with id " + id));
    }

    public Policy findActivePolicy(Long id) {
        Policy policy = findPolicy(id);
        if (!policy.isActive()) {
            throw new InvalidOperationException(policy.getName() + " is no longer available");
        }
        return policy;
    }
}
