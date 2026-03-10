package com.FE_OrderService.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import java.util.List;

import com.FE_OrderService.model.Menu;
import com.FE_OrderService.repository.MenuRepository;

@RestController
@RequestMapping("/api/menu")
@RequiredArgsConstructor
public class MenuController {

    private final MenuRepository menuRepository;

    // ─── PUBLIC ───────────────────────────────────────────────────────────────

    @GetMapping("/all")
    public ResponseEntity<List<Menu>> getAllMenus() {
        return ResponseEntity.ok(menuRepository.findAllAvailable());
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<Menu>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(menuRepository.findByCategory(category));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Menu> getById(@PathVariable String id) {
        return menuRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ─── ADMIN ONLY ───────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<Menu> addMenuItem(@RequestBody Menu menu) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuRepository.save(menu));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Menu> updateMenuItem(@PathVariable String id,
                                               @RequestBody Menu menu) {
        if (!menuRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        menu.setId(id);
        return menuRepository.update(menu)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/availability")
    public ResponseEntity<Menu> toggleAvailability(@PathVariable String id,
                                                   @RequestParam boolean available) {
        if (!menuRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        return menuRepository.toggleAvailability(id, available)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenuItem(@PathVariable String id) {
        if (!menuRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        return menuRepository.deleteById(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}