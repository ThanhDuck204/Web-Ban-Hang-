package com.example.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImageMetadata {
    private String fileName;
    private String filePath;
    private String category; // Suy ra từ tên file
    private Long fileSize;
    private String mimeType;

    public ImageMetadata(String fileName, String filePath) {
        this.fileName = fileName;
        this.filePath = filePath;
        this.category = inferCategoryFromFileName(fileName);
    }

    private String inferCategoryFromFileName(String fileName) {
        if (fileName == null) return "unknown";
        
        String lowerName = fileName.toLowerCase();
        if (lowerName.contains("iphone") || lowerName.contains("samsung") || 
            lowerName.contains("phone") || lowerName.contains("dien-thoai")) {
            return "phone";
        } else if (lowerName.contains("laptop") || lowerName.contains("macbook")) {
            return "laptop";
        } else if (lowerName.contains("watch") || lowerName.contains("dong-ho")) {
            return "watch";
        } else if (lowerName.contains("accessory") || lowerName.contains("phu-kien") ||
                   lowerName.contains("tai-nghe") || lowerName.contains("sac")) {
            return "accessory";
        }
        return "unknown";
    }
}
