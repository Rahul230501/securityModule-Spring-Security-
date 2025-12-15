package com.auth.backend.authentication.dtos;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        long expireIn,
        String tokenType,
        UserDto userDto
) {

    public static TokenResponse of(  String accessToken, String refreshToken, long expireIn, UserDto userDto){
        return new TokenResponse(accessToken, refreshToken, expireIn, "Bearer", userDto);
    }
}
