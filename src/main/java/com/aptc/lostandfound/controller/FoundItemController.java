/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.controller;

import com.aptc.lostandfound.dto.ApiResponse;
import com.aptc.lostandfound.dto.FoundItemRequestDto;
import com.aptc.lostandfound.entity.FoundItem;
import com.aptc.lostandfound.service.FoundItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/found-items")
public class FoundItemController {

    @Autowired
    private FoundItemService foundItemService;

    @PostMapping
    public ResponseEntity<ApiResponse<FoundItem>> createFoundItem(
            @Valid @RequestBody FoundItemRequestDto dto,
            Authentication authentication) {
        String email = authentication.getName();
        FoundItem createdItem = foundItemService.createFoundItem(email, dto);
        ApiResponse<FoundItem> response = new ApiResponse<>(201, "Found item created successfully", createdItem);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<FoundItem>>> getAllFoundItems() {
        List<FoundItem> items = foundItemService.getAllFoundItems();
        ApiResponse<List<FoundItem>> response = new ApiResponse<>(200, "Found items retrieved successfully", items);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FoundItem>> getFoundItemById(@PathVariable Long id) {
        FoundItem item = foundItemService.getFoundItemById(id);
        ApiResponse<FoundItem> response = new ApiResponse<>(200, "Found item retrieved successfully", item);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteFoundItem(
            @PathVariable Long id,
            Authentication authentication) {
        foundItemService.deleteFoundItem(id, authentication.getName());
        ApiResponse<Map<String, String>> response = new ApiResponse<>(200, "Found item deleted successfully", Map.of("result", "Success"));
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<FoundItem>> updateFoundItem(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates,
            Authentication authentication) {
        FoundItem updatedItem = foundItemService.patchFoundItem(id, updates, authentication.getName());
        ApiResponse<FoundItem> response = new ApiResponse<>(200, "Found item updated successfully", updatedItem);
        return ResponseEntity.ok(response);
    }
}
