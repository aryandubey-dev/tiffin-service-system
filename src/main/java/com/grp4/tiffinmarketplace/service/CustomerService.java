package com.grp4.tiffinmarketplace.service;

import com.grp4.tiffinmarketplace.dto.CustomerDTO;
import com.grp4.tiffinmarketplace.entity.Customer;
import com.grp4.tiffinmarketplace.exception.BusinessRuleException;
import com.grp4.tiffinmarketplace.exception.ResourceNotFoundException;
import com.grp4.tiffinmarketplace.repository.CustomerRepository;
import com.grp4.tiffinmarketplace.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final ModelMapper modelMapper;

    @Transactional
    public CustomerDTO.Response register(CustomerDTO.RegisterRequest request) {
        if (customerRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("An account with this email already exists");
        }

        Customer customer = Customer.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build();

        return toResponse(customerRepository.save(customer));
    }

    public Map<String, Object> login(CustomerDTO.LoginRequest request) {
        Customer customer = customerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessRuleException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), customer.getPassword())) {
            throw new BusinessRuleException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(customer.getEmail(), "CUSTOMER", customer.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("customer", toResponse(customer));
        return result;
    }

    public CustomerDTO.Response getById(Long id) {
        return toResponse(findCustomerOrThrow(id));
    }

    public Customer findCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
    }

    private CustomerDTO.Response toResponse(Customer customer) {
        return modelMapper.map(customer, CustomerDTO.Response.class);
    }
}
