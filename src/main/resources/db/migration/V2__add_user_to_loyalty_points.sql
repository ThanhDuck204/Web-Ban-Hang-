-- Migration: Add user_id column to loyalty_points table
-- This allows linking loyalty points to user accounts

ALTER TABLE loyalty_points
ADD COLUMN IF NOT EXISTS user_id BIGINT,
ADD CONSTRAINT fk_loyalty_points_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL;

-- Create index for faster lookups by user_id
CREATE INDEX IF NOT EXISTS idx_loyalty_points_user_id ON loyalty_points(user_id);
