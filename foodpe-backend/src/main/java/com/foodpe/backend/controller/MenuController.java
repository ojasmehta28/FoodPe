package com.foodpe.backend.controller;

import com.foodpe.backend.dto.MenuRequestDTO;
import com.foodpe.backend.dto.MenuResponseDTO;
import com.foodpe.backend.model.Menu;
import com.foodpe.backend.model.Restaurant;
import com.foodpe.backend.repository.MenuRepository;
import com.foodpe.backend.repository.RestaurantRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/restaurants/{restaurantId}/menu")
public class MenuController {

    private final MenuRepository menuRepository;
    private final RestaurantRepository restaurantRepository;

    public MenuController(MenuRepository menuRepository, RestaurantRepository restaurantRepository) {
        this.menuRepository = menuRepository;
        this.restaurantRepository = restaurantRepository;
    }

    // POST /api/restaurants/{restaurantId}/menu
    @PostMapping
    public ResponseEntity<MenuResponseDTO> addMenuItem(@PathVariable Long restaurantId,
                                                       @RequestBody MenuRequestDTO dto) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        Menu menu = new Menu(dto.getItemName(), dto.getDescription(), dto.getPrice(), restaurant);
        Menu saved = menuRepository.save(menu);

        return ResponseEntity.ok(new MenuResponseDTO(
                saved.getId(),
                saved.getItemName(),
                saved.getDescription(),
                saved.getPrice(),
                restaurantId
        ));
    }

    // GET /api/restaurants/{restaurantId}/menu
    @GetMapping
    public ResponseEntity<List<MenuResponseDTO>> getMenu(@PathVariable Long restaurantId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        List<MenuResponseDTO> menuList = menuRepository.findByRestaurant(restaurant).stream()
                .map(m -> new MenuResponseDTO(
                        m.getId(),
                        m.getItemName(),
                        m.getDescription(),
                        m.getPrice(),
                        restaurantId
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(menuList);
    }

    // PUT /api/restaurants/{restaurantId}/menu/{menuId}
    @PutMapping("/{menuId}")
    public ResponseEntity<MenuResponseDTO> updateMenuItem(
            @PathVariable Long restaurantId,
            @PathVariable Long menuId,
            @RequestBody MenuRequestDTO dto) {

        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RuntimeException("Restaurant not found"));

        Menu existingMenu = menuRepository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu item not found"));

        existingMenu.setItemName(dto.getItemName());
        existingMenu.setDescription(dto.getDescription());
        existingMenu.setPrice(dto.getPrice());
        existingMenu.setRestaurant(restaurant);

        Menu updated = menuRepository.save(existingMenu);

        return ResponseEntity.ok(new MenuResponseDTO(
                updated.getId(),
                updated.getItemName(),
                updated.getDescription(),
                updated.getPrice(),
                restaurantId
        ));
    }

    // DELETE /api/restaurants/{restaurantId}/menu/{menuId}
    @DeleteMapping("/{menuId}")
    public ResponseEntity<String> deleteMenuItem(@PathVariable Long restaurantId,
                                                 @PathVariable Long menuId) {
        menuRepository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu item not found"));

        menuRepository.deleteById(menuId);
        return ResponseEntity.ok("Menu item deleted successfully");
    }
}
