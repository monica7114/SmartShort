package com.smartshort.smartshort.controller;

import com.smartshort.smartshort.model.UrlMapping;
import com.smartshort.smartshort.service.UrlShorteningService;
import org.springframework.beans.factory.annotation.Autowired;
import com.smartshort.smartshort.util.QRCodeGenerator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/url")
@CrossOrigin(origins = "http://localhost:3000")
public class UrlShorteningController {

    @Autowired
    private UrlShorteningService urlShorteningService;

    // POST: Create short URL
    @PostMapping("/shorten")
    public ResponseEntity<Map<String, String>> shortenUrl(@RequestBody Map<String, String> body) {
        String longUrl = body.get("longUrl");
        String customCode = body.get("customCode");  // optional field

        boolean customRequired = customCode != null && !customCode.trim().isEmpty();

        try {
            UrlMapping mapping = urlShorteningService.shortenUrl(longUrl, customRequired, customCode);
            String shortUrl = "http://localhost:8080/" + mapping.getShortCode();

            Map<String, String> response = new HashMap<>();
            response.put("shortUrl", shortUrl);

            try {
                String qrCodeBase64 = QRCodeGenerator.generateQRCodeImageBase64(shortUrl, 250, 250);
                response.put("qrCode", "data:image/png;base64," + qrCodeBase64);
            } catch (Exception e) {
                response.put("qrCode", "Error generating QR code");
            }

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            // custom code conflict or validation error
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        } catch (Exception e) {
            // generic error
            Map<String, String> error = new HashMap<>();
            error.put("error", "Something went wrong");
            return ResponseEntity.status(500).body(error);
        }
    }

}