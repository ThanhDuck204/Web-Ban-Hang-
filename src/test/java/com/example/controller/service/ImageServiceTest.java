package com.example.controller.service;

import com.example.controller.dto.ImageMetadata;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ImageServiceTest {

    @Autowired
    private ImageService imageService;

    @Test
    void testScanImageDirectory_shouldReturnImageList() {
        // When
        List<ImageMetadata> images = imageService.scanImageDirectory();
        
        // Then
        assertThat(images).isNotNull();
        assertThat(images).isNotEmpty();
        
        // Verify all images have required fields
        for (ImageMetadata image : images) {
            assertThat(image.getFileName()).isNotNull();
            assertThat(image.getFilePath()).isNotNull();
            assertThat(image.getCategory()).isNotNull();
        }
    }

    @Test
    void testGetAllImages_shouldReturnCachedImages() {
        // When
        List<ImageMetadata> images = imageService.getAllImages();
        
        // Then
        assertThat(images).isNotNull();
        assertThat(images).isNotEmpty();
    }

    @Test
    void testGetImagesByCategory_withValidCategory_shouldReturnFilteredImages() {
        // Given
        String category = "phone";
        
        // When
        List<ImageMetadata> images = imageService.getImagesByCategory(category);
        
        // Then
        assertThat(images).isNotNull();
        // All returned images should be in the requested category
        for (ImageMetadata image : images) {
            assertThat(image.getCategory()).isEqualTo(category);
        }
    }

    @Test
    void testGetImagesByCategory_withNullCategory_shouldReturnAllImages() {
        // When
        List<ImageMetadata> images = imageService.getImagesByCategory(null);
        
        // Then
        assertThat(images).isNotNull();
        assertThat(images).isEqualTo(imageService.getAllImages());
    }

    @Test
    void testGetImagesByCategory_withEmptyCategory_shouldReturnAllImages() {
        // When
        List<ImageMetadata> images = imageService.getImagesByCategory("");
        
        // Then
        assertThat(images).isNotNull();
        assertThat(images).isEqualTo(imageService.getAllImages());
    }

    @Test
    void testGetImagesByCategory_withUnknownCategory_shouldReturnEmptyList() {
        // Given
        String category = "nonexistent-category-xyz";
        
        // When
        List<ImageMetadata> images = imageService.getImagesByCategory(category);
        
        // Then
        assertThat(images).isNotNull();
        assertThat(images).isEmpty();
    }

    @Test
    void testGetPlaceholderImage_shouldReturnDefaultPath() {
        // When
        String placeholder = imageService.getPlaceholderImage();
        
        // Then
        assertThat(placeholder).isNotNull();
        assertThat(placeholder).isEqualTo("/images/placeholder.png");
    }

    @Test
    void testImageExists_withValidPath_shouldReturnTrue() {
        // Given - Get a real image from the scanned list
        List<ImageMetadata> images = imageService.getAllImages();
        assertThat(images).isNotEmpty();
        String validPath = images.get(0).getFilePath();
        
        // When
        boolean exists = imageService.imageExists(validPath);
        
        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void testImageExists_withInvalidPath_shouldReturnFalse() {
        // Given
        String invalidPath = "nonexistent/path/to/image.jpg";
        
        // When
        boolean exists = imageService.imageExists(invalidPath);
        
        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void testImageExists_withNullPath_shouldReturnFalse() {
        // When
        boolean exists = imageService.imageExists(null);
        
        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void testImageExists_withEmptyPath_shouldReturnFalse() {
        // When
        boolean exists = imageService.imageExists("");
        
        // Then
        assertThat(exists).isFalse();
    }

    @Test
    void testImageExists_withPlaceholderPath_shouldReturnTrue() {
        // Given
        String placeholderPath = imageService.getPlaceholderImage();
        
        // When
        boolean exists = imageService.imageExists(placeholderPath);
        
        // Then
        assertThat(exists).isTrue();
    }

    @Test
    void testGetImagePathOrPlaceholder_withValidPath_shouldReturnOriginalPath() {
        // Given
        List<ImageMetadata> images = imageService.getAllImages();
        assertThat(images).isNotEmpty();
        String validPath = images.get(0).getFilePath();
        
        // When
        String result = imageService.getImagePathOrPlaceholder(validPath);
        
        // Then
        assertThat(result).isEqualTo(validPath);
    }

    @Test
    void testGetImagePathOrPlaceholder_withInvalidPath_shouldReturnPlaceholder() {
        // Given
        String invalidPath = "nonexistent/image.jpg";
        
        // When
        String result = imageService.getImagePathOrPlaceholder(invalidPath);
        
        // Then
        assertThat(result).isEqualTo(imageService.getPlaceholderImage());
    }

    @Test
    void testGetAvailableCategories_shouldReturnCategorySet() {
        // When
        Set<String> categories = imageService.getAvailableCategories();
        
        // Then
        assertThat(categories).isNotNull();
        assertThat(categories).isNotEmpty();
    }

    @Test
    void testGetImagesByKeyword_withValidKeyword_shouldReturnMatchingImages() {
        // Given - Use a keyword that likely exists in filenames
        String keyword = "png";
        
        // When
        List<ImageMetadata> images = imageService.getImagesByKeyword(keyword);
        
        // Then
        assertThat(images).isNotNull();
        // All returned images should contain the keyword in filename
        for (ImageMetadata image : images) {
            assertThat(image.getFileName().toLowerCase()).contains(keyword.toLowerCase());
        }
    }

    @Test
    void testGetImagesByKeyword_withNullKeyword_shouldReturnAllImages() {
        // When
        List<ImageMetadata> images = imageService.getImagesByKeyword(null);
        
        // Then
        assertThat(images).isNotNull();
        assertThat(images).isEqualTo(imageService.getAllImages());
    }

    @Test
    void testGetImagesByKeyword_withEmptyKeyword_shouldReturnAllImages() {
        // When
        List<ImageMetadata> images = imageService.getImagesByKeyword("");
        
        // Then
        assertThat(images).isNotNull();
        assertThat(images).isEqualTo(imageService.getAllImages());
    }
}
