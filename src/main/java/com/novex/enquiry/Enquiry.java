package com.novex.enquiry;

import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "enquiries", indexes = {
    @Index(name = "idx_enquiries_status", columnList = "status"),
    @Index(name = "idx_enquiries_created_at", columnList = "created_at")
})
public class Enquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 100)
    private String company;

    @Column(nullable = false, length = 100)
    private String service;

    @Column(nullable = false, length = 50)
    private String budget;

    @Column(nullable = false, length = 2000)
    private String message;

    // VARCHAR rather than a native MySQL ENUM, so new statuses need no schema change
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private EnquiryStatus status = EnquiryStatus.NEW;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Enquiry() {}

    public Enquiry(String name, String email, String company, String service,
                   String budget, String message) {
        this.name = name;
        this.email = email;
        this.company = company;
        this.service = service;
        this.budget = budget;
        this.message = message;
    }

    @PrePersist
    void onCreate() {
        createdAt = updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getCompany() { return company; }
    public String getService() { return service; }
    public String getBudget() { return budget; }
    public String getMessage() { return message; }
    public EnquiryStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void setStatus(EnquiryStatus status) { this.status = status; }
}