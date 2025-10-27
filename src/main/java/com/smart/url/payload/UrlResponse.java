package com.smart.url.payload;


import java.time.Instant;

public record UrlResponse(
        String shortUrl,
        String originalUrl,
        Instant createdAt,
        Instant expiryAt,
        Long hitCount,
        String message
) {}

