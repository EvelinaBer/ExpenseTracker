package com.expensetracker.repository;

import com.expensetracker.model.FinancialRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> {

    List<FinancialRecord> findByClientIdAndRecordDateBetweenOrderByRecordDateAscIdAsc(
            Long clientId, LocalDate from, LocalDate to);

    Optional<FinancialRecord> findByIdAndClientId(Long id, Long clientId);
}
