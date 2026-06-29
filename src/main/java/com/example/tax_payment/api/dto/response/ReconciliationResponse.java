package com.example.tax_payment.api.dto.response;

import java.time.LocalDate;
import java.util.List;

public record ReconciliationResponse(

        LocalDate reconciliationDate,

        int totalInternalTransactions,

        int totalBankTransactions,

        int matchedTransactions,

        int unmatchedInternalTransactions,

        int unmatchedBankTransactions,

        boolean reconciled,

        List<ReconciliationItemResponse> discrepancies

) {
}