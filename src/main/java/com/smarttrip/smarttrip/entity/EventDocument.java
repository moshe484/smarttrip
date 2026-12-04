
package com.smarttrip.smarttrip.entity;

import com.smarttrip.smarttrip.enums.DocumentType;
import jakarta.persistence.*;

@Entity
@Table(name = "event_documents")
public class EventDocument extends SchoolOwnedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private SchoolEvent event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quote_id")
    private PriceQuote quote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_id")
    private EventExpense expense;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private Payment payment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private DocumentType documentType;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 255)
    private String originalFileName;

    @Column(nullable = false, unique = true, length = 500)
    private String storageKey;

    @Column(nullable = false, length = 150)
    private String contentType;

    @Column(nullable = false)
    private Long fileSize;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by_id")
    private AppUser uploadedBy;

    @Column(length = 1000)
    private String notes;

    // ==========================================
    // Constructor
    // ==========================================

    public EventDocument() {
    }

    // ==========================================
    // Event
    // ==========================================

    public SchoolEvent getEvent() {
        return event;
    }

    public void setEvent(SchoolEvent event) {
        this.event = event;
    }

    // ==========================================
    // Quote
    // ==========================================

    public PriceQuote getQuote() {
        return quote;
    }

    public void setQuote(PriceQuote quote) {
        this.quote = quote;
    }

    // ==========================================
    // Expense
    // ==========================================

    public EventExpense getExpense() {
        return expense;
    }

    public void setExpense(EventExpense expense) {
        this.expense = expense;
    }

    // ==========================================
    // Payment
    // ==========================================

    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    // ==========================================
    // Document Type
    // ==========================================

    public DocumentType getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }

    // ==========================================
    // Title
    // ==========================================

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    // ==========================================
    // Original File Name
    // ==========================================

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    // ==========================================
    // Storage Key
    // ==========================================

    public String getStorageKey() {
        return storageKey;
    }

    public void setStorageKey(String storageKey) {
        this.storageKey = storageKey;
    }

    // ==========================================
    // Content Type
    // ==========================================

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    // ==========================================
    // File Size
    // ==========================================

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    // ==========================================
    // Uploaded By
    // ==========================================

    public AppUser getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(AppUser uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    // ==========================================
    // Notes
    // ==========================================

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
