/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.service.impl;

import com.aptc.lostandfound.dto.LostItemRequestDto;
import com.aptc.lostandfound.entity.LostItem;
import com.aptc.lostandfound.entity.User;
import com.aptc.lostandfound.repository.LostItemRepository;
import com.aptc.lostandfound.repository.UserRepository;
import com.aptc.lostandfound.service.LostItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Service
public class LostItemServiceImpl implements LostItemService {

    @Autowired
    private LostItemRepository lostItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public LostItem createLostItem(String userEmail, LostItemRequestDto dto) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new java.util.NoSuchElementException("User not found"));

        LostItem item = new LostItem();
        item.setUserId(user.getId());
        item.setTitle(dto.getTitle());
        item.setDescription(dto.getDescription());
        item.setCategory(dto.getCategory());
        item.setLocation(dto.getLocation());
        item.setImageUrl(dto.getImageUrl());
        item.setLostDate(dto.getLostDate());
        item.setStatus("pending");

        return lostItemRepository.save(item);
    }

    @Override
    public List<LostItem> getAllLostItems() {
        return lostItemRepository.findAll();
    }

    @Override
    public LostItem getLostItemById(Long id) {
        return lostItemRepository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Lost item not found with id: " + id));
    }

    @Override
    public void deleteLostItem(Long id, String userEmail) {
        LostItem item = getLostItemById(id);
        User user = userRepository.findByEmail(userEmail).orElseThrow();

        if (!item.getUserId().equals(user.getId()) && !user.isAdmin()) {
            throw new org.springframework.security.access.AccessDeniedException("You cannot delete this item");
        }
        lostItemRepository.delete(item);
    }

    @Override
    public LostItem patchLostItem(Long id, Map<String, Object> updates, String userEmail) {
        LostItem item = getLostItemById(id);
        User user = userRepository.findByEmail(userEmail).orElseThrow();
        if (!item.getUserId().equals(user.getId()) && !user.isAdmin()) {
            throw new org.springframework.security.access.AccessDeniedException("You cannot update this item");
        }
        Set<String> allowed = Set.of("title", "description", "category", "location", "imageUrl", "image_url", "lostDate", "lost_date");
        if (!allowed.containsAll(updates.keySet())) throw new IllegalArgumentException("Request contains unsupported fields");
        if (updates.containsKey("title")) item.setTitle(requiredText(updates.get("title"), "title"));
        if (updates.containsKey("description")) item.setDescription(text(updates.get("description"), "description"));
        if (updates.containsKey("category")) item.setCategory(requiredText(updates.get("category"), "category"));
        if (updates.containsKey("location")) item.setLocation(requiredText(updates.get("location"), "location"));
        if (has(updates, "imageUrl", "image_url")) item.setImageUrl(text(value(updates, "imageUrl", "image_url"), "image_url"));
        if (has(updates, "lostDate", "lost_date")) item.setLostDate(LocalDateTime.parse(requiredText(value(updates, "lostDate", "lost_date"), "lost_date")));
        return lostItemRepository.save(item);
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
