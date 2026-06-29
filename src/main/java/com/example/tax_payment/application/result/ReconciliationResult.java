package com.example.tax_payment.application.result;

import java.time.LocalDate;
import java.util.List;

public record ReconciliationResult(

        LocalDate reconciliationDate,

        int totalInternalTransactions,

        int totalBankTransactions,

        int matchedTransactions,

        int unmatchedInternalTransactions,

        int unmatchedBankTransactions,

        boolean reconciled,

        List<ReconciliationItemResult> discrepancies

) {
}