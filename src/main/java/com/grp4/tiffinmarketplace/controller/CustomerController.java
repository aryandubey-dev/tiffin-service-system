package com.grp4.tiffinmarketplace.controller;

import com.grp4.tiffinmarketplace.dto.CustomerDTO;
import com.grp4.tiffinmarketplace.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping("/register")
    public ResponseEntity<CustomerDTO.Response> register(@Valid @RequestBody CustomerDTO.RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody CustomerDTO.LoginRequest request) {
        return ResponseEntity.ok(customerService.login(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDTO.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getById(id));
    }
}
