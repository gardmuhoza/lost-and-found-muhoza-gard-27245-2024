/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.controller;

import com.aptc.lostandfound.dto.ApiResponse;
import com.aptc.lostandfound.entity.FoundItem;
import com.aptc.lostandfound.entity.LostItem;
import com.aptc.lostandfound.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<?>>> searchItems(
            @RequestParam String type,
            @RequestParam(name = "string", required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(name = "start_date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(name = "end_date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<?> results = searchService.searchItems(type, keyword, location, startDate, endDate);
        return ResponseEntity.ok(new ApiResponse<>(200, "Search completed successfully", results));
    }

    @GetMapping("/lost-items")
    public ResponseEntity<ApiResponse<List<LostItem>>> searchLostItems(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String status) {
        List<LostItem> items = searchService.searchLostItems(keyword, category, location, status);
        ApiResponse<List<LostItem>> response = new ApiResponse<>(200, "Lost items search completed", items);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/found-items")
    public ResponseEntity<ApiResponse<List<FoundItem>>> searchFoundItems(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String status) {
        List<FoundItem> items = searchService.searchFoundItems(keyword, category, location, status);
        ApiResponse<List<FoundItem>> response = new ApiResponse<>(200, "Found items search completed", items);
        return ResponseEntity.ok(response);
    }
}
