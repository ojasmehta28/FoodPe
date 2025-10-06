package com.foodpe.backend.controller;

import com.foodpe.backend.model.Menu;
import com.foodpe.backend.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing restaurant menus.
 * Delegates all business logic to MenuService.
 */
@RestController
@RequestMapping("/api/v1/menus")
public class MenuController {

    @Autowired
    private MenuService menuService;

    /**
     * POST /api/v1/menus/{restaurantId}
     * Adds a new menu item to a restaurant.
     */
    @PostMapping("/{restaurantId}")
    public ResponseEntity<Menu> addMenuItem(@PathVariable Long restaurantId, @RequestBody Menu menu) {
        Menu newMenuItem = menuService.addMenuItem(restaurantId, menu);
        return new ResponseEntity<>(newMenuItem, HttpStatus.CREATED);
    }

    /**
     * GET /api/v1/menus/{restaurantId}
     * Retrieves the complete menu for a specific restaurant.
     */
    @GetMapping("/{restaurantId}")
    public ResponseEntity<List<Menu>> getMenu(@PathVariable Long restaurantId) {
        List<Menu> menuItems = menuService.getMenu(restaurantId);
        return ResponseEntity.ok(menuItems);
    }

    /**
     * PUT /api/v1/menus/item/{menuItemId}
     * Updates an existing menu item.
     */
    @PutMapping("/item/{menuItemId}")
    public ResponseEntity<Menu> updateMenuItem(@PathVariable Long menuItemId, @RequestBody Menu menuDetails) {
        Menu updatedMenu = menuService.updateMenuItem(menuItemId, menuDetails);
        return ResponseEntity.ok(updatedMenu);
    }

    /**
     * DELETE /api/v1/menus/item/{menuItemId}
     * Deletes a menu item.
     */
    @DeleteMapping("/item/{menuItemId}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable Long menuItemId) {
        menuService.deleteMenuItem(menuItemId);
        return ResponseEntity.noContent().build();
    }
}
