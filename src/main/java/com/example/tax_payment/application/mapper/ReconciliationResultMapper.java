package com.example.tax_payment.application.mapper;

import com.example.tax_payment.api.dto.response.ReconciliationItemResponse;
import com.example.tax_payment.api.dto.response.ReconciliationResponse;
import com.example.tax_payment.application.result.ReconciliationItemResult;
import com.example.tax_payment.application.result.ReconciliationResult;
import org.springframework.stereotype.Component;

@Component
public class ReconciliationResultMapper {

    public ReconciliationResponse toResponse(
            ReconciliationResult result
    ) {

        return new ReconciliationResponse(

                result.reconciliationDate(),

                result.totalInternalTransactions(),

                result.totalBankTransactions(),

                result.matchedTransactions(),

                result.unmatchedInternalTransactions(),

                result.unmatchedBankTransactions(),

                result.reconciled(),

                result.discrepancies()
                        .stream()
                        .map(this::toItemResponse)
                        .toList()

        );

    }

    private ReconciliationItemResponse toItemResponse(
            ReconciliationItemResult result
    ) {

        return new ReconciliationItemResponse(

                result.referenceNumber(),

                result.amount(),

                result.source(),

                result.reason()

        );

    }

}