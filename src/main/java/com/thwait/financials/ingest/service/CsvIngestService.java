package com.thwait.financials.ingest.service;

import com.thwait.financials.ingest.model.Transaction;
import com.thwait.financials.ingest.repository.TransactionRepository;
import com.opencsv.CSVReader;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CsvIngestService {
    private final TransactionRepository transactionRepository;

    public void ingest(File csvFile, String accountSource) throws Exception {
        int inserted = 0;
        int skipped = 0;

        try (CSVReader reader = new CSVReader(new FileReader(csvFile))) {
            List<String[]> rows = reader.readAll();
            String[] header = rows.getFirst();

            Map<String, Integer> col = new HashMap<>();
            for (int i = 0; i < header.length; i++) {
                col.put(header[i].trim(), i);
            }

            for (String[] row : rows.subList(1, rows.size())) {
                Transaction tx = Transaction.builder()
                        .transactionDate(row[col.get("Transaction Date")])
                        .postDate(row[col.get("Post Date")])
                        .description(row[col.get("Description")])
                        .amount(Double.parseDouble(row[col.get("Amount")]))
                        .category(row[col.get("Category")])
                        .type(row[col.get("Type")])
                        .accountSource(accountSource)
                        .build();

                try {
                    transactionRepository.saveAndFlush(tx);
                    inserted++;
                } catch (DataAccessException e) {
                    if (e.getMessage() != null && e.getMessage().contains("UNIQUE constraint failed")) {
                        skipped++;
                    } else {
                        throw e;
                    }
                }
            }
        }

        System.out.printf("Done. Inserted %d, skipped %d duplicates.%n", inserted, skipped);
    }
}
