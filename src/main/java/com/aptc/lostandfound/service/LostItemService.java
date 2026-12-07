/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.service;

import com.aptc.lostandfound.dto.LostItemRequestDto;
import com.aptc.lostandfound.entity.LostItem;

import java.util.List;
import java.util.Map;

public interface LostItemService {
    LostItem createLostItem(String userEmail, LostItemRequestDto dto);
    List<LostItem> getAllLostItems();
    LostItem getLostItemById(Long id);
    void deleteLostItem(Long id, String userEmail);
    LostItem patchLostItem(Long id, Map<String, Object> updates, String userEmail);
}
