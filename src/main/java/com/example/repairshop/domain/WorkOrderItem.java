package com.example.repairshop.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "work_order_item")
public class WorkOrderItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private WorkOrder workOrder;

    @ManyToOne(optional = false)
    private Part part;

    private int quantity;

    @Column(precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(precision = 12, scale = 2)
    private BigDecimal extendedCost;

    @PrePersist @PreUpdate
    void calc() {
        if (unitCost == null && part != null) unitCost = part.getUnitCost();
        if (unitCost != null) extendedCost = unitCost.multiply(BigDecimal.valueOf(quantity));
    }

    // getters and setters
    public Long getId() { return id; }
    public WorkOrder getWorkOrder() { return workOrder; }
    public void setWorkOrder(WorkOrder workOrder) { this.workOrder = workOrder; }
    public Part getPart() { return part; }
    public void setPart(Part part) { this.part = part; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal unitCost) { this.unitCost = unitCost; }
    public BigDecimal getExtendedCost() { return extendedCost; }
}
