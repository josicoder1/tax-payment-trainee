package com.example.tax_payment.application.service;

import com.example.tax_payment.application.query.RunReconciliationQuery;
import com.example.tax_payment.application.port.inbound.RunReconciliationUseCase;
import com.example.tax_payment.application.port.outbound.BankStatementPort;
import com.example.tax_payment.application.port.outbound.PaymentRepositoryPort;
import com.example.tax_payment.application.result.ReconciliationItemResult;
import com.example.tax_payment.application.result.ReconciliationResult;
import com.example.tax_payment.domain.model.Payment;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RunReconciliationService
        implements RunReconciliationUseCase {

    private final PaymentRepositoryPort paymentRepository;

    private final BankStatementPort bankStatementPort;

    public RunReconciliationService(
            PaymentRepositoryPort paymentRepository,
            BankStatementPort bankStatementPort
    ) {
        this.paymentRepository = paymentRepository;
        this.bankStatementPort = bankStatementPort;
    }

    @Override
    public ReconciliationResult reconcile(
            RunReconciliationQuery query
    ) {

        List<Payment> internalPayments =
                paymentRepository.findSuccessfulPayments()
                        .stream()
                        .filter(payment ->
                                payment.getCreatedAt()
                                        .atZone(
                                                java.time.ZoneId.systemDefault()
                                        )
                                        .toLocalDate()
                                        .equals(
                                                query.reconciliationDate()
                                        )
                        )
                        .toList();

        List<BankStatementPort.BankTransactionRecord> bankTransactions =
                bankStatementPort.loadStatement(
                        query.reconciliationDate()
                );

        Map<String, Payment> internalMap =
                internalPayments.stream()
                        .collect(
                                Collectors.toMap(
                                        Payment::getReferenceNumber,
                                        p -> p
                                )
                        );

        Map<String, BankStatementPort.BankTransactionRecord> bankMap =
                bankTransactions.stream()
                        .collect(
                                Collectors.toMap(
                                        BankStatementPort.BankTransactionRecord::referenceNumber,
                                        b -> b
                                )
                        );

        List<ReconciliationItemResult> discrepancies =
                new ArrayList<>();

        int matched = 0;

        for (Payment payment : internalPayments) {

            BankStatementPort.BankTransactionRecord bank =
                    bankMap.get(
                            payment.getReferenceNumber()
                    );

            if (bank == null) {

                discrepancies.add(
                        new ReconciliationItemResult(
                                payment.getReferenceNumber(),
                                payment.getAmount().getAmount(),
                                "INTERNAL",
                                "Missing from bank statement"
                        )
                );

                continue;
            }

            if (payment.getAmount()
                    .getAmount()
                    .compareTo(bank.amount()) != 0) {

                discrepancies.add(
                        new ReconciliationItemResult(
                                payment.getReferenceNumber(),
                                payment.getAmount().getAmount(),
                                "BOTH",
                                "Amount mismatch"
                        )
                );

                continue;
            }

            matched++;
        }

        for (BankStatementPort.BankTransactionRecord bank :
                bankTransactions) {

            if (!internalMap.containsKey(
                    bank.referenceNumber()
            )) {

                discrepancies.add(
                        new ReconciliationItemResult(
                                bank.referenceNumber(),
                                bank.amount(),
                                "BANK",
                                "Transaction missing internally"
                        )
                );

            }

        }

        long internalOnly =
                discrepancies.stream()
                        .filter(i -> i.source().equals("INTERNAL"))
                        .count();

        long bankOnly =
                discrepancies.stream()
                        .filter(i -> i.source().equals("BANK"))
                        .count();

        return new ReconciliationResult(

                query.reconciliationDate(),

                internalPayments.size(),

                bankTransactions.size(),

                matched,

                (int) internalOnly,

                (int) bankOnly,

                discrepancies.isEmpty(),

                discrepancies

        );

    }

}