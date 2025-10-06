package com.foodpe.backend.service;

import com.foodpe.backend.exception.ResourceNotFoundException;
import com.foodpe.backend.model.Menu;
import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.repository.MenuRepository;
import com.foodpe.backend.repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for handling all business logic related to Menu items.
 * This separates concerns from the MenuController.
 */
@Service
public class MenuService {

    @Autowired
    private MenuRepository menuRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    /**
     * Adds a new menu item to a specified restaurant's menu.
     * * @param restaurantId The ID of the restaurant.
     * @param menu The Menu object to save (assumed to contain item details).
     * @return The saved Menu object with generated ID.
     * @throws ResourceNotFoundException if the restaurant ID is invalid.
     */
    @Transactional
    public Menu addMenuItem(Long restaurantId, Menu menu) {
        // 1. Find the owning restaurant
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));
        
        // 2. Link the restaurant to the menu item
        menu.setRestaurant(restaurant);

        // 3. Save the menu item
        return menuRepository.save(menu);
    }

    /**
     * Retrieves the entire menu for a specific restaurant.
     * * @param restaurantId The ID of the restaurant.
     * @return A list of Menu items.
     * @throws ResourceNotFoundException if the restaurant ID is invalid.
     */
    public List<Menu> getMenu(Long restaurantId) {
        // 1. Find the owning restaurant (ensures the restaurant exists before querying)
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with ID: " + restaurantId));

        // 2. Fetch the menu items linked to that restaurant
        return menuRepository.findByRestaurant(restaurant);
    }

    /**
     * Updates an existing menu item.
     * * @param menuItemId The ID of the menu item to update.
     * @param updatedMenu The Menu object containing the new data.
     * @return The updated Menu object.
     * @throws ResourceNotFoundException if the menu item ID is invalid.
     */
    @Transactional
    public Menu updateMenuItem(Long menuItemId, Menu updatedMenu) {
        Menu existingMenu = menuRepository.findById(menuItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu Item not found with ID: " + menuItemId));

        // Update fields (excluding ID and the linked Restaurant)
        Optional.ofNullable(updatedMenu.getItemName()).ifPresent(existingMenu::setItemName);
        Optional.ofNullable(updatedMenu.getDescription()).ifPresent(existingMenu::setDescription);
        Optional.ofNullable(updatedMenu.getPrice()).ifPresent(existingMenu::setPrice);
        Optional.ofNullable(updatedMenu.getName()).ifPresent(existingMenu::setName);

        return menuRepository.save(existingMenu);
    }

    /**
     * Deletes a menu item by its ID.
     * * @param menuItemId The ID of the menu item to delete.
     * @throws ResourceNotFoundException if the menu item ID is invalid.
     */
    @Transactional
    public void deleteMenuItem(Long menuItemId) {
        if (!menuRepository.existsById(menuItemId)) {
            throw new ResourceNotFoundException("Menu Item not found with ID: " + menuItemId);
        }
        menuRepository.deleteById(menuItemId);
    }
}
