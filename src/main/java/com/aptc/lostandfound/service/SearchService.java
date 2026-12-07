/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.service;

import com.aptc.lostandfound.entity.FoundItem;
import com.aptc.lostandfound.entity.LostItem;

import java.util.List;
import java.time.LocalDateTime;

public interface SearchService {
    List<LostItem> searchLostItems(String keyword, String category, String location, String status);
    List<FoundItem> searchFoundItems(String keyword, String category, String location, String status);
    List<?> searchItems(String type, String keyword, String location, LocalDateTime startDate, LocalDateTime endDate);
}
