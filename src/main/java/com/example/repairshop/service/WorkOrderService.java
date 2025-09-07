package com.example.repairshop.service;

import com.example.repairshop.domain.*;
import com.example.repairshop.repo.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
public class WorkOrderService {

    private final WorkOrderRepository workOrderRepository;
    private final WorkOrderItemRepository workOrderItemRepository;
    private final CustomerRepository customerRepository;
    private final PartRepository partRepository;
    private final InventoryService inventoryService;

    public WorkOrderService(WorkOrderRepository workOrderRepository,
                            WorkOrderItemRepository workOrderItemRepository,
                            CustomerRepository customerRepository,
                            PartRepository partRepository,
                            InventoryService inventoryService) {
        this.workOrderRepository = workOrderRepository;
        this.workOrderItemRepository = workOrderItemRepository;
        this.customerRepository = customerRepository;
        this.partRepository = partRepository;
        this.inventoryService = inventoryService;
    }

    @Transactional
    public WorkOrder create(Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElseThrow();
        WorkOrder wo = new WorkOrder();
        wo.setCustomer(customer);
        return workOrderRepository.save(wo);
    }

    @Transactional
    public WorkOrder addItem(Long workOrderId, Long partId, int qty) {
        WorkOrder wo = workOrderRepository.findById(workOrderId).orElseThrow();
        Part part = partRepository.findWithLockingById(partId).orElseThrow();
        inventoryService.allocate(part.getId(), qty, "WO-" + workOrderId);
        WorkOrderItem item = new WorkOrderItem();
        item.setWorkOrder(wo);
        item.setPart(part);
        item.setQuantity(qty);
        item.setUnitCost(part.getUnitCost());
        workOrderItemRepository.save(item);
        wo.getItems().add(item);
        wo.recalcTotals();
        return workOrderRepository.save(wo);
    }

    @Transactional
    public WorkOrder removeItem(Long workOrderId, Long itemId) {
        WorkOrder wo = workOrderRepository.findById(workOrderId).orElseThrow();
        WorkOrderItem item = workOrderItemRepository.findById(itemId).orElseThrow();
        inventoryService.release(item.getPart().getId(), item.getQuantity(), "WO-" + workOrderId);
        wo.getItems().removeIf(i -> i.getId().equals(itemId));
        workOrderItemRepository.delete(item);
        wo.recalcTotals();
        return workOrderRepository.save(wo);
    }

    @Transactional
    public WorkOrder complete(Long workOrderId) {
        WorkOrder wo = workOrderRepository.findById(workOrderId).orElseThrow();
        wo.setStatus(WorkOrder.Status.COMPLETED);
        wo.setCompletedAt(OffsetDateTime.now());
        wo.recalcTotals();
        return workOrderRepository.save(wo);
    }
}
