-- Script to fix the chapitre description column length issue
-- This will change the description column from varchar(255) to LONGTEXT

ALTER TABLE `chapitre` MODIFY `description` LONGTEXT;