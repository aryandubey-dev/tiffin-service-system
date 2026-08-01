package com.grp4.tiffinmarketplace.repository;

import com.grp4.tiffinmarketplace.entity.Cook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CookRepository extends JpaRepository<Cook, Long> {

    Optional<Cook> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Cook> findByActiveTrue();
}
