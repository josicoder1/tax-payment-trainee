package com.example.tax_payment.persistence.adapter;

import com.example.tax_payment.application.port.outbound.BankStatementPort;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class CsvBankStatementAdapter implements BankStatementPort {

    private static final String CSV_LOCATION =
            "bank/bank-statement.csv";

    @Override
    public List<BankTransactionRecord> loadStatement(
            LocalDate reconciliationDate
    ) {

        List<BankTransactionRecord> transactions =
                new ArrayList<>();

        try {

            ClassPathResource resource =
                    new ClassPathResource(CSV_LOCATION);

            try (BufferedReader reader =
                         new BufferedReader(
                                 new InputStreamReader(
                                         resource.getInputStream()
                                 )
                         )) {

                // Skip header
                reader.readLine();

                String line;

                while ((line = reader.readLine()) != null) {

                    if (line.isBlank()) {
                        continue;
                    }

                    String[] columns = line.split(",");

                    if (columns.length != 3) {
                        continue;
                    }

                    String reference =
                            columns[0].trim();

                    BigDecimal amount =
                            new BigDecimal(
                                    columns[1].trim()
                            );

                    LocalDate transactionDate =
                            LocalDate.parse(
                                    columns[2].trim()
                            );

                    if (!transactionDate.equals(
                            reconciliationDate
                    )) {
                        continue;
                    }

                    transactions.add(
                            new BankTransactionRecord(
                                    reference,
                                    amount,
                                    transactionDate
                            )
                    );

                }

            }

            return transactions;

        } catch (Exception ex) {

            throw new IllegalStateException(
                    "Unable to read bank statement CSV",
                    ex
            );

        }

    }

}