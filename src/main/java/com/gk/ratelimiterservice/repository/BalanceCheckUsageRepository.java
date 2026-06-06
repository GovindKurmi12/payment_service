package com.gk.ratelimiterservice.repository;

import com.gk.ratelimiterservice.entity.BalanceCheckUsage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface BalanceCheckUsageRepository extends JpaRepository<BalanceCheckUsage, Long> {

    Optional<BalanceCheckUsage> findByAccountNumberAndUsageDate(String accountNumber, LocalDate usageDate);
}
