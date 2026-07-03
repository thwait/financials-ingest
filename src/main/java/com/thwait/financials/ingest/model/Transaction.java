package com.thwait.financials.ingest.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transaction_date", nullable = false)
    private String transactionDate;

    @Column(name = "post_date")
    private String postDate;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Double amount;

    private String category;

    private String type;

    private String memo;

    @Column(name = "account_source", nullable = false)
    private String accountSource;

    @Column(name = "inserted_at", insertable = false, updatable = false)
    private String insertedAt;
}
