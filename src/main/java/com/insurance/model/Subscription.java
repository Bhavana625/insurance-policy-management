package com.insurance.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/** A policy bought by a customer. */
@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id")
    private Policy policy;

    @Column(nullable = false, unique = true, length = 30)
    private String policyNumber;

    /** Yearly premium fixed at the time of purchase. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal premium;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubscriptionStatus status;

    protected Subscription() { }

    public Subscription(User user, Policy policy, String policyNumber, BigDecimal premium,
                        LocalDate startDate, LocalDate endDate) {
        this.user = user;
        this.policy = policy;
        this.policyNumber = policyNumber;
        this.premium = premium;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = SubscriptionStatus.ACTIVE;
    }

    /** True if the policy is active and the given date falls inside its cover period. */
    public boolean isActiveOn(LocalDate date) {
        return status == SubscriptionStatus.ACTIVE
                && !date.isBefore(startDate)
                && !date.isAfter(endDate);
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Policy getPolicy() { return policy; }
    public String getPolicyNumber() { return policyNumber; }
    public BigDecimal getPremium() { return premium; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public SubscriptionStatus getStatus() { return status; }
    public void setStatus(SubscriptionStatus status) { this.status = status; }
}
