package com.example.sroi.dto.auth;

import com.example.sroi.domain.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// RegisterRequest 增加對專案的檢查
public class RegisterRequest {
    @NotBlank public String username;
    @NotBlank public String password;
    @NotNull public Role role;

    // 如果是助理，這一定要傳入一個存在的 ID
    public Long projectId;
}