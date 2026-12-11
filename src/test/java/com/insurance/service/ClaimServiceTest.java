package com.insurance.service;

import com.insurance.dto.ClaimDecisionRequest;
import com.insurance.dto.ClaimRequest;
import com.insurance.dto.ClaimResponse;
import com.insurance.exception.InvalidOperationException;
import com.insurance.exception.ResourceNotFoundException;
import com.insurance.model.*;
import com.insurance.repository.ClaimRepository;
import com.insurance.repository.SubscriptionRepository;
import com.insurance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Unit test with Mockito: repositories are fake, only ClaimService logic is tested. */
@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    private static final String EMAIL = "test@example.com";

    @Mock private ClaimRepository claimRepository;
    @Mock private SubscriptionRepository subscriptionRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private ClaimService claimService;

    private User user;
    private Policy policy;

    @BeforeEach
    void setUp() {
        user = new User("Test User", EMAIL, "hash", 30, Role.CUSTOMER);
        policy = new Policy("Health Basic", PolicyType.HEALTH, "desc",
                new BigDecimal("5000"), new BigDecimal("100000"), 1);
    }

    private Subscription subscription(LocalDate start, LocalDate end) {
        return new Subscription(user, policy, "POL-TEST", new BigDecimal("5000"), start, end);
    }

    private void givenSubscription(Subscription s) {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(subscriptionRepository.findByIdAndUserId(any(), any())).thenReturn(Optional.of(s));
    }

    @Test
    void fileClaim_savesPendingClaim() {
        Subscription s = subscription(LocalDate.now().minusDays(1), LocalDate.now().plusYears(1));
        givenSubscription(s);
        when(claimRepository.findBySubscriptionId(any())).thenReturn(List.of());
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> inv.getArgument(0));

        ClaimResponse response = claimService.fileClaim(EMAIL,
                new ClaimRequest(1L, new BigDecimal("20000"), "Hospital bill"));

        assertEquals(ClaimStatus.PENDING, response.status());
        assertTrue(response.claimNumber().startsWith("CLM-"));
        verify(claimRepository).save(any(Claim.class));
    }

    @Test
    void fileClaim_rejectsAmountAboveRemainingCoverage() {
        Subscription s = subscription(LocalDate.now().minusDays(1), LocalDate.now().plusYears(1));
        givenSubscription(s);
        Claim earlier = new Claim(s, "CLM-OLD", new BigDecimal("90000"), "Surgery");
        earlier.decide(ClaimStatus.APPROVED, "ok");
        when(claimRepository.findBySubscriptionId(any())).thenReturn(List.of(earlier));

        assertThrows(InvalidOperationException.class, () -> claimService.fileClaim(EMAIL,
                new ClaimRequest(1L, new BigDecimal("20000"), "Second bill")));
        verify(claimRepository, never()).save(any());
    }

    @Test
    void fileClaim_rejectsExpiredPolicy() {
        givenSubscription(subscription(LocalDate.now().minusYears(2), LocalDate.now().minusYears(1)));

        assertThrows(InvalidOperationException.class, () -> claimService.fileClaim(EMAIL,
                new ClaimRequest(1L, new BigDecimal("100"), "Late claim")));
    }

    @Test
    void fileClaim_unknownPolicy_throwsNotFound() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(subscriptionRepository.findByIdAndUserId(any(), any())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> claimService.fileClaim(EMAIL,
                new ClaimRequest(99L, new BigDecimal("100"), "Anything")));
    }

    @Test
    void decide_alreadyDecidedClaim_throws() {
        Claim claim = new Claim(subscription(LocalDate.now(), LocalDate.now().plusYears(1)),
                "CLM-1", new BigDecimal("100"), "Bill");
        claim.decide(ClaimStatus.APPROVED, "Approved");
        when(claimRepository.findById(5L)).thenReturn(Optional.of(claim));

        assertThrows(InvalidOperationException.class,
                () -> claimService.decide(5L, new ClaimDecisionRequest(ClaimStatus.REJECTED, "No")));
    }
}
