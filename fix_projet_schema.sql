-- ================================================================
-- DATABASE SCHEMA FIX FOR PROJET TABLE
-- Fix for Data Truncation Error: "Data too long for column 'description'"
-- ================================================================

-- 1. Update the description column to TEXT to handle longer descriptions
ALTER TABLE `projet` MODIFY COLUMN `description` TEXT;

-- 2. Add missing audit columns from AuditableEntity
-- These columns are required by the AuditableEntity base class

-- Basic audit fields
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `created_by` VARCHAR(255) DEFAULT NULL COMMENT 'User who created the record';
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `created_date` DATETIME(6) DEFAULT NULL COMMENT 'Timestamp when record was created';
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `modified_by` VARCHAR(255) DEFAULT NULL COMMENT 'User who last modified the record';
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `modified_date` DATETIME(6) DEFAULT NULL COMMENT 'Timestamp when record was last modified';

-- Soft delete support
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `is_deleted` BOOLEAN NOT NULL DEFAULT FALSE COMMENT 'Soft delete flag';
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `deleted_date` DATETIME(6) DEFAULT NULL COMMENT 'Timestamp when record was soft deleted';
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `deleted_by` VARCHAR(255) DEFAULT NULL COMMENT 'User who soft deleted the record';

-- Version control for optimistic locking
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `version` BIGINT NOT NULL DEFAULT 0 COMMENT 'Version for optimistic locking';

-- Additional audit metadata
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `last_modified_ip` VARCHAR(45) DEFAULT NULL COMMENT 'IP address of last modification';
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `last_modified_user_agent` VARCHAR(500) DEFAULT NULL COMMENT 'User agent of last modification';
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `last_modified_session_id` VARCHAR(255) DEFAULT NULL COMMENT 'Session ID of last modification';
ALTER TABLE `projet` ADD COLUMN IF NOT EXISTS `modification_reason` VARCHAR(1000) DEFAULT NULL COMMENT 'Reason for modification';

-- ================================================================
-- UPDATE EXISTING RECORDS WITH DEFAULT AUDIT VALUES
-- ================================================================

-- Update existing projects with default audit values to ensure consistency
UPDATE `projet` 
SET 
    `created_by` = COALESCE(`created_by`, 'SYSTEM'),
    `created_date` = COALESCE(`created_date`, NOW()),
    `is_deleted` = COALESCE(`is_deleted`, FALSE),
    `version` = COALESCE(`version`, 0)
WHERE `created_by` IS NULL OR `created_date` IS NULL OR `is_deleted` IS NULL OR `version` IS NULL;

-- ================================================================
-- CREATE INDEX FOR BETTER PERFORMANCE
-- ================================================================

-- Indexes for audit queries
CREATE INDEX IF NOT EXISTS `idx_projet_created_by` ON `projet` (`created_by`);
CREATE INDEX IF NOT EXISTS `idx_projet_created_date` ON `projet` (`created_date`);
CREATE INDEX IF NOT EXISTS `idx_projet_modified_by` ON `projet` (`modified_by`);
CREATE INDEX IF NOT EXISTS `idx_projet_modified_date` ON `projet` (`modified_date`);
CREATE INDEX IF NOT EXISTS `idx_projet_is_deleted` ON `projet` (`is_deleted`);
CREATE INDEX IF NOT EXISTS `idx_projet_version` ON `projet` (`version`);

-- Composite indexes for common queries
CREATE INDEX IF NOT EXISTS `idx_projet_active_not_deleted` ON `projet` (`is_active`, `is_deleted`);
CREATE INDEX IF NOT EXISTS `idx_projet_chef_active` ON `projet` (`chef_pro`, `is_active`, `is_deleted`);

-- ================================================================
-- VERIFICATION QUERIES
-- ================================================================

-- Verify the schema changes
DESCRIBE `projet`;

-- Check data consistency
SELECT 
    COUNT(*) as total_projects,
    SUM(CASE WHEN `is_deleted` = TRUE THEN 1 ELSE 0 END) as deleted_projects,
    SUM(CASE WHEN `is_active` = TRUE AND `is_deleted` = FALSE THEN 1 ELSE 0 END) as active_projects,
    MAX(LENGTH(`description`)) as max_description_length
FROM `projet`;

-- Sample projects with long descriptions
SELECT 
    `projectid`,
    `name`,
    LENGTH(`description`) as desc_length,
    LEFT(`description`, 100) as description_preview
FROM `projet` 
WHERE LENGTH(`description`) > 100
ORDER BY LENGTH(`description`) DESC;

-- ================================================================
-- NOTES
-- ================================================================
-- 1. The description field is now TEXT type, supporting up to 65,535 characters
-- 2. All AuditableEntity columns are now present in the database
-- 3. Indexes are added for better performance on audit queries
-- 4. Existing data is preserved and updated with default audit values
-- 5. The schema now matches the Spring Boot entity definition
-- ================================================================