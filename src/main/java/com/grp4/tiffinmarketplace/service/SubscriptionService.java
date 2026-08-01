package com.grp4.tiffinmarketplace.service;

import com.grp4.tiffinmarketplace.dto.SubscriptionDTO;
import com.grp4.tiffinmarketplace.entity.Customer;
import com.grp4.tiffinmarketplace.entity.MenuItem;
import com.grp4.tiffinmarketplace.entity.Subscription;
import com.grp4.tiffinmarketplace.exception.BusinessRuleException;
import com.grp4.tiffinmarketplace.exception.ResourceNotFoundException;
import com.grp4.tiffinmarketplace.repository.SubscriptionRepository;
import com.grp4.tiffinmarketplace.util.DistanceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final CustomerService customerService;
    private final MenuItemService menuItemService;

    /**
     * Anita chooses a monthly subscription (e.g. Mon-Fri for 30 days)
     * instead of ordering every day. We just persist the schedule here;
     * a scheduled job can later walk active subscriptions each morning
     * and auto-generate that day's Order.
     */
    @Transactional
    public SubscriptionDTO.Response create(SubscriptionDTO.CreateRequest request) {
        Customer customer = customerService.findCustomerOrThrow(request.getCustomerId());
        MenuItem menuItem = menuItemService.findMenuItemOrThrow(request.getMenuItemId());
        var cook = menuItem.getCook();

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessRuleException("End date cannot be before start date");
        }

        double deliveryLat = request.getDeliveryLatitude() != null ? request.getDeliveryLatitude() : customer.getLatitude();
        double deliveryLng = request.getDeliveryLongitude() != null ? request.getDeliveryLongitude() : customer.getLongitude();
        String deliveryAddress = request.getDeliveryAddress() != null ? request.getDeliveryAddress() : customer.getAddress();

        if (!DistanceUtil.isWithinRadius(cook.getLatitude(), cook.getLongitude(), deliveryLat, deliveryLng, cook.getDeliveryRadiusKm())) {
            throw new BusinessRuleException(
                    "Sorry, delivery isn't available in that location for a subscription with " + cook.getName());
        }

        Subscription subscription = Subscription.builder()
                .customer(customer)
                .cook(cook)
                .menuItem(menuItem)
                .activeDays(request.getActiveDays())
                .mealType(request.getMealType() != null ? request.getMealType() : Subscription.MealType.LUNCH)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .deliveryAddress(deliveryAddress)
                .deliveryLatitude(deliveryLat)
                .deliveryLongitude(deliveryLng)
                .status(Subscription.Status.ACTIVE)
                .build();

        return toResponse(subscriptionRepository.save(subscription));
    }

    public List<SubscriptionDTO.Response> getForCustomer(Long customerId) {
        return subscriptionRepository.findByCustomerId(customerId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // Powers the cook dashboard entry: "Sneha - Subscription Meal"
    public List<SubscriptionDTO.Response> getForCook(Long cookId) {
        return subscriptionRepository.findByCookId(cookId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional
    public SubscriptionDTO.Response cancel(Long id) {
        Subscription subscription = findOrThrow(id);
        subscription.setStatus(Subscription.Status.CANCELLED);
        return toResponse(subscriptionRepository.save(subscription));
    }

    // Called by a scheduled job (or manually) to find who's due for delivery today
    public List<Subscription> getActiveSubscriptionsDueToday() {
        LocalDate today = LocalDate.now();
        return subscriptionRepository.findByStatusAndEndDateGreaterThanEqual(Subscription.Status.ACTIVE, today)
                .stream()
                .filter(s -> !s.getStartDate().isAfter(today))
                .filter(s -> s.getActiveDays().contains(today.getDayOfWeek()))
                .collect(Collectors.toList());
    }

    public Subscription findOrThrow(Long id) {
        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription", "id", id));
    }

    private SubscriptionDTO.Response toResponse(Subscription s) {
        return SubscriptionDTO.Response.builder()
                .id(s.getId())
                .customerId(s.getCustomer().getId())
                .customerName(s.getCustomer().getName())
                .cookId(s.getCook().getId())
                .cookName(s.getCook().getName())
                .menuItemId(s.getMenuItem().getId())
                .menuItemName(s.getMenuItem().getName())
                .activeDays(s.getActiveDays())
                .mealType(s.getMealType())
                .startDate(s.getStartDate())
                .endDate(s.getEndDate())
                .deliveryAddress(s.getDeliveryAddress())
                .status(s.getStatus())
                .build();
    }
}
