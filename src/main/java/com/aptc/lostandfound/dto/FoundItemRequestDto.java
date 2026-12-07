/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FoundItemRequestDto {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank(message = "Category is required")
    private String category;

    @NotBlank(message = "Location is required")
    private String location;

    private String imageUrl;

    @NotNull(message = "Found date is required")
    private LocalDateTime foundDate;

    @NotBlank(message = "Storage location is required")
    private String storageLocation;
}