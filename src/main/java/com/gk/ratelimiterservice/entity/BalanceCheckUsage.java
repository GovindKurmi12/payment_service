package com.gk.ratelimiterservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "balance_check_usages",
        uniqueConstraints = @UniqueConstraint(name = "uk_balance_check_account_date", columnNames = {"account_number", "usage_date"})
)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BalanceCheckUsage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, length = 50)
    private String accountNumber;

    @Column(name = "usage_date", nullable = false)
    private LocalDate usageDate;

    @Column(name = "check_count", nullable = false)
    private Integer checkCount;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        updatedAt = LocalDateTime.now();
    }
}
