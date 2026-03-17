-- Migration script for Product UI Enhancement feature
-- This script updates the database schema with new fields and tables

-- Update categories table with new fields
ALTER TABLE categories 
ADD COLUMN IF NOT EXISTS display_name VARCHAR(100),
ADD COLUMN IF NOT EXISTS icon VARCHAR(255),
ADD COLUMN IF NOT EXISTS image VARCHAR(255),
ADD COLUMN IF NOT EXISTS display_order INT DEFAULT 0;

-- Make name column unique if not already
ALTER TABLE categories 
ADD CONSTRAINT uk_category_name UNIQUE (name);

-- Update products table with new fields
ALTER TABLE products
ADD COLUMN IF NOT EXISTS stock INT DEFAULT 0,
ADD COLUMN IF NOT EXISTS featured BOOLEAN DEFAULT FALSE,
ADD COLUMN IF NOT EXISTS flash_sale BOOLEAN DEFAULT FALSE,
ADD COLUMN IF NOT EXISTS created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
ADD COLUMN IF NOT EXISTS view_count INT DEFAULT 0,
ADD COLUMN IF NOT EXISTS sold_count INT DEFAULT 0,
ADD COLUMN IF NOT EXISTS specifications TEXT;

-- Change price column to DOUBLE if it's not already
ALTER TABLE products 
MODIFY COLUMN price DOUBLE NOT NULL;

-- Change description to TEXT type
ALTER TABLE products 
MODIFY COLUMN description TEXT;

-- Create product_images table
CREATE TABLE IF NOT EXISTS product_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    image_path VARCHAR(255) NOT NULL,
    display_order INT DEFAULT 0,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_product_category ON products(category_id);
CREATE INDEX IF NOT EXISTS idx_product_price ON products(price);
CREATE INDEX IF NOT EXISTS idx_product_discount ON products(discount);
CREATE INDEX IF NOT EXISTS idx_product_featured ON products(featured);
CREATE INDEX IF NOT EXISTS idx_product_flash_sale ON products(flash_sale);
CREATE INDEX IF NOT EXISTS idx_product_images_product ON product_images(product_id);
