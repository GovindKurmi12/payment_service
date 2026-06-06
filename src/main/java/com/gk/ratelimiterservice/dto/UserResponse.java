package com.gk.ratelimiterservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse implements Serializable {
    private String userId;
    private String name;
    private String email;
    private int accountCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
