/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.controller;

import com.aptc.lostandfound.dto.ApiResponse;
import com.aptc.lostandfound.dto.LostItemRequestDto;
import com.aptc.lostandfound.entity.LostItem;
import com.aptc.lostandfound.service.LostItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/lost-items")
public class LostItemController {

    @Autowired
    private LostItemService lostItemService;

    @PostMapping
    public ResponseEntity<ApiResponse<LostItem>> createLostItem(
            @Valid @RequestBody LostItemRequestDto dto,
            Authentication authentication) {
        String email = authentication.getName();
        LostItem createdItem = lostItemService.createLostItem(email, dto);
        ApiResponse<LostItem> response = new ApiResponse<>(201, "Lost item created successfully", createdItem);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<LostItem>>> getAllLostItems() {
        List<LostItem> items = lostItemService.getAllLostItems();
        ApiResponse<List<LostItem>> response = new ApiResponse<>(200, "Lost items retrieved successfully", items);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LostItem>> getLostItemById(@PathVariable Long id) {
        LostItem item = lostItemService.getLostItemById(id);
        ApiResponse<LostItem> response = new ApiResponse<>(200, "Lost item retrieved successfully", item);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteLostItem(
            @PathVariable Long id,
            Authentication authentication) {
        lostItemService.deleteLostItem(id, authentication.getName());
        ApiResponse<Map<String, String>> response = new ApiResponse<>(200, "Lost item deleted successfully", Map.of("result", "Success"));
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<LostItem>> updateLostItem(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates,
            Authentication authentication) {
        LostItem updatedItem = lostItemService.patchLostItem(id, updates, authentication.getName());
        ApiResponse<LostItem> response = new ApiResponse<>(200, "Lost item updated successfully", updatedItem);
        return ResponseEntity.ok(response);
    }
}
