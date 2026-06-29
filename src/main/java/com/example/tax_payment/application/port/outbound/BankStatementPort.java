package com.example.tax_payment.application.port.outbound;

import java.time.LocalDate;
import java.util.List;

public interface BankStatementPort {

    List<BankTransactionRecord> loadStatement(
            LocalDate reconciliationDate
    );

    record BankTransactionRecord(
            String referenceNumber,
            java.math.BigDecimal amount,
            LocalDate transactionDate
    ) {
    }

}