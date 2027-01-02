package com.manacommunity.sports.legacy.support;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component("legacySportsMimeTypeDetector")
public class MimeTypeDetector {

    public String detect(MultipartFile file) {
        if (file == null) {
            return "application/octet-stream";
        }
        String ct = file.getContentType();
        if (ct != null && !ct.isBlank()) {
            return ct.toLowerCase();
        }
        String name = file.getOriginalFilename();
        if (name != null) {
            String lower = name.toLowerCase();
            if (lower.endsWith(".png")) return "image/png";
            if (lower.endsWith(".webp")) return "image/webp";
            if (lower.endsWith(".gif")) return "image/gif";
            if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        }
        return "image/jpeg";
    }

    public String toExtension(String mimeType) {
        if (mimeType == null) return "bin";
        return switch (mimeType.toLowerCase()) {
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            case "image/gif" -> "gif";
            case "image/jpeg", "image/jpg" -> "jpg";
            default -> "bin";
        };
    }
}
