package com.auth.backend.authentication.config;

public class AppConstant {

    public static final String[] allowedApi = {
            "/api/v1/auth/**",
            "/swagger-ui/**",
            "/v3/api-docs/**",
            "/swagger-ui.html"

    };
}
