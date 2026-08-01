package com.grp4.tiffinmarketplace.repository;

import com.grp4.tiffinmarketplace.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByCustomerId(Long customerId);

    List<Subscription> findByCookId(Long cookId);

    List<Subscription> findByStatusAndEndDateGreaterThanEqual(Subscription.Status status, LocalDate today);
}
