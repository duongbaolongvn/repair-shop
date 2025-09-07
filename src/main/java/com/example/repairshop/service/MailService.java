package com.example.repairshop.service;

import com.example.repairshop.domain.Part;

public interface MailService {
    void sendLowStockAlert(Part part);
}
