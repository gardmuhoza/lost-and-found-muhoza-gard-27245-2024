/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.service.impl;

import com.aptc.lostandfound.dto.FoundItemRequestDto;
import com.aptc.lostandfound.entity.FoundItem;
import com.aptc.lostandfound.entity.User;
import com.aptc.lostandfound.repository.FoundItemRepository;
import com.aptc.lostandfound.repository.UserRepository;
import com.aptc.lostandfound.service.FoundItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Service
public class FoundItemServiceImpl implements FoundItemService {

    @Autowired
    private FoundItemRepository foundItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public FoundItem createFoundItem(String userEmail, FoundItemRequestDto dto) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found"));

        FoundItem item = new FoundItem();
        item.setUserId(user.getId());
        item.setTitle(dto.getTitle());
        item.setDescription(dto.getDescription());
        item.setCategory(dto.getCategory());
        item.setLocation(dto.getLocation());
        item.setImageUrl(dto.getImageUrl());
        item.setFoundDate(dto.getFoundDate());
        item.setStorageLocation(dto.getStorageLocation());
        item.setStatus("pending");

        return foundItemRepository.save(item);
    }

    @Override
    public List<FoundItem> getAllFoundItems() {
        return foundItemRepository.findAll();
    }

    @Override
    public FoundItem getFoundItemById(Long id) {
        return foundItemRepository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Found item not found with id: " + id));
    }

    @Override
    public void deleteFoundItem(Long id, String userEmail) {
        FoundItem item = getFoundItemById(id);
        User user = userRepository.findByEmail(userEmail).orElseThrow();

        if (!item.getUserId().equals(user.getId()) && !user.isAdmin()) {
            throw new org.springframework.security.access.AccessDeniedException("You cannot delete this item");
        }
        foundItemRepository.delete(item);
    }

    @Override
    public FoundItem patchFoundItem(Long id, Map<String, Object> updates, String userEmail) {
        FoundItem item = getFoundItemById(id);
        User user = userRepository.findByEmail(userEmail).orElseThrow();
        if (!item.getUserId().equals(user.getId()) && !user.isAdmin()) {
            throw new org.springframework.security.access.AccessDeniedException("You cannot update this item");
        }
        Set<String> allowed = Set.of("title", "description", "category", "location", "imageUrl", "image_url", "foundDate", "found_date", "storageLocation", "storage_location");
        if (!allowed.containsAll(updates.keySet())) throw new IllegalArgumentException("Request contains unsupported fields");
        if (updates.containsKey("title")) item.setTitle(requiredText(updates.get("title"), "title"));
        if (updates.containsKey("description")) item.setDescription(text(updates.get("description"), "description"));
        if (updates.containsKey("category")) item.setCategory(requiredText(updates.get("category"), "category"));
        if (updates.containsKey("location")) item.setLocation(requiredText(updates.get("location"), "location"));
        if (has(updates, "imageUrl", "image_url")) item.setImageUrl(text(value(updates, "imageUrl", "image_url"), "image_url"));
        if (has(updates, "foundDate", "found_date")) item.setFoundDate(LocalDateTime.parse(requiredText(value(updates, "foundDate", "found_date"), "found_date")));
        if (has(updates, "storageLocation", "storage_location")) item.setStorageLocation(requiredText(value(updates, "storageLocation", "storage_location"), "storage_location"));
        return foundItemRepository.save(item);
    }

    private String requiredText(Object value, String field) {
        String result = text(value, field);
        if (result == null || result.isBlank()) throw new IllegalArgumentException(field + " must not be blank");
        return result;
    }

    private String text(Object value, String field) {
        if (value == null) return null;
        if (!(value instanceof String result)) throw new IllegalArgumentException(field + " must be a string");
        return result;
    }

    private boolean has(Map<String, Object> updates, String camel, String snake) {
        return updates.containsKey(camel) || updates.containsKey(snake);
    }

    private Object value(Map<String, Object> updates, String camel, String snake) {
        return updates.containsKey(camel) ? updates.get(camel) : updates.get(snake);
    }
}
