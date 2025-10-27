package com.smart.url.config;

import org.hashids.Hashids;
import org.springframework.stereotype.Component;

@Component
public class ShortCodeGenerator {

    private final Hashids hashids = new Hashids("shortify-salt", 6);

    public String generate(Long id) {
        return hashids.encode(id);
    }


    public Long decode(String shortCode) {
        long[] decoded = hashids.decode(shortCode);
        if (decoded.length == 0) {
            return null;
        }
        return decoded[0];
    }
}

