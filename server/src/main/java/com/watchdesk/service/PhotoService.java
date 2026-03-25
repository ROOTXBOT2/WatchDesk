package com.watchdesk.service;

import com.watchdesk.config.FileStorageConfig;
import com.watchdesk.entity.Customer;
import com.watchdesk.entity.CustomerPhoto;
import com.watchdesk.exception.ResourceNotFoundException;
import com.watchdesk.repository.CustomerPhotoRepository;
import com.watchdesk.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PhotoService {

    private final CustomerPhotoRepository photoRepository;
    private final CustomerRepository customerRepository;
    private final FileStorageConfig fileStorageConfig;

    @Value("${app.upload.max-width}")
    private int maxWidth;

    @Value("${app.upload.jpeg-quality}")
    private double jpegQuality;

    public CustomerPhoto uploadPhoto(Long customerId, MultipartFile file) throws IOException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("고객을 찾을 수 없습니다: " + customerId));

        String filename = UUID.randomUUID() + ".jpg";
        Path targetPath = fileStorageConfig.getUploadPath().resolve(filename);

        // Resize and compress
        Thumbnails.of(file.getInputStream())
                .size(maxWidth, maxWidth)
                .outputFormat("jpg")
                .outputQuality(jpegQuality)
                .toFile(targetPath.toFile());

        long fileSize = Files.size(targetPath);

        CustomerPhoto photo = CustomerPhoto.builder()
                .customer(customer)
                .filePath(filename)
                .originalFilename(file.getOriginalFilename())
                .fileSize((int) fileSize)
                .build();

        return photoRepository.save(photo);
    }

    public Resource getPhoto(Long photoId) throws IOException {
        CustomerPhoto photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new ResourceNotFoundException("사진을 찾을 수 없습니다: " + photoId));

        Path filePath = fileStorageConfig.getUploadPath().resolve(photo.getFilePath());
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists()) {
            throw new ResourceNotFoundException("파일을 찾을 수 없습니다: " + photo.getFilePath());
        }

        return resource;
    }

    public void deletePhoto(Long photoId) throws IOException {
        CustomerPhoto photo = photoRepository.findById(photoId)
                .orElseThrow(() -> new ResourceNotFoundException("사진을 찾을 수 없습니다: " + photoId));

        Path filePath = fileStorageConfig.getUploadPath().resolve(photo.getFilePath());
        Files.deleteIfExists(filePath);
        photoRepository.delete(photo);
    }

    public List<CustomerPhoto> getPhotosByCustomer(Long customerId) {
        return photoRepository.findByCustomerId(customerId);
    }
}
