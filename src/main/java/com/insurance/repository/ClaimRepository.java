package com.insurance.repository;

import com.insurance.model.Claim;
import com.insurance.model.ClaimStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findBySubscriptionId(Long subscriptionId);
    List<Claim> findBySubscriptionUserIdOrderByFiledDateDescIdDesc(Long userId);
    List<Claim> findByStatusOrderByFiledDateDescIdDesc(ClaimStatus status);
    List<Claim> findAllByOrderByFiledDateDescIdDesc();
}
