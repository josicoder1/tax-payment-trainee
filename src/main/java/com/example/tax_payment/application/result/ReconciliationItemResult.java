package com.example.tax_payment.application.result;

import java.math.BigDecimal;

public record ReconciliationItemResult(

        String referenceNumber,

        BigDecimal amount,

        String source,

        String reason

) {
}