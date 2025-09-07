package com.example.repairshop.web;

import com.example.repairshop.domain.Part;
import com.example.repairshop.repo.PartRepository;
import com.example.repairshop.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parts")
public class PartController {
    private final PartRepository partRepository;
    private final InventoryService inventoryService;

    public PartController(PartRepository partRepository, InventoryService inventoryService) {
        this.partRepository = partRepository;
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<Part> all() { return partRepository.findAll(); }

    @PostMapping
    public Part create(@RequestBody @Valid Part part) { return partRepository.save(part); }

    @PostMapping("/{id}/adjust")
    public Part adjust(@PathVariable Long id, @RequestParam int delta) {
        return inventoryService.adjustStock(id, delta, "MANUAL");
    }

    @GetMapping("/low-stock")
    public List<Part> lowStock() {
        return partRepository.findAll().stream()
                .filter(p -> p.getQuantityOnHand() <= p.getReorderLevel())
                .toList();
    }
}
