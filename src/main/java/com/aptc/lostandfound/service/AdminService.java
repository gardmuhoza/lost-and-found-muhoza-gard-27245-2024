/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.service;

import com.aptc.lostandfound.dto.AdminUserResponseDto;
import com.aptc.lostandfound.entity.User;
import java.util.List;
import java.util.Map;

public interface AdminService {
    List<AdminUserResponseDto> getAllUsers(String adminEmail);
    void toggleUserBan(Long userId, String adminEmail);
    User setUserBanned(Long userId, boolean banned, String adminEmail);
    void updateItemStatus(String itemType, Long itemId, String status, String adminEmail);
    Map<String, Object> getSystemReports(String adminEmail);
}
