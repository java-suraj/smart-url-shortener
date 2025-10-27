package com.smart.url.service;

import com.smart.url.config.ShortCodeGenerator;
import com.smart.url.payload.UrlResponse;
import com.smart.url.model.UrlMapping;
import com.smart.url.repository.UrlMappingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.net.URL;
import java.time.Instant;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class UrlMappingService {

    private final ShortCodeGenerator shortCodeGenerator;
    private final UrlMappingRepository urlMappingRepository;

    @Value("${app.api-endpoint}")
    private String apiEndpoint;

    // ==========================
    // 🔹 Class-level constants
    // ==========================
    private static final String MSG_INVALID_URL = "Invalid URL provided";
    private static final String MSG_SUCCESS = "Short URL generated successfully";
    private static final String MSG_INTERNAL_ERROR = "Internal Server Error";
    private static final String MSG_SHORT_CODE_NOT_FOUND = "Short code not found";
    private static final String MSG_URL_EXPIRED = "Short URL has expired";
    private static final String MSG_REDIRECT_ERROR = "Error during redirect: ";

    private static final long EXPIRY_SECONDS = 86400L; // 1 day

    // ==========================
    // 🔹 Generate short URL
    // ==========================
    @Transactional
    public ResponseEntity<UrlResponse> generateShortCode(String url) {
        if (url == null || url.isBlank()) {
            log.warn("Invalid input URL");
            return ResponseEntity.badRequest().body(
                    new UrlResponse(null, null, null, null, 0L, MSG_INVALID_URL)
            );
        }

        try {
            log.info("Generating short code for URL: {}", url);
//            URL mailUrl = new URL(url);
//            String host = mailUrl.getHost();
            Instant now = Instant.now();
            UrlMapping mapping = UrlMapping.builder()
                    .originalUrl(url.trim())
                    .createdAt(now)
                    .expiryAt(now.plusSeconds(EXPIRY_SECONDS))
                    .hitCount(0L)
                    .build();

            mapping = urlMappingRepository.save(mapping);

            String shortCode = shortCodeGenerator.generate(mapping.getId());
            mapping.setShortCode(shortCode);
            urlMappingRepository.save(mapping);

            // ✅ Build short URL dynamically from app property
            String shortUrl = apiEndpoint + shortCode;

            log.info("Short URL generated successfully: {}", shortUrl);

            return ResponseEntity.ok(
                    new UrlResponse(shortUrl, mapping.getOriginalUrl(),
                            mapping.getCreatedAt(), mapping.getExpiryAt(),
                            mapping.getHitCount(), MSG_SUCCESS)
            );

        } catch (Exception e) {
            log.error("Error generating short code for URL: {}", url, e);
            return ResponseEntity.internalServerError().body(
                    new UrlResponse(null, url, null, null, 0L, MSG_INTERNAL_ERROR)
            );
        }
    }

    // ==========================
    // 🔹 Redirect logic
    // ==========================
    @Transactional
    public ResponseEntity<?> redirectToOriginalUrl(String shortCode) {
        log.info("Redirect request received for short code: {}", shortCode);

        try {

            if (shortCode == null || shortCode.isBlank()) {
                log.warn("Short code is null or blank");
                return ResponseEntity.badRequest().body(
                        new UrlResponse(null, null, null, null, 0L, MSG_SHORT_CODE_NOT_FOUND)
                );
            }

            shortCode = shortCodeGenerator.decode(shortCode) == null ? null : shortCode;
            log.info("Decoded short code: {}", shortCode);

            Optional<UrlMapping> optionalMapping =
                    Optional.ofNullable(urlMappingRepository.findByShortCode(shortCode));

            if (optionalMapping.isEmpty()) {
                log.warn("Short code not found: {}", shortCode);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                        new UrlResponse(null, null, null, null, 0L, MSG_SHORT_CODE_NOT_FOUND)
                );
            }

            UrlMapping mapping = optionalMapping.get();

            if (mapping.getExpiryAt() != null && mapping.getExpiryAt().isBefore(Instant.now())) {
                log.info("Short URL expired: {}", shortCode);
                return ResponseEntity.status(HttpStatus.GONE).body(
                        new UrlResponse(null, mapping.getOriginalUrl(),
                                mapping.getCreatedAt(), mapping.getExpiryAt(),
                                mapping.getHitCount(), MSG_URL_EXPIRED)
                );
            }

            mapping.setHitCount(mapping.getHitCount() + 1);
            urlMappingRepository.save(mapping);

            URI redirectUri = ServletUriComponentsBuilder
                    .fromUriString(mapping.getOriginalUrl())
                    .build(true)
                    .toUri();

            log.info("Redirecting short code [{}] -> {}", shortCode, mapping.getOriginalUrl());

            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(redirectUri)
                    .build();

        } catch (Exception e) {
            log.error("Redirect failed for short code: {}", shortCode, e);
            return ResponseEntity.internalServerError().body(
                    new UrlResponse(apiEndpoint + shortCode, null, null, null, 0L,
                            MSG_REDIRECT_ERROR + e.getMessage())
            );
        }
    }
}
