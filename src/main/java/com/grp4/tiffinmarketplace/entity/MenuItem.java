package com.grp4.tiffinmarketplace.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "menu_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cook_id", nullable = false)
    @ToString.Exclude
    private Cook cook;

    // e.g. "Veg Thali", "Paneer Curry", "Chapati (4 pieces)"
    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private BigDecimal price;

    // How many portions the cook can prepare today. Decremented on each order.
    @Column(nullable = false)
    private Integer quantityAvailable;

    // The day this menu item is valid for
    @Column(nullable = false)
    private LocalDate menuDate;

    @Builder.Default
    private Boolean active = true;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
