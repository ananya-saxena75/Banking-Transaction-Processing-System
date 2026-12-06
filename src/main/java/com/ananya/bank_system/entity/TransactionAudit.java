package com.ananya.bank_system.entity;

import com.ananya.bank_system.enums.TransactionStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name="transaction_audit")
public class TransactionAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="audit_id")
    private Long auditId;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="transaction_id",nullable = false)
    private BankTransaction bankTransaction;

    @Column(name="event_type",nullable =false,length=50)
    private String eventType;

    @Enumerated(EnumType.STRING)
    @Column(name="previous_status",nullable = true,length = 20)
    private TransactionStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name="new_status",nullable = true,length =20)
    private TransactionStatus newStatus;

    @Column(name = "reason",nullable = true,length = 255)
    private String reason;

    @Column(name="created_at",nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "processed_by_thread",nullable = true,length = 100)
    private String processedByThread;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getAuditId() {
        return auditId;
    }

    public void setAuditId(Long auditId) {
        this.auditId = auditId;
    }

    public BankTransaction getBankTransaction() {
        return bankTransaction;
    }

    public void setBankTransaction(BankTransaction bankTransaction) {
        this.bankTransaction = bankTransaction;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public TransactionStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(TransactionStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public TransactionStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(TransactionStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getProcessedByThread() {
        return processedByThread;
    }

    public void setProcessedByThread(String processedByThread) {
        this.processedByThread = processedByThread;
    }
}
