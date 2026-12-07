/* Author: Gard Rwanda Muhozi */
package com.aptc.lostandfound.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BanUserRequestDto {
    @NotNull
    @JsonProperty("is_banned")
    private Boolean banned;
}
