package com.insurance.repository;

import com.insurance.model.Subscription;
import com.insurance.model.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByUserIdOrderByStartDateDescIdDesc(Long userId);
    Optional<Subscription> findByIdAndUserId(Long id, Long userId);
    boolean existsByUserIdAndPolicyIdAndStatus(Long userId, Long policyId, SubscriptionStatus status);
}
