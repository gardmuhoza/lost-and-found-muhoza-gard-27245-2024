/*
 * Author: Gard Rwanda Muhozi
 */
package com.aptc.lostandfound.dto;

import com.aptc.lostandfound.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponseDto {
    private int status;
    private String message;
    private String token;
    private User data;
}
