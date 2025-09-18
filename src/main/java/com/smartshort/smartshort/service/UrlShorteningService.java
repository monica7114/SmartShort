package com.smartshort.smartshort.service;
import com.smartshort.smartshort.model.UrlMapping;
import com.smartshort.smartshort.repository.UrlMappingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.UUID;
import com.smartshort.smartshort.repository.UrlMappingRepository;
@Service
public class UrlShorteningService {
    @Autowired
    private UrlMappingRepository repository;

    public UrlMapping shortenUrl(String originalUrl, boolean customCodeRequired, String customCode) {
        String shortCode;

        if (customCodeRequired) {
            if (customCode == null || customCode.trim().isEmpty()) {
                throw new IllegalArgumentException("Custom code is required but not provided.");
            }

            if (repository.findByShortCode(customCode).isPresent()) {
                throw new IllegalArgumentException("Custom code already in use. Please choose another.");
            }

            shortCode = customCode;
        } else {
            shortCode = UUID.randomUUID().toString().substring(0, 6);
        }

        UrlMapping urlMapping = new UrlMapping();
        urlMapping.setOriginalUrl(originalUrl);
        urlMapping.setShortCode(shortCode);
        urlMapping.setCreatedAt(LocalDateTime.now());
        urlMapping.setClickCount(0);

        return repository.save(urlMapping);
    }


    public String getOriginalUrl(String shortCode) {
        UrlMapping mapping = repository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("Short URL not found"));

        // ✅ Increment click count (make sure your model has get/setClickCount())
        mapping.setClickCount(mapping.getClickCount() + 1);
        repository.save(mapping);

        return mapping.getOriginalUrl();
    }
    public UrlMapping getMappingByShortCode(String shortCode) {
        return repository.findByShortCode(shortCode)
                .orElseThrow(() -> new RuntimeException("Short URL not found"));
    }



}

