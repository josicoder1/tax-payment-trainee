package com.example.tax_payment.api.dto.response;

import java.math.BigDecimal;

public record ReconciliationItemResponse(

        String referenceNumber,

        BigDecimal amount,

        String source,

        String reason

) {
}