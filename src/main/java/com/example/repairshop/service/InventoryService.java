package com.example.repairshop.service;

import com.example.repairshop.domain.InventoryTx;
import com.example.repairshop.domain.Part;
import com.example.repairshop.repo.InventoryTxRepository;
import com.example.repairshop.repo.PartRepository;
import jakarta.persistence.OptimisticLockException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final PartRepository partRepository;
    private final InventoryTxRepository txRepository;
    private final MailService mailService;

    public InventoryService(PartRepository partRepository, InventoryTxRepository txRepository, MailService mailService) {
        this.partRepository = partRepository;
        this.txRepository = txRepository;
        this.mailService = mailService;
    }

    @Transactional
    public Part adjustStock(Long partId, int delta, String ref) {
        Part part = partRepository.findWithLockingById(partId).orElseThrow();
        int newQoh = part.getQuantityOnHand() + delta;
        if (newQoh < 0) throw new IllegalStateException("Insufficient stock for part " + part.getSku());
        part.setQuantityOnHand(newQoh);
        txRepository.save(new InventoryTx(part, delta < 0 ? InventoryTx.Type.ALLOCATE : InventoryTx.Type.ADJUSTMENT, delta, ref));
        checkLowStock(part);
        return partRepository.save(part);
    }

    @Transactional
    public void allocate(Long partId, int qty, String ref) {
        if (qty <= 0) throw new IllegalArgumentException("qty must be > 0");
        adjustStock(partId, -qty, ref);
    }

    @Transactional
    public void release(Long partId, int qty, String ref) {
        if (qty <= 0) throw new IllegalArgumentException("qty must be > 0");
        Part part = partRepository.findWithLockingById(partId).orElseThrow();
        part.setQuantityOnHand(part.getQuantityOnHand() + qty);
        txRepository.save(new InventoryTx(part, InventoryTx.Type.RELEASE, qty, ref));
        partRepository.save(part);
    }

    private void checkLowStock(Part part) {
        if (part.getQuantityOnHand() <= part.getReorderLevel()) {
            try {
                mailService.sendLowStockAlert(part);
            } catch (Exception e) {
                // swallow to not break transaction; in production, route to DLQ/observability
            }
        }
    }
}
