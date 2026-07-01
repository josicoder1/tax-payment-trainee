package com.example.tax_payment.application.port.inbound;

import com.example.tax_payment.application.query.RunReconciliationQuery;
import com.example.tax_payment.application.result.ReconciliationResult;

public interface RunReconciliationUseCase {

    ReconciliationResult reconcile(
            RunReconciliationQuery query
    );

}