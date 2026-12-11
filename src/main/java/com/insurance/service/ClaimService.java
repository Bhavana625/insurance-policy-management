package com.insurance.service;

import com.insurance.dto.ClaimDecisionRequest;
import com.insurance.dto.ClaimRequest;
import com.insurance.dto.ClaimResponse;
import com.insurance.exception.InvalidOperationException;
import com.insurance.exception.ResourceNotFoundException;
import com.insurance.model.Claim;
import com.insurance.model.ClaimStatus;
import com.insurance.model.Subscription;
import com.insurance.model.User;
import com.insurance.repository.ClaimRepository;
import com.insurance.repository.SubscriptionRepository;
import com.insurance.repository.UserRepository;
import com.insurance.util.NumberGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    public ClaimService(ClaimRepository claimRepository, SubscriptionRepository subscriptionRepository,
                        UserRepository userRepository) {
        this.claimRepository = claimRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ClaimResponse fileClaim(String email, ClaimRequest request) {
        User user = findUser(email);
        Subscription subscription = subscriptionRepository
                .findByIdAndUserId(request.subscriptionId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Policy not found with id " + request.subscriptionId()));

        if (!subscription.isActiveOn(LocalDate.now())) {
            throw new InvalidOperationException("Claims can only be filed on an active policy");
        }

        BigDecimal remaining = subscription.getPolicy().getCoverageAmount().subtract(usedCoverage(subscription));
        if (request.amount().compareTo(remaining) > 0) {
            throw new InvalidOperationException("Claim amount exceeds remaining coverage of " + remaining);
        }

        Claim claim = new Claim(subscription, NumberGenerator.next("CLM"),
                request.amount(), request.description().trim());
        return ClaimResponse.from(claimRepository.save(claim));
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> myClaims(String email) {
        User user = findUser(email);
        return claimRepository.findBySubscriptionUserIdOrderByFiledDateDescIdDesc(user.getId())
                .stream().map(ClaimResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ClaimResponse> allClaims(ClaimStatus status) {
        List<Claim> claims = (status == null)
                ? claimRepository.findAllByOrderByFiledDateDescIdDesc()
                : claimRepository.findByStatusOrderByFiledDateDescIdDesc(status);
        return claims.stream().map(ClaimResponse::from).toList();
    }

    @Transactional
    public ClaimResponse decide(Long claimId, ClaimDecisionRequest request) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with id " + claimId));
        claim.decide(request.status(), request.remarks());
        return ClaimResponse.from(claim);
    }

    /** Sum of every claim on this policy that has not been rejected (Streams + collections). */
    private BigDecimal usedCoverage(Subscription subscription) {
        return claimRepository.findBySubscriptionId(subscription.getId()).stream()
                .filter(c -> c.getStatus() != ClaimStatus.REJECTED)
                .map(Claim::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}
