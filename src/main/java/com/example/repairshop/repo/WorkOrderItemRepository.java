package com.example.repairshop.repo;

import com.example.repairshop.domain.WorkOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkOrderItemRepository extends JpaRepository<WorkOrderItem, Long> {}
