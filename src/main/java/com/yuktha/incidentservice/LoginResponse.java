package com.yuktha.incidentservice;

public record LoginResponse(String token, UserResponse user) {
}