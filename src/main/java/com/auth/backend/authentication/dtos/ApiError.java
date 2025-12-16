package com.auth.backend.authentication.dtos;

import java.time.OffsetDateTime;

public record ApiError(
        int status,
        String error,
        String massage,
        String path,
        OffsetDateTime timestamp
) {
    public static ApiError of(int status, String error,String massage,String path){
        return new ApiError(status, error, massage, path, OffsetDateTime.now());
    }
    public static ApiError of(int status, String error,String massage,String path,boolean dateTime){
        return new ApiError(status, error, massage, path, null);
    }
}
