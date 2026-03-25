package com.watchdesk.controller;

import com.watchdesk.entity.CustomerPhoto;
import com.watchdesk.service.ActivityLogService;
import com.watchdesk.service.PhotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class PhotoController {

    private final PhotoService photoService;
    private final ActivityLogService activityLogService;

    @PostMapping("/api/customers/{customerId}/photos")
    public ResponseEntity<Map<String, Object>> upload(
            @PathVariable Long customerId,
            @RequestParam("file") MultipartFile file,
            Authentication auth) throws IOException {
        Long userId = (Long) auth.getCredentials();
        CustomerPhoto photo = photoService.uploadPhoto(customerId, file);

        activityLogService.log(userId, "UPLOAD_PHOTO", "customer_photo", photo.getId(),
                Map.of("customerId", customerId, "filename", photo.getOriginalFilename()));

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", photo.getId(),
                "originalFilename", photo.getOriginalFilename(),
                "fileSize", photo.getFileSize()
        ));
    }

    @GetMapping("/api/photos/{id}")
    public ResponseEntity<Resource> getPhoto(@PathVariable Long id) throws IOException {
        Resource resource = photoService.getPhoto(id);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(resource);
    }

    @DeleteMapping("/api/photos/{id}")
    public ResponseEntity<Void> deletePhoto(@PathVariable Long id, Authentication auth) throws IOException {
        Long userId = (Long) auth.getCredentials();
        photoService.deletePhoto(id);

        activityLogService.log(userId, "DELETE_PHOTO", "customer_photo", id, Map.of());

        return ResponseEntity.noContent().build();
    }
}
