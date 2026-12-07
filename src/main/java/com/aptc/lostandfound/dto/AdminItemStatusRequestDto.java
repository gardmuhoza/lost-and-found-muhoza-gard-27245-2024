/* Author: Gard Rwanda Muhozi */
package com.aptc.lostandfound.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AdminItemStatusRequestDto {
    @NotBlank
    private String type;
    @NotBlank
    private String status;
}
