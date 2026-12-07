/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.controller;

import com.aptc.lostandfound.dto.ApiResponse;
import com.aptc.lostandfound.dto.AdminUserResponseDto;
import com.aptc.lostandfound.dto.BanUserRequestDto;
import com.aptc.lostandfound.dto.AdminItemStatusRequestDto;
import com.aptc.lostandfound.entity.User;
import com.aptc.lostandfound.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @PatchMapping("/users/{id}")
    public ResponseEntity<ApiResponse<AdminUserResponseDto>> setUserBanStatus(@PathVariable Long id,
            @jakarta.validation.Valid @RequestBody BanUserRequestDto request, Authentication authentication) {
        User user = adminService.setUserBanned(id, request.getBanned(), authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(200, "User ban status updated successfully", AdminUserResponseDto.from(user)));
    }

    @PatchMapping("/items/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> setItemStatus(@PathVariable Long id,
            @jakarta.validation.Valid @RequestBody AdminItemStatusRequestDto request, Authentication authentication) {
        adminService.updateItemStatus(request.getType(), id, request.getStatus(), authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(200, "Item status updated successfully", Map.of("result", "Success")));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<AdminUserResponseDto>>> getAllUsers(Authentication authentication) {
        List<AdminUserResponseDto> users = adminService.getAllUsers(authentication.getName());
        ApiResponse<List<AdminUserResponseDto>> response = new ApiResponse<>(200, "Users retrieved successfully", users);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/users/{id}/ban")
    public ResponseEntity<ApiResponse<Map<String, String>>> toggleUserBan(@PathVariable Long id, Authentication authentication) {
        adminService.toggleUserBan(id, authentication.getName());
        ApiResponse<Map<String, String>> response = new ApiResponse<>(200, "User ban status updated successfully", Map.of("result", "Success"));
        return ResponseEntity.ok(response);
    }

    @PutMapping("/items/{itemType}/{id}/status")
    public ResponseEntity<ApiResponse<Map<String, String>>> updateItemStatus(
            @PathVariable String itemType,
            @PathVariable Long id,
            @RequestParam String status,
            Authentication authentication) {
        adminService.updateItemStatus(itemType, id, status, authentication.getName());
        ApiResponse<Map<String, String>> response = new ApiResponse<>(200, "Item status updated to " + status, Map.of("result", "Success"));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/reports")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemReports(Authentication authentication) {
        Map<String, Object> reportData = adminService.getSystemReports(authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(200, "System reports retrieved successfully", reportData));
    }
}
