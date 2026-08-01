package com.grp4.tiffinmarketplace.service;

import com.grp4.tiffinmarketplace.dto.MenuItemDTO;
import com.grp4.tiffinmarketplace.entity.Cook;
import com.grp4.tiffinmarketplace.entity.MenuItem;
import com.grp4.tiffinmarketplace.exception.ResourceNotFoundException;
import com.grp4.tiffinmarketplace.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final CookService cookService;
    private final ModelMapper modelMapper;

    /**
     * Priya presses "Publish": the item is saved and immediately visible to
     * every customer within her delivery radius.
     */
    @Transactional
    public MenuItemDTO.Response publish(Long cookId, MenuItemDTO.CreateRequest request) {
        Cook cook = cookService.findCookOrThrow(cookId);

        MenuItem item = MenuItem.builder()
                .cook(cook)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .quantityAvailable(request.getQuantityAvailable())
                .menuDate(request.getMenuDate() != null ? request.getMenuDate() : LocalDate.now())
                .active(true)
                .build();

        return toResponse(menuItemRepository.save(item));
    }

    public List<MenuItemDTO.Response> getTodaysMenuForCook(Long cookId) {
        return menuItemRepository.findByCookIdAndMenuDateAndActiveTrue(cookId, LocalDate.now())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<MenuItemDTO.Response> getAllForCook(Long cookId) {
        return menuItemRepository.findByCookId(cookId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public MenuItem findMenuItemOrThrow(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MenuItem", "id", id));
    }

    /**
     * Called whenever an order is placed for this item. Throws if there's
     * not enough left, e.g. Priya only made 30 Veg Thalis today.
     */
    @Transactional
    public void decrementQuantity(Long menuItemId, int quantityOrdered) {
        MenuItem item = findMenuItemOrThrow(menuItemId);

        if (item.getQuantityAvailable() < quantityOrdered) {
            throw new com.grp4.tiffinmarketplace.exception.BusinessRuleException(
                    "Only " + item.getQuantityAvailable() + " " + item.getName() + "(s) left today");
        }

        item.setQuantityAvailable(item.getQuantityAvailable() - quantityOrdered);
        if (item.getQuantityAvailable() == 0) {
            item.setActive(false);
        }
        menuItemRepository.save(item);
    }

    private MenuItemDTO.Response toResponse(MenuItem item) {
        MenuItemDTO.Response dto = modelMapper.map(item, MenuItemDTO.Response.class);
        dto.setCookId(item.getCook().getId());
        dto.setCookName(item.getCook().getName());
        return dto;
    }
}
