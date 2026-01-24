package com.example.sroi.dto.proxy;

import jakarta.validation.constraints.NotBlank;

public class ProxyVersionCreateRequest {
    @NotBlank
    public String versionCode;
}
