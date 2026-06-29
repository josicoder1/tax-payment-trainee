package com.example.tax_payment.application.query;

import java.time.LocalDate;

public record RunReconciliationQuery(
        LocalDate reconciliationDate
) {
}