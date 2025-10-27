package com.smart.url.controller;

import com.smart.url.payload.UrlResponse;
import com.smart.url.service.UrlMappingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
public class UrlMappingController {

    private final UrlMappingService urlMappingService;

    // ================================
    // 🔹 Class-level constants
    // ================================
    private static final String MSG_REQUEST_RECEIVED = "Incoming request to shorten URL: {}";
    private static final String MSG_REDIRECT_REQUEST = "Incoming request for redirect with shortCode: {}";

    /**
     * 🔹 Generate a short URL
     *
     * Example:
     * POST /api/v1/url/shorten
     * {
     *     "url": "https://github.com/surajkumar"
     * }
     */
    @PostMapping("/shorten")
    public ResponseEntity<UrlResponse> createShortUrl(@RequestParam String url) {
        log.info(MSG_REQUEST_RECEIVED, url);
        return urlMappingService.generateShortCode(url);
    }

    /**
     * 🔹 Redirect to original URL
     *
     * Example:
     * GET /api/v1/url/{shortCode}
     */
    @GetMapping("/shortUrl")
    public ResponseEntity<?> redirect(@RequestParam String url) {
        log.info(MSG_REDIRECT_REQUEST, url);
        return urlMappingService.redirectToOriginalUrl(url);
    }
}
