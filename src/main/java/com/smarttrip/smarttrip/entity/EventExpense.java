package com.smarttrip.smarttrip.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "event_expenses")
@Getter
@Setter
@NoArgsConstructor
public class EventExpense extends SchoolOwnedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private SchoolEvent event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quote_id", unique = true)
    private PriceQuote quote;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDate expenseDate;

    private LocalDate dueDate;

    @Column(length = 100)
    private String invoiceNumber;

    @Column(nullable = false)
    private boolean approved = false;

    @Column(nullable = false)
    private boolean cancelled = false;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
