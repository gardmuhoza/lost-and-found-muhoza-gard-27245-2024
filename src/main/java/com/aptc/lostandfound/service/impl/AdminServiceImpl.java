/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.service.impl;

import com.aptc.lostandfound.entity.FoundItem;
import com.aptc.lostandfound.entity.LostItem;
import com.aptc.lostandfound.entity.User;
import com.aptc.lostandfound.dto.AdminUserResponseDto;
import com.aptc.lostandfound.repository.FoundItemRepository;
import com.aptc.lostandfound.repository.LostItemRepository;
import com.aptc.lostandfound.repository.UserRepository;
import com.aptc.lostandfound.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LostItemRepository lostItemRepository;

    @Autowired
    private FoundItemRepository foundItemRepository;

    private void verifyAdmin(String email) {
        User admin = userRepository.findByEmail(email)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found"));
        if (!admin.isAdmin()) {
            throw new org.springframework.security.access.AccessDeniedException("Admin privileges required");
        }
    }

    @Override
    public List<AdminUserResponseDto> getAllUsers(String adminEmail) {
        verifyAdmin(adminEmail);
        return userRepository.findAll().stream()
                .map(AdminUserResponseDto::from)
                .toList();
    }

    @Override
    public void toggleUserBan(Long userId, String adminEmail) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found with id: " + userId));
        setUserBanned(userId, !user.isBanned(), adminEmail);
    }

    @Override
    public User setUserBanned(Long userId, boolean banned, String adminEmail) {
        verifyAdmin(adminEmail);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found with id: " + userId));
        user.setBanned(banned);
        return userRepository.save(user);
    }

    @Override
    public void updateItemStatus(String itemType, Long itemId, String status, String adminEmail) {
        verifyAdmin(adminEmail);
        if (status == null || !List.of("pending", "active", "claimed", "rejected", "approved").contains(status.toLowerCase())) {
            throw new IllegalArgumentException("Status must be pending, active, claimed, or rejected");
        }
        if ("approved".equalsIgnoreCase(status)) status = "active";
        if ("lost".equalsIgnoreCase(itemType)) {
            LostItem item = lostItemRepository.findById(itemId)
                    .orElseThrow(() -> new java.util.NoSuchElementException("Lost item not found"));
            item.setStatus(status);
            lostItemRepository.save(item);
        } else if ("found".equalsIgnoreCase(itemType)) {
            FoundItem item = foundItemRepository.findById(itemId)
                    .orElseThrow(() -> new java.util.NoSuchElementException("Found item not found"));
            item.setStatus(status);
            foundItemRepository.save(item);
        } else {
            throw new IllegalArgumentException("type must be lost or found");
        }
    }

    @Override
    public Map<String, Object> getSystemReports(String adminEmail) {
        verifyAdmin(adminEmail);
        long totalUsers = userRepository.count();
        long bannedUsers = userRepository.findAll().stream().filter(User::isBanned).count();
        long activeUsers = userRepository.findAll().stream().filter(user -> user.isVerified() && !user.isBanned()).count();
        long totalLostItems = lostItemRepository.count();
        long claimedLostItems = lostItemRepository.findAll().stream()
                .filter(item -> "claimed".equalsIgnoreCase(item.getStatus())).count();
        long totalFoundItems = foundItemRepository.count();
        long claimedFoundItems = foundItemRepository.findAll().stream()
                .filter(item -> "claimed".equalsIgnoreCase(item.getStatus())).count();
        return Map.of(
                "total_users", totalUsers,
                "active_users", activeUsers,
                "banned_users", bannedUsers,
                "total_lost_items", totalLostItems,
                "claimed_lost_items", claimedLostItems,
                "total_found_items", totalFoundItems,
                "claimed_found_items", claimedFoundItems
        );
    }
}
