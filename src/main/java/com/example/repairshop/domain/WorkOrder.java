package com.example.repairshop.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "work_order")
public class WorkOrder {

    public enum Status { OPEN, IN_PROGRESS, COMPLETED, CANCELLED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Customer customer;

    @Enumerated(EnumType.STRING)
    private Status status = Status.OPEN;

    private OffsetDateTime createdAt = OffsetDateTime.now();

    private OffsetDateTime completedAt;

    @OneToMany(mappedBy = "workOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkOrderItem> items = new ArrayList<>();

    @Column(precision = 12, scale = 2)
    private BigDecimal laborCost = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal partsCost = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;

    @Version
    private Long version;

    public void recalcTotals() {
        partsCost = items.stream()
                .map(WorkOrderItem::getExtendedCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalCost = partsCost.add(laborCost);
    }

    // getters and setters
    public Long getId() { return id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(OffsetDateTime completedAt) { this.completedAt = completedAt; }
    public List<WorkOrderItem> getItems() { return items; }
    public BigDecimal getLaborCost() { return laborCost; }
    public void setLaborCost(BigDecimal laborCost) { this.laborCost = laborCost; }
    public BigDecimal getPartsCost() { return partsCost; }
    public BigDecimal getTotalCost() { return totalCost; }
}
