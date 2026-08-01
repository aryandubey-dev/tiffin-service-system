package com.grp4.tiffinmarketplace.controller;

import com.grp4.tiffinmarketplace.dto.CookDTO;
import com.grp4.tiffinmarketplace.service.CookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cooks")
@RequiredArgsConstructor
public class CookController {

    private final CookService cookService;

    @PostMapping("/register")
    public ResponseEntity<CookDTO.Response> register(@Valid @RequestBody CookDTO.RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cookService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody CookDTO.LoginRequest request) {
        return ResponseEntity.ok(cookService.login(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CookDTO.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(cookService.getById(id));
    }

    /**
     * GET /api/cooks/nearby?lat=19.1197&lng=72.8468
     * This is the home screen Anita sees: only cooks who deliver to her.
     */
    @GetMapping("/nearby")
    public ResponseEntity<List<CookDTO.Response>> findNearby(@RequestParam double lat, @RequestParam double lng) {
        return ResponseEntity.ok(cookService.findNearbyCooks(lat, lng));
    }
}
