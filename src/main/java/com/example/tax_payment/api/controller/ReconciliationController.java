package com.example.tax_payment.api.controller;

import com.example.tax_payment.api.dto.response.ReconciliationResponse;
import com.example.tax_payment.application.query.RunReconciliationQuery;
import com.example.tax_payment.application.mapper.ReconciliationResultMapper;
import com.example.tax_payment.application.port.inbound.RunReconciliationUseCase;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reconciliation")
public class ReconciliationController {

    private final RunReconciliationUseCase useCase;

    private final ReconciliationResultMapper mapper;

    public ReconciliationController(
            RunReconciliationUseCase useCase,
            ReconciliationResultMapper mapper
    ) {

        this.useCase = useCase;
        this.mapper = mapper;

    }

    @GetMapping
    public ReconciliationResponse reconcile(

            @RequestParam
            LocalDate date

    ) {

        return mapper.toResponse(

                useCase.reconcile(
                        new RunReconciliationQuery(date)
                )

        );

    }

}