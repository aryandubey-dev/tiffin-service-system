package com.grp4.tiffinmarketplace.service;

import com.grp4.tiffinmarketplace.dto.OrderDTO;
import com.grp4.tiffinmarketplace.entity.Cook;
import com.grp4.tiffinmarketplace.entity.Customer;
import com.grp4.tiffinmarketplace.entity.MenuItem;
import com.grp4.tiffinmarketplace.entity.Order;
import com.grp4.tiffinmarketplace.exception.BusinessRuleException;
import com.grp4.tiffinmarketplace.exception.ResourceNotFoundException;
import com.grp4.tiffinmarketplace.repository.OrderRepository;
import com.grp4.tiffinmarketplace.util.DistanceUtil;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final MenuItemService menuItemService;
    private final CookService cookService;
    private final ModelMapper modelMapper;

    /**
     * Anita places a one-time order. We check her delivery address falls
     * inside the cook's radius, reject with a friendly message if not,
     * otherwise decrement stock and save the order.
     */
    @Transactional
    public OrderDTO.Response placeOrder(OrderDTO.PlaceRequest request) {
        Customer customer = customerService.findCustomerOrThrow(request.getCustomerId());
        MenuItem menuItem = menuItemService.findMenuItemOrThrow(request.getMenuItemId());
        Cook cook = menuItem.getCook();

        if (!menuItem.getActive()) {
            throw new BusinessRuleException(menuItem.getName() + " is no longer available today");
        }

        double deliveryLat = request.getDeliveryLatitude() != null ? request.getDeliveryLatitude() : customer.getLatitude();
        double deliveryLng = request.getDeliveryLongitude() != null ? request.getDeliveryLongitude() : customer.getLongitude();
        String deliveryAddress = request.getDeliveryAddress() != null ? request.getDeliveryAddress() : customer.getAddress();

        if (!DistanceUtil.isWithinRadius(cook.getLatitude(), cook.getLongitude(), deliveryLat, deliveryLng, cook.getDeliveryRadiusKm())) {
            throw new BusinessRuleException(
                    "Sorry, delivery isn't available in that location. " + cook.getName() + " doesn't deliver this far yet.");
        }

        // Reduces quantityAvailable; throws BusinessRuleException if sold out
        menuItemService.decrementQuantity(menuItem.getId(), request.getQuantity());

        BigDecimal totalPrice = menuItem.getPrice().multiply(BigDecimal.valueOf(request.getQuantity()));

        Order order = Order.builder()
                .customer(customer)
                .cook(cook)
                .menuItem(menuItem)
                .quantity(request.getQuantity())
                .totalPrice(totalPrice)
                .deliveryAddress(deliveryAddress)
                .deliveryLatitude(deliveryLat)
                .deliveryLongitude(deliveryLng)
                .status(Order.Status.PLACED)
                .orderDate(LocalDate.now())
                .build();

        return toResponse(orderRepository.save(order));
    }

    /**
     * Priya's dashboard: today's orders in one clean list, e.g.
     * "Anita - Veg Thali x1", "Rahul - Paneer Curry x2".
     */
    public List<OrderDTO.Response> getTodaysOrdersForCook(Long cookId) {
        return orderRepository.findByCookIdAndOrderDate(cookId, LocalDate.now())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<OrderDTO.Response> getOrdersForCustomer(Long customerId) {
        return orderRepository.findByCustomerId(customerId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * Cook marks an order Prepared, then Delivered as it moves through the
     * kitchen and out the door.
     */
    @Transactional
    public OrderDTO.Response updateStatus(Long orderId, Order.Status newStatus) {
        Order order = findOrderOrThrow(orderId);
        order.setStatus(newStatus);
        return toResponse(orderRepository.save(order));
    }

    /**
     * Anita rates Priya 5 stars that evening. We store it on the order and
     * roll it into the cook's running average rating.
     */
    @Transactional
    public OrderDTO.Response rateOrder(Long orderId, OrderDTO.RatingRequest request) {
        Order order = findOrderOrThrow(orderId);

        if (order.getStatus() != Order.Status.DELIVERED) {
            throw new BusinessRuleException("You can only rate an order after it has been delivered");
        }
        if (order.getRating() != null) {
            throw new BusinessRuleException("This order has already been rated");
        }

        order.setRating(request.getRating());
        order.setReview(request.getReview());
        orderRepository.save(order);

        cookService.applyNewRating(order.getCook().getId(), request.getRating());

        return toResponse(order);
    }

    public Order findOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", id));
    }

    private OrderDTO.Response toResponse(Order order) {
        return OrderDTO.Response.builder()
                .id(order.getId())
                .customerId(order.getCustomer().getId())
                .customerName(order.getCustomer().getName())
                .cookId(order.getCook().getId())
                .cookName(order.getCook().getName())
                .menuItemId(order.getMenuItem().getId())
                .menuItemName(order.getMenuItem().getName())
                .quantity(order.getQuantity())
                .totalPrice(order.getTotalPrice())
                .deliveryAddress(order.getDeliveryAddress())
                .status(order.getStatus())
                .orderDate(order.getOrderDate())
                .rating(order.getRating())
                .review(order.getReview())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
