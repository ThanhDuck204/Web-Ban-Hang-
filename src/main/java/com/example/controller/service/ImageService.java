package com.example.controller.service;

import com.example.controller.dto.ImageMetadata;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class ImageService {

    private static final String IMAGE_DIR = "Thegioididong.com - Điện thoại, Laptop, Phụ kiện, Đồng hồ chính hãng_files/";
    private static final String PLACEHOLDER_IMAGE = "/images/placeholder.png";
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    // Cache để lưu danh sách hình ảnh theo category
    private Map<String, List<ImageMetadata>> imageCache;
    private List<ImageMetadata> allImages;

    @PostConstruct
    public void init() {
        log.info("Initializing ImageService and scanning image directory...");
        imageCache = new HashMap<>();
        allImages = scanImageDirectory();
        
        // Phân loại hình ảnh theo category
        for (ImageMetadata image : allImages) {
            String category = image.getCategory();
            imageCache.computeIfAbsent(category, k -> new ArrayList<>()).add(image);
        }
        
        log.info("ImageService initialized. Found {} images in {} categories", 
                allImages.size(), imageCache.size());
        imageCache.forEach((category, images) -> 
            log.info("  Category '{}': {} images", category, images.size())
        );
    }

    /**
     * Quét thư mục hình ảnh và trả về danh sách tất cả file hình ảnh
     * Validates: Requirements 4.1
     */
    public List<ImageMetadata> scanImageDirectory() {
        List<ImageMetadata> images = new ArrayList<>();
        Path imageDir = Paths.get(IMAGE_DIR);
        
        if (!Files.exists(imageDir)) {
            log.warn("Image directory does not exist: {}", IMAGE_DIR);
            return images;
        }

        try (Stream<Path> paths = Files.walk(imageDir, 1)) {
            images = paths
                .filter(Files::isRegularFile)
                .filter(this::isImageFile)
                .map(this::createImageMetadata)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
            
            log.info("Scanned {} image files from directory: {}", images.size(), IMAGE_DIR);
        } catch (IOException e) {
            log.error("Error scanning image directory: {}", IMAGE_DIR, e);
        }

        return images;
    }

    /**
     * Lấy danh sách hình ảnh theo category
     * Validates: Requirements 4.2, 4.3
     */
    public List<ImageMetadata> getImagesByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return new ArrayList<>(allImages);
        }
        
        return imageCache.getOrDefault(category.toLowerCase(), new ArrayList<>());
    }

    /**
     * Lấy tất cả hình ảnh
     */
    public List<ImageMetadata> getAllImages() {
        return new ArrayList<>(allImages);
    }

    /**
     * Lấy hình ảnh theo từ khóa trong tên file
     */
    public List<ImageMetadata> getImagesByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>(allImages);
        }
        
        String lowerKeyword = keyword.toLowerCase();
        return allImages.stream()
            .filter(img -> img.getFileName().toLowerCase().contains(lowerKeyword))
            .collect(Collectors.toList());
    }

    /**
     * Trả về đường dẫn hình ảnh placeholder mặc định
     * Validates: Requirements 4.5
     */
    public String getPlaceholderImage() {
        return PLACEHOLDER_IMAGE;
    }

    /**
     * Kiểm tra hình ảnh có tồn tại không
     * Validates: Requirements 4.5
     */
    public boolean imageExists(String imagePath) {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            return false;
        }
        
        // Nếu là placeholder image, luôn trả về true
        if (PLACEHOLDER_IMAGE.equals(imagePath)) {
            return true;
        }
        
        // Kiểm tra file có tồn tại không
        Path path = Paths.get(imagePath);
        if (Files.exists(path)) {
            return true;
        }
        
        // Thử thêm IMAGE_DIR prefix nếu chưa có
        if (!imagePath.startsWith(IMAGE_DIR)) {
            path = Paths.get(IMAGE_DIR + imagePath);
            return Files.exists(path);
        }
        
        return false;
    }

    /**
     * Lấy đường dẫn hình ảnh, trả về placeholder nếu không tồn tại
     */
    public String getImagePathOrPlaceholder(String imagePath) {
        if (imageExists(imagePath)) {
            return imagePath;
        }
        return getPlaceholderImage();
    }

    /**
     * Lấy danh sách tất cả categories có sẵn
     */
    public Set<String> getAvailableCategories() {
        return new HashSet<>(imageCache.keySet());
    }

    // Helper methods

    private boolean isImageFile(Path path) {
        String fileName = path.getFileName().toString().toLowerCase();
        return SUPPORTED_EXTENSIONS.stream().anyMatch(fileName::endsWith);
    }

    private ImageMetadata createImageMetadata(Path path) {
        try {
            String fileName = path.getFileName().toString();
            String filePath = path.toString();
            long fileSize = Files.size(path);
            String mimeType = Files.probeContentType(path);
            
            ImageMetadata metadata = new ImageMetadata(fileName, filePath);
            metadata.setFileSize(fileSize);
            metadata.setMimeType(mimeType);
            
            return metadata;
        } catch (IOException e) {
            log.error("Error creating metadata for file: {}", path, e);
            return null;
        }
    }
}
