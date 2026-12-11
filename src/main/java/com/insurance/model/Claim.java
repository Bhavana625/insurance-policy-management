package com.insurance.model;

import com.insurance.exception.InvalidOperationException;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subscription_id")
    private Subscription subscription;

    @Column(nullable = false, unique = true, length = 30)
    private String claimNumber;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClaimStatus status;

    @Column(nullable = false)
    private LocalDate filedDate;

    @Column(length = 500)
    private String remarks;

    protected Claim() { }

    public Claim(Subscription subscription, String claimNumber, BigDecimal amount, String description) {
        this.subscription = subscription;
        this.claimNumber = claimNumber;
        this.amount = amount;
        this.description = description;
        this.status = ClaimStatus.PENDING;
        this.filedDate = LocalDate.now();
    }

    /**
     * Business rule kept inside the entity (encapsulation):
     * only a PENDING claim can be decided, and only as APPROVED or REJECTED.
     */
    public void decide(ClaimStatus decision, String remarks) {
        if (status != ClaimStatus.PENDING) {
            throw new InvalidOperationException(
                    "Claim " + claimNumber + " is already " + status.name().toLowerCase());
        }
        if (decision == ClaimStatus.PENDING) {
            throw new InvalidOperationException("Decision must be APPROVED or REJECTED");
        }
        this.status = decision;
        this.remarks = remarks;
    }

    public Long getId() { return id; }
    public Subscription getSubscription() { return subscription; }
    public String getClaimNumber() { return claimNumber; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public ClaimStatus getStatus() { return status; }
    public LocalDate getFiledDate() { return filedDate; }
    public String getRemarks() { return remarks; }
}
