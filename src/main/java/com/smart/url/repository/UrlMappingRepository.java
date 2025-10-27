package com.smart.url.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smart.url.model.UrlMapping;

public interface UrlMappingRepository extends JpaRepository<UrlMapping, Long> {

    <T> UrlMapping findByShortCode(String shortCode);
}
