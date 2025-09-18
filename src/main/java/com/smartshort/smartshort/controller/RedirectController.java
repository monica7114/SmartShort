// RedirectController.java
package com.smartshort.smartshort.controller;

import com.smartshort.smartshort.service.UrlShorteningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.smartshort.smartshort.model.UrlMapping;
import java.net.URI;

@RestController
public class RedirectController {

    @Autowired
    private UrlShorteningService urlShorteningService;

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirectToOriginalUrl(@PathVariable String shortCode) {
        try {
            String originalUrl = urlShorteningService.getOriginalUrl(shortCode);
            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(originalUrl))
                    .build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
    @GetMapping("/clicks/{shortCode}")
    public ResponseEntity<Integer> getClickCount(@PathVariable String shortCode) {
        UrlMapping mapping = urlShorteningService.getMappingByShortCode(shortCode);
        return ResponseEntity.ok(mapping.getClickCount());
    }

}
