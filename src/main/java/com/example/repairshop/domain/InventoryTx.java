package com.example.repairshop.domain;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "inventory_tx")
public class InventoryTx {

    public enum Type { ALLOCATE, RELEASE, ADJUSTMENT }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Part part;

    @Enumerated(EnumType.STRING)
    private Type type;

    private int quantityDelta;

    private OffsetDateTime occurredAt = OffsetDateTime.now();

    private String reference; // Could be WO-<id>

    public InventoryTx() {}

    public InventoryTx(Part part, Type type, int quantityDelta, String reference) {
        this.part = part; this.type = type; this.quantityDelta = quantityDelta; this.reference = reference;
    }

    // getters
    public Long getId() { return id; }
    public Part getPart() { return part; }
    public Type getType() { return type; }
    public int getQuantityDelta() { return quantityDelta; }
    public OffsetDateTime getOccurredAt() { return occurredAt; }
    public String getReference() { return reference; }
}
