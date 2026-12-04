package com.smarttrip.smarttrip.entity;

import com.smarttrip.smarttrip.enums.QuoteStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "price_quotes")
@Getter
@Setter
@NoArgsConstructor
public class PriceQuote extends SchoolOwnedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private SchoolEvent event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(length = 100)
    private String quoteNumber;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false)
    private LocalDate quoteDate;

    private LocalDate validUntil;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amountBeforeVat = BigDecimal.ZERO;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal vatRate = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private QuoteStatus status = QuoteStatus.RECEIVED;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Transient
    public BigDecimal getVatAmount() {
        return amountBeforeVat
                .multiply(vatRate)
                .movePointLeft(2)
                .setScale(
                        2,
                        java.math.RoundingMode.HALF_UP
                );
    }

    @Transient
    public BigDecimal getTotalAmount() {
        return amountBeforeVat.add(getVatAmount());
    }
}

