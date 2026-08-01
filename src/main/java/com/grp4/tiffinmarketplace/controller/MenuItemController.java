package com.grp4.tiffinmarketplace.controller;

import com.grp4.tiffinmarketplace.dto.MenuItemDTO;
import com.grp4.tiffinmarketplace.service.MenuItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-items")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemService menuItemService;

    /**
     * Priya presses "Publish" on today's menu.
     * POST /api/menu-items/cooks/{cookId}
     */
    @PostMapping("/cooks/{cookId}")
    public ResponseEntity<MenuItemDTO.Response> publish(@PathVariable Long cookId,
                                                        @Valid @RequestBody MenuItemDTO.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuItemService.publish(cookId, request));
    }

    // Anita opens Priya's menu for today
    @GetMapping("/cooks/{cookId}/today")
    public ResponseEntity<List<MenuItemDTO.Response>> getTodaysMenu(@PathVariable Long cookId) {
        return ResponseEntity.ok(menuItemService.getTodaysMenuForCook(cookId));
    }

    @GetMapping("/cooks/{cookId}")
    public ResponseEntity<List<MenuItemDTO.Response>> getAllForCook(@PathVariable Long cookId) {
        return ResponseEntity.ok(menuItemService.getAllForCook(cookId));
    }
}
