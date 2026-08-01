package com.grp4.tiffinmarketplace.repository;

import com.grp4.tiffinmarketplace.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByCookIdAndMenuDateAndActiveTrue(Long cookId, LocalDate menuDate);

    List<MenuItem> findByMenuDateAndActiveTrueAndQuantityAvailableGreaterThan(LocalDate menuDate, Integer minQty);

    List<MenuItem> findByCookId(Long cookId);
}
