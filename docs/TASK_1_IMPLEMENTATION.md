# Task 1: Thiết lập cấu trúc dự án và entities cơ bản

## Tổng quan
Task này cập nhật cấu trúc database và tạo các entities, DTOs cần thiết cho tính năng Product UI Enhancement.

## Các thay đổi đã thực hiện

### 1. Cập nhật Product Entity
**File:** `src/main/java/com/example/controller/model/Product.java`

**Các trường mới được thêm:**
- `stock` (Integer): Số lượng tồn kho
- `featured` (Boolean): Đánh dấu sản phẩm nổi bật cho trang chủ
- `flashSale` (Boolean): Đánh dấu sản phẩm flash sale
- `createdAt` (LocalDateTime): Thời gian tạo sản phẩm
- `updatedAt` (LocalDateTime): Thời gian cập nhật cuối
- `viewCount` (Integer): Số lượt xem sản phẩm
- `soldCount` (Integer): Số lượng đã bán
- `specifications` (String/TEXT): Thông số kỹ thuật dạng JSON
- `images` (List<ProductImage>): Danh sách hình ảnh bổ sung

**Indexes được thêm:**
- `idx_product_category`: Index trên category_id
- `idx_product_price`: Index trên price
- `idx_product_discount`: Index trên discount
- `idx_product_featured`: Index trên featured
- `idx_product_flash_sale`: Index trên flash_sale

**Lifecycle callbacks:**
- `@PrePersist`: Tự động set createdAt, updatedAt và các giá trị mặc định
- `@PreUpdate`: Tự động cập nhật updatedAt

### 2. Cập nhật Category Entity
**File:** `src/main/java/com/example/controller/model/Category.java`

**Các trường mới được thêm:**
- `displayName` (String): Tên hiển thị cho category
- `icon` (String): Icon path hoặc emoji
- `image` (String): Hình ảnh đại diện
- `displayOrder` (Integer): Thứ tự hiển thị
- `products` (List<Product>): Quan hệ one-to-many với Product

**Constraints:**
- `name` column được đánh dấu unique

### 3. Tạo ProductImage Entity
**File:** `src/main/java/com/example/controller/model/ProductImage.java`

Entity mới để lưu nhiều hình ảnh cho mỗi sản phẩm.

**Các trường:**
- `id` (Long): Primary key
- `product` (Product): Quan hệ many-to-one với Product
- `imagePath` (String): Đường dẫn hình ảnh
- `displayOrder` (Integer): Thứ tự hiển thị

**Cascade:** Khi xóa Product, tất cả ProductImage liên quan sẽ bị xóa (orphanRemoval = true)

### 4. Tạo DTO Classes

#### ProductFilter DTO
**File:** `src/main/java/com/example/controller/dto/ProductFilter.java`

DTO để lọc sản phẩm với các tiêu chí:
- `category`: Lọc theo danh mục
- `minPrice`, `maxPrice`: Lọc theo khoảng giá
- `promo`: Lọc theo khuyến mãi (flash-sale, discount, online-only)
- `sortBy`: Sắp xếp (price-asc, price-desc, newest, best-selling)
- `page`, `pageSize`: Phân trang

#### ProductSuggestion DTO
**File:** `src/main/java/com/example/controller/dto/ProductSuggestion.java`

DTO cho gợi ý tìm kiếm sản phẩm:
- `id`, `name`, `image`, `price`, `discount`, `category`
- Method `getDiscountedPrice()`: Tính giá sau giảm

#### ImageMetadata DTO
**File:** `src/main/java/com/example/controller/dto/ImageMetadata.java`

DTO chứa metadata của hình ảnh:
- `fileName`, `filePath`, `category`, `fileSize`, `mimeType`
- Method `inferCategoryFromFileName()`: Tự động suy ra category từ tên file

### 5. Database Migration Script
**File:** `src/main/resources/db/migration/V1__product_ui_enhancement_schema.sql`

Script SQL để cập nhật database schema (cho trường hợp cần migration thủ công):
- Thêm các cột mới vào bảng `products` và `categories`
- Tạo bảng `product_images`
- Tạo các indexes để tối ưu query performance

### 6. Cập nhật ProductService
**File:** `src/main/java/com/example/controller/service/ProductService.java`

Cập nhật method `updateProduct()` để xử lý các trường mới:
- discount, stock, featured, flashSale, specifications

## Database Schema

### Bảng products
```sql
CREATE TABLE products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DOUBLE NOT NULL,
    discount INT,
    image VARCHAR(255),
    category_id BIGINT,
    stock INT DEFAULT 0,
    featured BOOLEAN DEFAULT FALSE,
    flash_sale BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    view_count INT DEFAULT 0,
    sold_count INT DEFAULT 0,
    specifications TEXT,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);
```

### Bảng categories
```sql
CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(100),
    icon VARCHAR(255),
    image VARCHAR(255),
    display_order INT DEFAULT 0
);
```

### Bảng product_images
```sql
CREATE TABLE product_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    image_path VARCHAR(255) NOT NULL,
    display_order INT DEFAULT 0,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);
```

## Kiểm tra

### Compilation
Project đã được compile thành công:
```bash
./mvnw.cmd clean compile -DskipTests
```

**Kết quả:** BUILD SUCCESS

### Diagnostics
Tất cả các file Java mới và cập nhật đều không có lỗi compilation.

## Yêu cầu đã hoàn thành

✅ **Requirement 1.1**: Cấu trúc database hỗ trợ hiển thị sản phẩm với hình ảnh  
✅ **Requirement 2.1**: Hỗ trợ nhiều hình ảnh cho mỗi sản phẩm  
✅ **Requirement 3.4**: Cấu trúc để quản lý sản phẩm  
✅ **Requirement 4.1**: Cấu trúc để tích hợp hình ảnh  

## Các bước tiếp theo

Task 1 đã hoàn thành. Các task tiếp theo sẽ:
- Task 2: Triển khai ImageService và tích hợp hình ảnh
- Task 3: Triển khai ProductService và CategoryService với các phương thức nghiệp vụ mới
- Task 4: Triển khai ProductController với filtering và pagination

## Lưu ý

- Database schema sẽ tự động được cập nhật khi chạy application (do `spring.jpa.hibernate.ddl-auto=update`)
- Nếu cần migration thủ công, sử dụng script SQL trong `src/main/resources/db/migration/`
- Các trường mới đều có giá trị mặc định để tương thích với dữ liệu cũ
- ProductImage có cascade delete để tự động xóa khi Product bị xóa
