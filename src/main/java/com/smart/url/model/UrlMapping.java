package com.smart.url.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@Table(name = "URL_MAPPING")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UrlMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 12)
    private String shortCode;

    @Column(nullable = false, length = 2048)
    private String originalUrl;

    private Instant createdAt;

    private Instant expiryAt;

    private Long hitCount;
}
