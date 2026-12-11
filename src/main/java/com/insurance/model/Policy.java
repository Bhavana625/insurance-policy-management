package com.insurance.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "policies")
public class Policy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PolicyType type;

    @Column(nullable = false, length = 500)
    private String description;

    /** Yearly premium for the lowest-risk customer; the real premium is calculated from this. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal basePremium;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal coverageAmount;

    @Column(nullable = false)
    private Integer durationYears;

    @Column(nullable = false)
    private boolean active = true;

    protected Policy() { }

    public Policy(String name, PolicyType type, String description,
                  BigDecimal basePremium, BigDecimal coverageAmount, Integer durationYears) {
        this.name = name;
        this.type = type;
        this.description = description;
        this.basePremium = basePremium;
        this.coverageAmount = coverageAmount;
        this.durationYears = durationYears;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public PolicyType getType() { return type; }
    public String getDescription() { return description; }
    public BigDecimal getBasePremium() { return basePremium; }
    public BigDecimal getCoverageAmount() { return coverageAmount; }
    public Integer getDurationYears() { return durationYears; }
    public boolean isActive() { return active; }

    public void setName(String name) { this.name = name; }
    public void setType(PolicyType type) { this.type = type; }
    public void setDescription(String description) { this.description = description; }
    public void setBasePremium(BigDecimal basePremium) { this.basePremium = basePremium; }
    public void setCoverageAmount(BigDecimal coverageAmount) { this.coverageAmount = coverageAmount; }
    public void setDurationYears(Integer durationYears) { this.durationYears = durationYears; }
    public void setActive(boolean active) { this.active = active; }
}
