package com.example.repairshop.web;

import com.example.repairshop.domain.Customer;
import com.example.repairshop.repo.CustomerRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping
    public List<Customer> all() { return customerRepository.findAll(); }

    @PostMapping
    public Customer create(@RequestBody @Valid Customer c) { return customerRepository.save(c); }
}
