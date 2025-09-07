package com.example.repairshop.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Entity
@Table(name = "part", indexes = {@Index(name = "idx_part_sku", columnList = "sku", unique = true)})
public class Part {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String sku;

    @NotBlank
    private String name;

    @Min(0)
    private int quantityOnHand;

    @Min(0)
    private int reorderLevel = 0;

    @Column(precision = 12, scale = 2)
    private BigDecimal unitCost = BigDecimal.ZERO;

    @Version
    private Long version;

    public Part() {}

    public Part(String sku, String name, int quantityOnHand, int reorderLevel, BigDecimal unitCost) {
        this.sku = sku;
        this.name = name;
        this.quantityOnHand = quantityOnHand;
        this.reorderLevel = reorderLevel;
        this.unitCost = unitCost;
    }

    // getters and setters omitted for brevity
    public Long getId() { return id; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getQuantityOnHand() { return quantityOnHand; }
    public void setQuantityOnHand(int q) { this.quantityOnHand = q; }
    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int r) { this.reorderLevel = r; }
    public BigDecimal getUnitCost() { return unitCost; }
    public void setUnitCost(BigDecimal c) { this.unitCost = c; }
    public Long getVersion() { return version; }
}
