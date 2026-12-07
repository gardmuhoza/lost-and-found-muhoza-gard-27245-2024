/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.service;

import com.aptc.lostandfound.dto.FoundItemRequestDto;
import com.aptc.lostandfound.entity.FoundItem;

import java.util.List;
import java.util.Map;

public interface FoundItemService {
    FoundItem createFoundItem(String userEmail, FoundItemRequestDto dto);
    List<FoundItem> getAllFoundItems();
    FoundItem getFoundItemById(Long id);
    void deleteFoundItem(Long id, String userEmail);
    FoundItem patchFoundItem(Long id, Map<String, Object> updates, String userEmail);
}
