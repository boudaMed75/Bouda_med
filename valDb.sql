-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: 25 أغسطس 2025 الساعة 14:49
-- إصدار الخادم: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `bouda_med`
--

-- --------------------------------------------------------

--
-- بنية الجدول `audit_log`
--

CREATE TABLE `audit_log` (
  `id` bigint(20) NOT NULL,
  `action` enum('CREATE','DELETE','RESTORE','SOFT_DELETE','UPDATE') DEFAULT NULL,
  `changed_by` varchar(255) DEFAULT NULL,
  `entity_id` varchar(255) DEFAULT NULL,
  `entity_name` varchar(255) DEFAULT NULL,
  `ip_address` varchar(255) DEFAULT NULL,
  `new_values` text DEFAULT NULL,
  `old_values` text DEFAULT NULL,
  `timestamp` datetime(6) DEFAULT NULL,
  `user_agent` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `certificate_requests`
--

CREATE TABLE `certificate_requests` (
  `id` varchar(255) NOT NULL,
  `desired_expiration` datetime(6) DEFAULT NULL,
  `reason` varchar(255) DEFAULT NULL,
  `requested_at` datetime(6) DEFAULT NULL,
  `requested_permission` enum('FULL_ACCESS','READ_ONLY','READ_WRITE') DEFAULT NULL,
  `review_comments` varchar(255) DEFAULT NULL,
  `reviewed_at` datetime(6) DEFAULT NULL,
  `status` enum('APPROVED','PENDING','REJECTED') DEFAULT NULL,
  `encadrant_id` varchar(255) DEFAULT NULL,
  `module_id` varchar(255) DEFAULT NULL,
  `reviewed_by` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `certificate_requests`
--

INSERT INTO `certificate_requests` (`id`, `desired_expiration`, `reason`, `requested_at`, `requested_permission`, `review_comments`, `reviewed_at`, `status`, `encadrant_id`, `module_id`, `reviewed_by`) VALUES
('06c8695d-c3ca-478a-98de-8ea65560a551', '2025-09-22 14:12:54.000000', 'bonjour je suis bouda med ', '2025-08-23 14:12:54.000000', 'READ_ONLY', NULL, '2025-08-23 14:46:23.000000', 'APPROVED', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '66ab124a-82c7-45e7-9976-0a59bee88a20', '5b028fae-2103-45d0-96c2-11c19feff86c'),
('216fce2f-7cc0-4958-851e-9ea5b1ceeb58', '2025-09-21 12:08:58.000000', 'je veux gerer mon module aww ', '2025-08-22 12:08:58.000000', 'FULL_ACCESS', NULL, '2025-08-22 12:10:31.000000', 'APPROVED', '039ba269-3f11-4fc1-8535-bda757717195', 'd9577e81-84c0-4990-b3ce-f04f2bd18da5', '5b028fae-2103-45d0-96c2-11c19feff86c'),
('379563cf-02f7-4b1d-9a31-bcc29f738682', '2025-09-20 21:09:28.000000', 'demande acces ', '2025-08-21 21:09:28.000000', 'READ_ONLY', NULL, '2025-08-21 21:09:57.000000', 'APPROVED', 'f3d46c8d-ff12-4476-9177-012f74c4f0c1', 'c60b0725-2ac3-49f0-aa95-37e7431d4dea', '5b028fae-2103-45d0-96c2-11c19feff86c'),
('ae44d2aa-6c29-4e99-a06d-ff2cdd1fd5a6', '2025-09-23 18:27:53.000000', 'demande ', '2025-08-24 18:27:53.000000', 'FULL_ACCESS', NULL, '2025-08-24 18:28:16.000000', 'APPROVED', '039ba269-3f11-4fc1-8535-bda757717195', 'd9577e81-84c0-4990-b3ce-f04f2bd18da5', '5b028fae-2103-45d0-96c2-11c19feff86c'),
('aff8e624-afca-420f-9752-05e155a2cda1', '2025-09-23 18:19:22.000000', 'demande acces au modules ', '2025-08-24 18:19:22.000000', 'FULL_ACCESS', NULL, '2025-08-24 18:20:24.000000', 'APPROVED', 'fee9a2f5-c3c5-4025-86e6-9502d6de354d', '3e6d9b30-4341-4752-a231-661cfb0810b0', '5b028fae-2103-45d0-96c2-11c19feff86c'),
('b4b72905-98b2-4744-a311-b5202a9bec2a', '2025-09-21 12:16:25.000000', 'demande acces', '2025-08-22 12:16:25.000000', 'READ_ONLY', NULL, '2025-08-22 12:17:03.000000', 'APPROVED', '95e01a59-4e56-44d4-afa7-9a48c99954f4', 'f7a1a79d-4762-41e7-b82c-08a3760ef65d', '5b028fae-2103-45d0-96c2-11c19feff86c'),
('c08195f5-8aee-4e3c-bb12-4e37b631546d', '2025-09-20 21:03:50.000000', 'demande acces au server', '2025-08-21 21:03:50.000000', 'FULL_ACCESS', NULL, '2025-08-21 21:06:51.000000', 'APPROVED', 'f3d46c8d-ff12-4476-9177-012f74c4f0c1', 'c60b0725-2ac3-49f0-aa95-37e7431d4dea', '5b028fae-2103-45d0-96c2-11c19feff86c');

-- --------------------------------------------------------

--
-- بنية الجدول `chapitre`
--

CREATE TABLE `chapitre` (
  `id` varchar(255) NOT NULL,
  `description` LONGTEXT DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `sous_module_id` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `chapitre`
--

INSERT INTO `chapitre` (`id`, `description`, `name`, `sous_module_id`) VALUES
('01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', 'chapitre ajoutre avec sccus ', 'un nouvelle chapitre', 'ad917cfa-b806-4dce-bbeb-728828c21829'),
('43e97305-7c34-4703-9d7f-613f67d3f071', 'chapitre', 'chapitre 2 ', '0c7a3030-6035-4a25-84a9-d11d1532f2d6'),
('589ab654-01e6-400e-a2d9-bf8f6fa13423', 'kdk\n', 'cha', 'e78fa80d-d290-4a90-995b-702712ec8231'),
('610d61b5-e010-4217-8931-c56455400dd1', 'react 1 ', 'react 1', '0c7a3030-6035-4a25-84a9-d11d1532f2d6'),
('9bc2b26a-7006-4bcf-9469-81b897d7851b', 'react', 'react.js', 'b678d1d7-e76d-4a5a-a16c-0ea80b87c1be'),
('9ecd129a-4682-4a41-be1d-cd0d381864e8', 'un premier chapite', 'premier chapitre ', '187f9775-a569-4517-b274-2b505540b5fb'),
('d9be0ec0-e107-4d76-978e-ad78be70c9af', 'bonjoue \n', 'une chapitre aditatatif ', '35ecfd6b-5abf-47ae-b8ac-0f153a088d61'),
('fea49d00-fc9e-46c9-8310-61d344257217', 'java script for begening ', 'java script', 'ad917cfa-b806-4dce-bbeb-728828c21829');

-- --------------------------------------------------------

--
-- بنية الجدول `demande_en`
--

CREATE TABLE `demande_en` (
  `id` varchar(255) NOT NULL,
  `acceptation` bit(1) DEFAULT NULL,
  `date_acceptation` datetime(6) DEFAULT NULL,
  `date_demande` datetime(6) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `titre` varchar(255) DEFAULT NULL,
  `type_demande` tinyint(4) DEFAULT NULL,
  `renion_id` varchar(255) DEFAULT NULL,
  `module_id` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `demande_en`
--

INSERT INTO `demande_en` (`id`, `acceptation`, `date_acceptation`, `date_demande`, `description`, `titre`, `type_demande`, `renion_id`, `module_id`) VALUES
('a2ddb013-0c26-4752-b1e4-30baa2d8f0ed', NULL, NULL, '2025-08-23 18:15:51.000000', 'renion jjejrjjr ', 'je veux demande un demande pour le renions ', 1, 'be2871d2-2d72-4769-83dd-fe4f4274e56d', '66ab124a-82c7-45e7-9976-0a59bee88a20'),
('d5a60d5f-82a2-40be-84f8-c9a5e8cb3174', NULL, NULL, '2025-08-25 12:10:04.000000', 'detaills djdjfjfj', 'demande encadrament ', 1, '09ba960e-0e36-44f8-90b2-275b06f30731', '66ab124a-82c7-45e7-9976-0a59bee88a20'),
('fe6d95e6-81c9-43de-a1d4-93f47d8e8971', NULL, NULL, '2025-08-25 12:08:00.000000', 'ajouter des services pour api ', 'demnader un renion', 1, 'e7ac0cfd-a5ca-4da9-928f-66288f096806', '66ab124a-82c7-45e7-9976-0a59bee88a20');

-- --------------------------------------------------------

--
-- بنية الجدول `demande_renion`
--

CREATE TABLE `demande_renion` (
  `id` bigint(20) NOT NULL,
  `content` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `sous_module_id` varchar(255) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `emploi`
--

CREATE TABLE `emploi` (
  `id` bigint(20) NOT NULL,
  `content` varchar(255) DEFAULT NULL,
  `heure` varchar(255) DEFAULT NULL,
  `jour` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `emploi_seq`
--

CREATE TABLE `emploi_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `emploi_seq`
--

INSERT INTO `emploi_seq` (`next_val`) VALUES
(1);

-- --------------------------------------------------------

--
-- بنية الجدول `encadrants`
--

CREATE TABLE `encadrants` (
  `id` varchar(255) NOT NULL,
  `code` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `is_active` bit(1) DEFAULT NULL,
  `nom` varchar(255) DEFAULT NULL,
  `pass_word` varchar(255) DEFAULT NULL,
  `prenom` varchar(255) DEFAULT NULL,
  `profil_img` varchar(255) DEFAULT NULL,
  `role` enum('ADMIN','USER') DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `encadrants`
--

INSERT INTO `encadrants` (`id`, `code`, `email`, `is_active`, `nom`, `pass_word`, `prenom`, `profil_img`, `role`) VALUES
('039ba269-3f11-4fc1-8535-bda757717195', 'USR005', 'user5@company.com', b'1', 'User5', '$2a$10$xGJysCcyfaxabPe9..twOOyDoikrAAR0R//phy2l2T96wHJFJscxG', 'Test5', NULL, 'USER'),
('112f1603-1a75-40b3-b072-c49dee624304', 'USR0010', 'user10@company.com', b'1', 'User10', '$2a$10$BHtD204k5s5rzmUPSnaJ8eoH5FjsBPqtUFfjDnYWsByCgc0FrgQQe', 'Test10', NULL, 'USER'),
('327bd057-578f-440a-bfcb-7bd7b0d8eb1b', 'USR003', 'user3@company.com', b'1', 'User3', '$2a$10$YceIBVLSF9I0gUZT47jW.OQC3HrmBxnrHs2dbtk5ELj1mNBSNd1s2', 'Test3', NULL, 'USER'),
('3f9f5314-064b-4713-a8f0-8fedb5a05db6', 'USR008', 'user8@company.com', b'1', 'User8', '$2a$10$jzpBTRXb.rE9C3rWVews2uxxydGbafSrg.Y3WwG0FZ3I7lWi3ffE6', 'Test8', NULL, 'USER'),
('5b028fae-2103-45d0-96c2-11c19feff86c', 'USR004', 'user4@company.com', b'1', 'User4', '$2a$10$FVGIirck6d2Yjjp05dKfO.PMSIFqurOweWeMyDk7gKkg33I9QoBEy', 'Test4', NULL, 'USER'),
('72a06627-6a2d-46b3-8d49-045145038d3d', 'ADM001', 'boudamohamed060@gmail.com', b'1', 'Admin', '$2a$10$oA7ex5/VkcU5dWj2.kYAGOYJ/W4ZqkTeya0nsEyHVaV3liZmk5o5.', 'System', NULL, 'ADMIN'),
('95e01a59-4e56-44d4-afa7-9a48c99954f4', 'USR007', 'user7@company.com', b'1', 'User7', '$2a$10$kjDYNerwnsnqkfO9ufTYDOZsWcao4XWUKWDKT/XJCI8iGGg7sOplC', 'Test7', NULL, 'USER'),
('c32b4e18-72c0-4589-8956-0cd9858f73a6', 'USR009', 'user9@company.com', b'1', 'User9', '$2a$10$uKorGKqF4TUdKo/2m8RHguNLeWKyYP0Cn5BR3eQ8rnrgB4YBR0Vci', 'Test9', NULL, 'USER'),
('f3d46c8d-ff12-4476-9177-012f74c4f0c1', 'USR006', 'user6@company.com', b'1', 'User6', '$2a$10$cB/YRruws5nX6Ronl7HgsuobAg7YCHDfW1lWTl3c0iESsmrEpQgKq', 'Test6', NULL, 'USER'),
('f52ceb21-0239-408c-9ff4-906f31bb2fbc', 'USR001', 'user1@company.com', b'1', 'User1', '$2a$10$I19TgbuhA7H4hx6AIsBle.x8rHqAhYTm0P9XsjACS3nGiFkyIUbyu', 'Test1', NULL, 'USER'),
('fee9a2f5-c3c5-4025-86e6-9502d6de354d', 'USR002', 'user2@company.com', b'1', 'User2', '$2a$10$UIKUwiXr3mCsQiuziKbOCOXh7r6frNiffL5DybkTSeR.IepP9N6xO', 'Test2', NULL, 'USER');

-- --------------------------------------------------------

--
-- بنية الجدول `entity_audit_trail`
--

CREATE TABLE `entity_audit_trail` (
  `id` bigint(20) NOT NULL,
  `change_date` datetime(6) NOT NULL,
  `changed_by` varchar(255) NOT NULL,
  `entity_id` varchar(255) NOT NULL,
  `entity_name` varchar(255) NOT NULL,
  `field_name` varchar(255) NOT NULL,
  `new_value` text DEFAULT NULL,
  `old_value` text DEFAULT NULL,
  `operation_type` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `location`
--

CREATE TABLE `location` (
  `id` bigint(20) NOT NULL,
  `date_ajout` datetime(6) DEFAULT NULL,
  `location` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `location_seq`
--

CREATE TABLE `location_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `location_seq`
--

INSERT INTO `location_seq` (`next_val`) VALUES
(1);

-- --------------------------------------------------------

--
-- بنية الجدول `mecanism_suivre`
--

CREATE TABLE `mecanism_suivre` (
  `id` varchar(255) NOT NULL,
  `date_finish` datetime(6) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `is_failed` bit(1) DEFAULT NULL,
  `is_finished` bit(1) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `result_id` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `modules`
--

CREATE TABLE `modules` (
  `id` varchar(255) NOT NULL,
  `code_module` varchar(255) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `end_date` datetime(6) DEFAULT NULL,
  `is_active` bit(1) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `note_mo` double DEFAULT NULL,
  `start_date` datetime(6) DEFAULT NULL,
  `type` varchar(255) DEFAULT NULL,
  `user_id` varchar(255) DEFAULT NULL,
  `project_id` varchar(255) DEFAULT NULL,
  `created_by` varchar(255) DEFAULT NULL,
  `created_date` datetime(6) DEFAULT NULL,
  `modified_by` varchar(255) DEFAULT NULL,
  `modified_date` datetime(6) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `modules`
--

INSERT INTO `modules` (`id`, `code_module`, `description`, `end_date`, `is_active`, `name`, `note_mo`, `start_date`, `type`, `user_id`, `project_id`, `created_by`, `created_date`, `modified_by`, `modified_date`) VALUES
('119e3298-a5dd-40d9-875e-ad2cbf3f8e9f', NULL, 'Node.js is a cross-platform, open-source JavaScript runtime environment that can run on Windows, Linux, Unix, macOS, and more. Node.js runs on the V8 JavaScript engine, and executes JavaScript code outside a web browser.\n', '2025-10-04 00:00:00.000000', NULL, 'Node.js advanced', 8, '2025-08-03 00:00:00.000000', NULL, '5b028fae-2103-45d0-96c2-11c19feff86c', '9217f54c-84f6-4518-91f1-d6cc7c029701', NULL, NULL, NULL, NULL),
('11d4ba7a-1099-4f6d-972c-296d789946b2', NULL, 'modules ', '2025-09-20 00:00:00.000000', b'1', 'modules ', 3, '2025-08-21 00:00:00.000000', NULL, '327bd057-578f-440a-bfcb-7bd7b0d8eb1b', '18f693f7-d212-4063-8e54-9390d145c75f', NULL, NULL, NULL, NULL),
('1a3a0a79-f6d8-4530-83ff-f4d2fed6cfda', NULL, 'Module Spring Boot encadré par Test3 User3', '2025-10-04 00:00:00.000000', NULL, 'Spring Boot', NULL, '2025-08-03 00:00:00.000000', NULL, '327bd057-578f-440a-bfcb-7bd7b0d8eb1b', '9217f54c-84f6-4518-91f1-d6cc7c029701', NULL, NULL, NULL, NULL),
('3e6d9b30-4341-4752-a231-661cfb0810b0', NULL, 'Module Flutter encadré par Test2 User2', '2025-10-04 00:00:00.000000', NULL, 'Flutter', NULL, '2025-08-03 00:00:00.000000', NULL, 'fee9a2f5-c3c5-4025-86e6-9502d6de354d', '9217f54c-84f6-4518-91f1-d6cc7c029701', NULL, NULL, NULL, NULL),
('5584967b-3e9f-4c24-863d-26c018857f8e', NULL, 'Module Laravel encadré par Test9 User9', '2025-10-04 00:00:00.000000', NULL, 'Laravel', NULL, '2025-08-03 00:00:00.000000', NULL, 'c32b4e18-72c0-4589-8956-0cd9858f73a6', '9217f54c-84f6-4518-91f1-d6cc7c029701', NULL, NULL, NULL, NULL),
('66ab124a-82c7-45e7-9976-0a59bee88a20', NULL, 'Module Django encadré par Test1 User1', '2025-10-04 00:00:00.000000', NULL, 'Django', NULL, '2025-08-03 00:00:00.000000', NULL, 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '9217f54c-84f6-4518-91f1-d6cc7c029701', NULL, NULL, NULL, NULL),
('7691519e-9cc3-45f9-a7e5-8c391cd406b3', NULL, 'Module Angular encadré par Test8 User8', '2025-10-04 00:00:00.000000', NULL, 'Angular', NULL, '2025-08-03 00:00:00.000000', NULL, '3f9f5314-064b-4713-a8f0-8fedb5a05db6', '9217f54c-84f6-4518-91f1-d6cc7c029701', NULL, NULL, NULL, NULL),
('c249a480-8ae7-43b2-b2d3-6d59d93a104c', NULL, 'Module PHP encadré par Test10 User10', '2025-10-04 00:00:00.000000', NULL, 'PHP', NULL, '2025-08-03 00:00:00.000000', NULL, '112f1603-1a75-40b3-b072-c49dee624304', '9217f54c-84f6-4518-91f1-d6cc7c029701', NULL, NULL, NULL, NULL),
('c60b0725-2ac3-49f0-aa95-37e7431d4dea', NULL, 'Module Symfony encadré par Test6 User6', '2025-10-04 00:00:00.000000', NULL, 'Symfony', NULL, '2025-08-03 00:00:00.000000', NULL, 'f3d46c8d-ff12-4476-9177-012f74c4f0c1', '9217f54c-84f6-4518-91f1-d6cc7c029701', NULL, NULL, NULL, NULL),
('d9577e81-84c0-4990-b3ce-f04f2bd18da5', NULL, 'Module React encadré par Test5 User5', '2025-10-04 00:00:00.000000', NULL, 'react.js', NULL, '2025-08-03 00:00:00.000000', NULL, '039ba269-3f11-4fc1-8535-bda757717195', '9217f54c-84f6-4518-91f1-d6cc7c029701', NULL, NULL, NULL, NULL),
('f7a1a79d-4762-41e7-b82c-08a3760ef65d', NULL, 'Module Vue.js encadré par Test7 User7', '2025-10-04 00:00:00.000000', NULL, 'Vue.js', NULL, '2025-08-03 00:00:00.000000', NULL, '95e01a59-4e56-44d4-afa7-9a48c99954f4', '9217f54c-84f6-4518-91f1-d6cc7c029701', NULL, NULL, NULL, NULL);

-- --------------------------------------------------------

--
-- بنية الجدول `module_certificates`
--

CREATE TABLE `module_certificates` (
  `id` varchar(255) NOT NULL,
  `approved_at` datetime(6) DEFAULT NULL,
  `expires_at` datetime(6) DEFAULT NULL,
  `is_active` bit(1) DEFAULT NULL,
  `issued_at` datetime(6) DEFAULT NULL,
  `permissions` enum('FULL_ACCESS','READ_ONLY','READ_WRITE') DEFAULT NULL,
  `request_reason` varchar(255) DEFAULT NULL,
  `status` enum('APPROVED','EXPIRED','PENDING','REJECTED') DEFAULT NULL,
  `token` varchar(255) DEFAULT NULL,
  `approved_by` varchar(255) DEFAULT NULL,
  `request_id` varchar(255) DEFAULT NULL,
  `encadrant_id` varchar(255) DEFAULT NULL,
  `module_id` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `module_certificates`
--

INSERT INTO `module_certificates` (`id`, `approved_at`, `expires_at`, `is_active`, `issued_at`, `permissions`, `request_reason`, `status`, `token`, `approved_by`, `request_id`, `encadrant_id`, `module_id`) VALUES
('84c1d09c-7fd1-41a5-b509-0ba559e86142', '2025-08-22 12:10:31.000000', '2025-09-21 12:10:31.000000', b'0', '2025-08-22 12:10:31.000000', 'FULL_ACCESS', 'je veux gerer mon module aww ', 'PENDING', '1964c21d-8609-4df4-ad83-9dda74e33dae-1755864631475', '5b028fae-2103-45d0-96c2-11c19feff86c', '216fce2f-7cc0-4958-851e-9ea5b1ceeb58', '039ba269-3f11-4fc1-8535-bda757717195', 'd9577e81-84c0-4990-b3ce-f04f2bd18da5'),
('89a7ca44-de3f-469c-bc93-2b8074680d63', '2025-08-24 18:28:16.000000', '2025-09-23 18:28:16.000000', b'1', NULL, 'FULL_ACCESS', 'demande ', 'APPROVED', 'fae2d860-800f-4930-a117-7f7cda2cff7b-1756060096578', '5b028fae-2103-45d0-96c2-11c19feff86c', 'ae44d2aa-6c29-4e99-a06d-ff2cdd1fd5a6', '039ba269-3f11-4fc1-8535-bda757717195', 'd9577e81-84c0-4990-b3ce-f04f2bd18da5'),
('99b81eb4-da32-4e63-bcf6-9e0851dac31a', '2025-08-22 12:17:03.000000', '2025-09-21 12:17:03.000000', b'1', NULL, 'FULL_ACCESS', 'demande acces', 'APPROVED', '5918da83-6698-4ea8-87fc-d4f107cdde30-1755865023932', '5b028fae-2103-45d0-96c2-11c19feff86c', 'b4b72905-98b2-4744-a311-b5202a9bec2a', '95e01a59-4e56-44d4-afa7-9a48c99954f4', 'f7a1a79d-4762-41e7-b82c-08a3760ef65d'),
('bae15246-1e49-4d63-8a21-bc73fdd4fbe3', '2025-08-24 18:20:24.000000', '2025-09-23 18:20:24.000000', b'1', NULL, 'FULL_ACCESS', 'demande acces au modules ', 'APPROVED', 'bfe80fb5-f5c1-4fa5-9c2d-977ccc22a873-1756059624641', '5b028fae-2103-45d0-96c2-11c19feff86c', 'aff8e624-afca-420f-9752-05e155a2cda1', 'fee9a2f5-c3c5-4025-86e6-9502d6de354d', '3e6d9b30-4341-4752-a231-661cfb0810b0'),
('d93765da-6115-4bec-919f-7a3049b959f4', '2025-08-21 21:09:57.000000', '2025-09-20 21:09:57.000000', b'0', '2025-08-21 21:09:57.000000', 'FULL_ACCESS', 'demande acces ', 'APPROVED', '96a4da1a-8bec-4d4b-add9-5b94dfbac925-1755810597463', '5b028fae-2103-45d0-96c2-11c19feff86c', '379563cf-02f7-4b1d-9a31-bcc29f738682', 'f3d46c8d-ff12-4476-9177-012f74c4f0c1', 'c60b0725-2ac3-49f0-aa95-37e7431d4dea'),
('f5c53955-4b13-495a-a513-dcbb93ef84dc', '2025-08-23 14:46:23.000000', '2025-09-22 14:46:23.000000', b'1', NULL, 'FULL_ACCESS', 'bonjour je suis bouda med ', 'APPROVED', '079c5f38-5935-4729-9774-4facaac28784-1755960383480', '5b028fae-2103-45d0-96c2-11c19feff86c', '06c8695d-c3ca-478a-98de-8ea65560a551', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '66ab124a-82c7-45e7-9976-0a59bee88a20');

-- --------------------------------------------------------

--
-- بنية الجدول `objectif`
--

CREATE TABLE `objectif` (
  `id` varchar(255) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `titre` varchar(255) DEFAULT NULL,
  `renion_id` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `objectif`
--

INSERT INTO `objectif` (`id`, `description`, `titre`, `renion_id`) VALUES
('02cf483d-0e41-4d4d-8d2b-42dc52aaac7d', 'une renin pour valider le stock \n', 'renion de gestion de stock ', 'be2871d2-2d72-4769-83dd-fe4f4274e56d');

-- --------------------------------------------------------

--
-- بنية الجدول `objectif_renion`
--

CREATE TABLE `objectif_renion` (
  `id` bigint(20) NOT NULL,
  `name` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `participant`
--

CREATE TABLE `participant` (
  `id` bigint(20) NOT NULL,
  `adresse` varchar(255) DEFAULT NULL,
  `date_naiss` datetime(6) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `nom` varchar(255) DEFAULT NULL,
  `prenom` varchar(255) DEFAULT NULL,
  `status` bit(1) DEFAULT NULL,
  `telephone` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `participant_seq`
--

CREATE TABLE `participant_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `participant_seq`
--

INSERT INTO `participant_seq` (`next_val`) VALUES
(1);

-- --------------------------------------------------------

--
-- بنية الجدول `photo_profil`
--

CREATE TABLE `photo_profil` (
  `id` bigint(20) NOT NULL,
  `name` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `photo_profil_seq`
--

CREATE TABLE `photo_profil_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `photo_profil_seq`
--

INSERT INTO `photo_profil_seq` (`next_val`) VALUES
(1);

-- --------------------------------------------------------

--
-- بنية الجدول `projet`
--

CREATE TABLE `projet` (
  `projectid` varchar(255) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `end_date` datetime(6) DEFAULT NULL,
  `is_active` bit(1) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `note` double DEFAULT NULL,
  `start_date` datetime(6) DEFAULT NULL,
  `chef_pro` varchar(255) DEFAULT NULL,
  `reunion_cloture_id` varchar(255) DEFAULT NULL,
  `reunion_lancement_id` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `projet`
--

INSERT INTO `projet` (`projectid`, `description`, `end_date`, `is_active`, `name`, `note`, `start_date`, `chef_pro`, `reunion_cloture_id`, `reunion_lancement_id`) VALUES
('18f693f7-d212-4063-8e54-9390d145c75f', 'Projet estival de développement d\'application', '2024-09-30 22:00:00.000000', b'1', 'Projet Été 2024', 15.8, '2024-06-30 22:00:00.000000', '3f9f5314-064b-4713-a8f0-8fedb5a05db6', NULL, NULL),
('261a80cd-5151-4fbe-988b-6ad029cb8b58', 'Projet d\'innovation technologique pour l\'année 2023', '2023-09-08 22:00:00.000000', b'0', 'Projet Innovation 2023', 16.5, '2023-06-05 22:00:00.000000', '039ba269-3f11-4fc1-8535-bda757717195', NULL, NULL),
('9217f54c-84f6-4518-91f1-d6cc7c029701', 'Projet final pour la fin de l\'été 2025 - modifer le chef de project . \n', '2025-10-04 00:00:00.000000', b'1', 'Projet Fin d\'Été 2025', NULL, '2025-08-03 00:00:00.000000', '5b028fae-2103-45d0-96c2-11c19feff86c', NULL, NULL),
('a6c9177e-1b85-4b38-9343-5d1e9b1b3641', 'Projet hivernal d\'analyse de données', '2025-02-26 23:00:00.000000', b'1', 'Projet Hiver 2024-2025', NULL, '2024-11-03 23:00:00.000000', '5b028fae-2103-45d0-96c2-11c19feff86c', NULL, NULL),
('dbc9d1e7-9d50-4a19-a77e-afafe851de1e', 'Projet de développement pour la saison automnale 2023', '2023-12-31 23:00:00.000000', b'0', 'Projet Automne 2023', 14, '2023-09-30 22:00:00.000000', '112f1603-1a75-40b3-b072-c49dee624304', NULL, NULL),
('dd3b312e-4a18-4b32-8a45-5a06854b42cd', 'Projet de printemps 2025 pour l\'optimisation des processus', '2025-07-24 22:00:00.000000', b'1', 'Projet Printemps 2025', NULL, '2025-02-28 23:00:00.000000', '95e01a59-4e56-44d4-afa7-9a48c99954f4', NULL, NULL),
('f7f91a4a-6a2b-49f5-9d50-6cc87d29899d', 'Projet de recherche pour le printemps 2024', '2024-06-17 22:00:00.000000', b'0', 'Projet Printemps 2024', 17.2, '2024-01-31 23:00:00.000000', '327bd057-578f-440a-bfcb-7bd7b0d8eb1b', NULL, NULL),
('PROJ-1755791250786', 'projet de test ajouter', '2025-09-27 15:47:02.000000', b'0', 'projet added by admin', NULL, '2025-08-24 15:47:02.000000', '95e01a59-4e56-44d4-afa7-9a48c99954f4', NULL, NULL);

-- --------------------------------------------------------

--
-- بنية الجدول `projet_audit_trail`
--

CREATE TABLE `projet_audit_trail` (
  `id` bigint(20) NOT NULL,
  `change_date` datetime(6) NOT NULL,
  `changed_by` varchar(255) NOT NULL,
  `field_name` varchar(255) NOT NULL,
  `new_value` text DEFAULT NULL,
  `old_value` text DEFAULT NULL,
  `operation_type` varchar(255) NOT NULL,
  `project_id` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `proposal_section`
--

CREATE TABLE `proposal_section` (
  `id` bigint(20) NOT NULL,
  `header` varchar(255) DEFAULT NULL,
  `section_limit` varchar(255) DEFAULT NULL,
  `reviewer` varchar(255) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `target` varchar(255) DEFAULT NULL,
  `type` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `renion`
--

CREATE TABLE `renion` (
  `id` varchar(255) NOT NULL,
  `compte_rendu_fait` bit(1) NOT NULL,
  `date` datetime(6) DEFAULT NULL,
  `heure` time(6) NOT NULL,
  `lieu` varchar(200) DEFAULT NULL,
  `motif_report` varchar(255) DEFAULT NULL,
  `nouvelle_date` datetime(6) DEFAULT NULL,
  `nouvelle_heure` time(6) DEFAULT NULL,
  `statut` enum('ANNULEE','PLANIFIEE','REPORTEE','TERMINEE') DEFAULT NULL,
  `titre` varchar(255) DEFAULT NULL,
  `type` enum('DEMANDE_ENCADRANT','FIN_PROJET','LANCEMENT_PROJET','MENSUELLE','URGENT_CHEF_PROJET') DEFAULT NULL,
  `projet_id` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `renion`
--

INSERT INTO `renion` (`id`, `compte_rendu_fait`, `date`, `heure`, `lieu`, `motif_report`, `nouvelle_date`, `nouvelle_heure`, `statut`, `titre`, `type`, `projet_id`) VALUES
('09ba960e-0e36-44f8-90b2-275b06f30731', b'0', '2025-08-23 00:00:00.000000', '20:00:00.000000', 'renion ', NULL, NULL, NULL, 'PLANIFIEE', 'renio de lancement', NULL, '9217f54c-84f6-4518-91f1-d6cc7c029701'),
('50cd8c6e-0ee5-4987-bac2-894105f3195e', b'0', '2025-08-23 00:00:00.000000', '21:00:00.000000', 'renion', NULL, NULL, NULL, 'PLANIFIEE', 'renion test ', NULL, '9217f54c-84f6-4518-91f1-d6cc7c029701'),
('75ed1c1d-e134-4b9f-8bfe-e53ef074c7cd', b'0', '2025-08-21 00:00:00.000000', '10:00:00.000000', 'renion ', NULL, NULL, NULL, 'PLANIFIEE', 'renion 123', NULL, '18f693f7-d212-4063-8e54-9390d145c75f'),
('be2871d2-2d72-4769-83dd-fe4f4274e56d', b'0', '2025-08-23 00:00:00.000000', '10:00:00.000000', 'renion page ', NULL, NULL, NULL, 'PLANIFIEE', 'renion ', NULL, '9217f54c-84f6-4518-91f1-d6cc7c029701'),
('e16fd77f-a6b7-4fb1-9af8-366bad96df96', b'0', '2025-08-23 00:00:00.000000', '22:00:00.000000', 'r', NULL, NULL, NULL, 'PLANIFIEE', 'renion', NULL, '9217f54c-84f6-4518-91f1-d6cc7c029701'),
('e7ac0cfd-a5ca-4da9-928f-66288f096806', b'0', '2025-08-26 00:00:00.000000', '10:00:00.000000', 'lieu de renions', NULL, NULL, NULL, 'PLANIFIEE', 'renion de lancement nouveau', NULL, '9217f54c-84f6-4518-91f1-d6cc7c029701');

-- --------------------------------------------------------

--
-- بنية الجدول `resolution`
--

CREATE TABLE `resolution` (
  `id` varchar(255) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `objectif_id` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- بنية الجدول `resultat_renion`
--

CREATE TABLE `resultat_renion` (
  `id` varchar(255) NOT NULL,
  `end_dates` date DEFAULT NULL,
  `date_start` date DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `title` varchar(255) DEFAULT NULL,
  `demande_id` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `resultat_renion`
--

INSERT INTO `resultat_renion` (`id`, `end_dates`, `date_start`, `description`, `title`, `demande_id`) VALUES
('0118a0aa-caf1-4dd2-b2f6-9fcf42e2965d', NULL, NULL, 'aller au services', 'affiche un modules pour aller ', 'fe6d95e6-81c9-43de-a1d4-93f47d8e8971'),
('67297330-db4e-47d8-b471-6c56f0179867', NULL, NULL, 'resultat de renion a x y ', 'renion encadranment ', 'a2ddb013-0c26-4752-b1e4-30baa2d8f0ed');

-- --------------------------------------------------------

--
-- بنية الجدول `sous_modules`
--

CREATE TABLE `sous_modules` (
  `id` varchar(255) NOT NULL,
  `active` bit(1) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `end_date` datetime(6) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `note_sous_module` double DEFAULT NULL,
  `start_date` datetime(6) DEFAULT NULL,
  `module_id` varchar(255) DEFAULT NULL,
  `created_by` varchar(255) DEFAULT NULL,
  `created_date` datetime(6) DEFAULT NULL,
  `modified_by` varchar(255) DEFAULT NULL,
  `modified_date` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `deleted_by` varchar(255) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `updated_by` varchar(255) DEFAULT NULL,
  `version` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `sous_modules`
--

INSERT INTO `sous_modules` (`id`, `active`, `description`, `end_date`, `name`, `note_sous_module`, `start_date`, `module_id`, `created_by`, `created_date`, `modified_by`, `modified_date`, `created_at`, `deleted_at`, `deleted_by`, `updated_at`, `updated_by`, `version`) VALUES
('0c7a3030-6035-4a25-84a9-d11d1532f2d6', b'1', 'introduction to react ', '2025-09-23 00:00:00.000000', 'introduction to react', NULL, '2025-08-24 00:00:00.000000', 'd9577e81-84c0-4990-b3ce-f04f2bd18da5', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
('187f9775-a569-4517-b274-2b505540b5fb', b'1', 'test', '2025-09-24 00:00:00.000000', 'test sous modules', NULL, '2025-08-25 00:00:00.000000', '66ab124a-82c7-45e7-9976-0a59bee88a20', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
('35ecfd6b-5abf-47ae-b8ac-0f153a088d61', b'1', 'hh', '2025-09-21 00:00:00.000000', 'hhhhh', NULL, '2025-08-22 00:00:00.000000', 'f7a1a79d-4762-41e7-b82c-08a3760ef65d', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
('ad917cfa-b806-4dce-bbeb-728828c21829', b'1', 'Description détaillée du projet', '2024-06-30 00:00:00.000000', 'Nom du projet', NULL, '2024-01-15 00:00:00.000000', '66ab124a-82c7-45e7-9976-0a59bee88a20', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 14:54:41.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:00:06.000000', NULL, NULL, NULL, NULL, NULL, NULL),
('b678d1d7-e76d-4a5a-a16c-0ea80b87c1be', b'1', 'react.js is js llibrary ', '2025-09-22 00:00:00.000000', 'react.js', NULL, '2025-08-23 00:00:00.000000', '66ab124a-82c7-45e7-9976-0a59bee88a20', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
('d886cfb1-075f-481e-80da-fd446a9dea81', b'1', 'moduls ', '2025-09-22 00:00:00.000000', 'une sous modules pour django ajouter ', NULL, '2025-08-23 00:00:00.000000', '66ab124a-82c7-45e7-9976-0a59bee88a20', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL),
('e78fa80d-d290-4a90-995b-702712ec8231', b'1', 'Node.js is a cross-platform, open-source JavaScript runtime environment that can run on Windows, Linux, Unix, macOS, and more. Node.js runs on the V8 JavaScript engine, and executes JavaScript code outside a web browser.', '2025-09-20 00:00:00.000000', 'node.js', NULL, '2025-08-21 00:00:00.000000', '119e3298-a5dd-40d9-875e-ad2cbf3f8e9f', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);

-- --------------------------------------------------------

--
-- بنية الجدول `taches`
--

CREATE TABLE `taches` (
  `id` varchar(255) NOT NULL,
  `created_by` varchar(255) DEFAULT NULL,
  `created_date` datetime(6) DEFAULT NULL,
  `modified_by` varchar(255) DEFAULT NULL,
  `modified_date` datetime(6) DEFAULT NULL,
  `completed` bit(1) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `name` varchar(255) DEFAULT NULL,
  `chapitre_id` varchar(255) DEFAULT NULL,
  `date_validation` datetime(6) DEFAULT NULL,
  `ordre` int(11) DEFAULT NULL,
  `tache_order` int(11) NOT NULL,
  `markdown_content` longtext DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `taches`
--

INSERT INTO `taches` (`id`, `created_by`, `created_date`, `modified_by`, `modified_date`, `completed`, `description`, `name`, `chapitre_id`, `date_validation`, `ordre`, `tache_order`, `markdown_content`) VALUES
('015e9608-0dee-46a7-8228-99cb21c836f4', NULL, NULL, NULL, NULL, b'1', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #072 - Higher Order Functions - Map Practice\n⏱️ Durée: N/A\n📅 Publié le: 18/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: T3rJ5JMxvgE\n📊 Position: 72', 'Learn JavaScript In Arabic 2021 - #072 - Higher Order Functions - Map Practice', '610d61b5-e010-4217-8931-c56455400dd1', '2025-08-24 18:36:16.000000', NULL, 0, NULL),
('0184b7e4-cffd-47ed-b7a9-ab8aab12858b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 8 - JSX\n⏱️ Durée: N/A\n📅 Publié le: 05/11/2018\n👤 Chaîne: Codevolution\n🎬 ID: 7fPXI_MnBOY\n📊 Position: 8', 'ReactJS Tutorial - 8 - JSX', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('01d71453-15c0-46db-9729-4db0488b5dbf', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 16 - useRef Hook\n⏱️ Durée: N/A\n📅 Publié le: 15/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: hA4i1RTbZ2A\n📊 Position: 109', 'React TypeScript Tutorial - 16 - useRef Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('021386aa-36d8-4af0-a6a1-c6c64960da10', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #128 - Advanced Lessons - __name__ And \"__main__\"\n⏱️ Durée: N/A\n📅 Publié le: 03/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: lnMZZ4Ql-FU\n📊 Position: 128', 'Learn Python in Arabic #128 - Advanced Lessons - __name__ And \"__main__\"', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 128, NULL),
('02caac6e-962a-4af6-92fe-3081ffa12afa', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #095 - Regular Expressions Part 1 Intro\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: QrYB2S1IZKo\n📊 Position: 95', 'Learn Python in Arabic #095 - Regular Expressions Part 1 Intro', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 95, NULL),
('03c60961-b3ac-4230-99b2-adc5b6886a16', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 1 - Introduction\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: YP2f-ErXG_M\n📊 Position: 78', 'React Render Tutorial - 1 - Introduction', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('03e0110c-57ab-46a0-8617-5fb2267e5621', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #117 - Destructuring Arrays Part 3 - Swap Variables\n⏱️ Durée: N/A\n📅 Publié le: 10/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: NnTQs7dYVf0\n📊 Position: 117', 'Learn JavaScript In Arabic 2021 - #117 - Destructuring Arrays Part 3 - Swap Variables', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('048224b3-a892-4f66-9cbd-88b1e8c5c11e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #114 - BOM Challenge\n⏱️ Durée: N/A\n📅 Publié le: 08/10/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: LzKt8GaoFMs\n📊 Position: 114', 'Learn JavaScript In Arabic 2021 - #114 - BOM Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('04b7b3bf-0d5d-4d37-a022-0068d0352a62', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 14 - Fetching data with useEffect Part 3\n⏱️ Durée: N/A\n📅 Publié le: 17/06/2019\n👤 Chaîne: Codevolution\n🎬 ID: zm_09NER-R0\n📊 Position: 57', 'React Hooks Tutorial - 14 - Fetching data with useEffect Part 3', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('04c22fbb-620a-4636-adca-94dcdb5e6342', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #24 - Form Part 1 - Input Types And Label\n⏱️ Durée: N/A\n📅 Publié le: 15/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: inC9gWjNMJI\n📊 Position: 24', 'Learn HTML In Arabic 2021 - #24 - Form Part 1 - Input Types And Label', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 24, NULL),
('0518c235-f5c6-4cdd-bb1d-26eed5f82172', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #060 - Function Default Parameters\n⏱️ Durée: N/A\n📅 Publié le: 31/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: J_2BRSluV7U\n📊 Position: 60', 'Learn JavaScript In Arabic 2021 - #060 - Function Default Parameters', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('05aed0e3-41bb-431a-bf75-13dac0661a59', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 16 - Conditional Rendering\n⏱️ Durée: N/A\n📅 Publié le: 10/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: 7o5FPaVA9m0\n📊 Position: 16', 'ReactJS Tutorial - 16 - Conditional Rendering', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('05f97533-4d59-4669-98be-56dbdc02737b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #049 - Loop - While Training\'s Bookmark Manager
⏱️ Durée: N/A
📅 Publié le: 19/04/2020
👤 Chaîne: Elzero Web School
🎬 ID: jRGJjckgSlA
📊 Position: 49', 'Learn Python in Arabic #049 - Loop - While Training\'s Bookmark Manager', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 49, NULL),
('070ee529-24fc-4bba-80df-a48417478521', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #034 - Nested If Condition\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: Innbt6DX64A\n📊 Position: 34', 'Learn JavaScript In Arabic 2021 - #034 - Nested If Condition', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('0849bf81-9949-48e6-8f6f-14a3548a4a28', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 9 - Props\n⏱️ Durée: N/A\n📅 Publié le: 05/11/2018\n👤 Chaîne: Codevolution\n🎬 ID: m7OWXtbiXX8\n📊 Position: 9', 'ReactJS Tutorial - 9 - Props', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('088cdbce-7f80-4d06-800d-fd798916d934', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #014 - Strings Methods Part Two\n⏱️ Durée: N/A\n📅 Publié le: 06/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: doDJDkUOEJQ\n📊 Position: 14', 'Learn Python in Arabic #014 - Strings Methods Part Two', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 14, NULL),
('098283bd-e3b8-444e-b022-8b85cfb5a88b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #066 - Files Handling Part 2 Read Files\n⏱️ Durée: N/A\n📅 Publié le: 02/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 9ZU9FQQbOYE\n📊 Position: 66', 'Learn Python in Arabic #066 - Files Handling Part 2 Read Files', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 66, NULL),
('0992f670-5123-41ae-82c5-63de4ea7c10e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #123 - Set Data Types And Methods\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: lsirOGbdWYA\n📊 Position: 123', 'Learn JavaScript In Arabic 2021 - #123 - Set Data Types And Methods', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('0a229d0e-7e66-461f-95b6-982d786910b3', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 8 - Conditionally run effects\n⏱️ Durée: N/A\n📅 Publié le: 27/05/2019\n👤 Chaîne: Codevolution\n🎬 ID: 8DYlzVUTC7s\n📊 Position: 51', 'React Hooks Tutorial - 8 - Conditionally run effects', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('0a755c68-524e-4aa8-b3df-27e9283df0a4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #031 - Dictionary Methods Part One\n⏱️ Durée: N/A\n📅 Publié le: 11/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: oNLaNJrU8r8\n📊 Position: 31', 'Learn Python in Arabic #031 - Dictionary Methods Part One', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 31, NULL),
('0b0caf48-f3f0-467a-a04b-147166e8b2b4', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'1', '📹 Vidéo YouTube: PHP Function Parameters - Named Arguments - Variadic Functions & Unpacking - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 13/01/2021\n👤 Chaîne: Program With Gio\n🎬 ID: I9XkWyets9w', 'PHP Function Parameters - Named Arguments - Variadic Functions & Unpacking - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', '2025-08-23 16:39:57.000000', NULL, 0, NULL),
('0b6278f6-7fde-407e-a327-56bda3ec6729', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 4 - useReducer\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: xgDb05jNpAo\n📊 Position: 81', 'React Render Tutorial - 4 - useReducer', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('0c74bfa4-b565-401f-ad76-cea7b65e36f6', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'1', '📹 Vidéo YouTube: PHP Match Expression - Match vs Switch - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 02/01/2021\n👤 Chaîne: Program With Gio\n🎬 ID: jCUyvHUKSmE', 'PHP Match Expression - Match vs Switch - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', '2025-08-23 16:39:59.000000', NULL, 0, NULL),
('0cb9df11-b746-4167-9f8e-907481973cc2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #150 - Deal With Properties And Methods\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: tMvXS98_KgI\n📊 Position: 150', 'Learn JavaScript In Arabic 2021 - #150 - Deal With Properties And Methods', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('0d2f4f08-86b5-4b1c-96b4-5d2540527a7a', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #115 - Destructuring Arrays Part 1\n⏱️ Durée: N/A\n📅 Publié le: 10/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: tR6VARwdmzA\n📊 Position: 115', 'Learn JavaScript In Arabic 2021 - #115 - Destructuring Arrays Part 1', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('0dc71e8e-e798-43da-8350-804668406fe0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #083 - Decorators - Intro\n⏱️ Durée: N/A\n📅 Publié le: 15/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: BnBJVh1DBGw\n📊 Position: 83', 'Learn Python in Arabic #083 - Decorators - Intro', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 83, NULL),
('0e03edff-61c4-4153-96f2-03933bfe50b4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 17 - List Rendering\n⏱️ Durée: N/A\n📅 Publié le: 10/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: 5s8Ol9uw-yM\n📊 Position: 17', 'ReactJS Tutorial - 17 - List Rendering', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('0e5af18d-fe3a-4b13-ab8a-d73c1c5b99bd', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #073 - Built In Functions Part 5 Filter\n⏱️ Durée: N/A\n📅 Publié le: 06/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 0Zmdu7OgVl0\n📊 Position: 73', 'Learn Python in Arabic #073 - Built In Functions Part 5 Filter', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 73, NULL),
('0e74d335-c60b-4c9a-8674-d15c571efc23', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #141 - Regular Expressions - Quantifiers Part 2\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: f1DBhT9YKvI\n📊 Position: 141', 'Learn JavaScript In Arabic 2021 - #141 - Regular Expressions - Quantifiers Part 2', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('0e782568-2a99-4874-aae1-8dba7fd16e15', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #055 - Loop - Do While\n⏱️ Durée: N/A\n📅 Publié le: 19/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: STs3tI1kDzM\n📊 Position: 55', 'Learn JavaScript In Arabic 2021 - #055 - Loop - Do While', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('0ec0836d-5a91-4b99-99fb-50f542efa424', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 1 - Introduction\n⏱️ Durée: N/A\n📅 Publié le: 29/10/2018\n👤 Chaîne: Codevolution\n🎬 ID: QFaFIcGhPoM\n📊 Position: 1', 'ReactJS Tutorial - 1 - Introduction', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('0eee592d-494b-4186-a8ca-c0f3453c75d3', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #149 - Numpy - Array Shape And ReShape\n⏱️ Durée: N/A\n📅 Publié le: 13/08/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 6gmakP7c_UQ\n📊 Position: 149', 'Learn Python in Arabic #149 - Numpy - Array Shape And ReShape', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 149, NULL),
('0f15b949-2055-498a-8e0c-f30c05393fe6', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #034 - Boolean Operators\n⏱️ Durée: N/A\n📅 Publié le: 13/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: zN6ZYGSBKbM\n📊 Position: 34', 'Learn Python in Arabic #034 - Boolean Operators', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 34, NULL),
('0f37a6c2-41c8-4a22-9ce3-15743a8cb17c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #06 - Doctype And Standard And Quirks Mode\n⏱️ Durée: N/A\n📅 Publié le: 09/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: sBFemL2Mfj4\n📊 Position: 6', 'Learn HTML In Arabic 2021 - #06 - Doctype And Standard And Quirks Mode', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 6, NULL),
('0fcc6cf9-407c-4827-9341-1a6aae9435f0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #167 - Modules Import And Export\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: 3NZEb3uPLtM\n📊 Position: 167', 'Learn JavaScript In Arabic 2021 - #167 - Modules Import And Export', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('0fd02bde-eda1-4d19-96a2-c1fea8faa87b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #25 - Form Part 2 - Required, Placeholder, Value\n⏱️ Durée: N/A\n📅 Publié le: 15/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 3xd1IQ3llBk\n📊 Position: 25', 'Learn HTML In Arabic 2021 - #25 - Form Part 2 - Required, Placeholder, Value', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 25, NULL),
('111ebb3c-7293-47c3-ab03-ea0e9f36a91f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #18 - HTML Entities\n⏱️ Durée: N/A\n📅 Publié le: 11/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: B8raKziIYyY\n📊 Position: 18', 'Learn HTML In Arabic 2021 - #18 - HTML Entities', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 18, NULL),
('132be4e6-9231-41d7-8c67-9077b0443bf1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #024 - Number Methods\n⏱️ Durée: N/A\n📅 Publié le: 19/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: ECs2mCrS8Sc\n📊 Position: 24', 'Learn JavaScript In Arabic 2021 - #024 - Number Methods', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('141d5967-2262-4fec-add7-d492a6dfc7b4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #110 - OOP Part 8 - Inheritance\n⏱️ Durée: N/A\n📅 Publié le: 08/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: f3Dg6gxkL-0\n📊 Position: 110', 'Learn Python in Arabic #110 - OOP Part 8 - Inheritance', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 110, NULL),
('14c2dd39-457a-486b-bbb1-9d0f79edc6a4', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'1', '📹 Vidéo YouTube: Building Small Part Of The App With Procedural PHP - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 14/02/2021\n👤 Chaîne: Program With Gio\n🎬 ID: MOsolLaVnsI', 'Building Small Part Of The App With Procedural PHP - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', '2025-08-23 16:40:27.000000', NULL, 0, NULL),
('156316c9-1bc8-48ca-8ebc-ad82280cd737', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #084 - Create Object With Create Method\n⏱️ Durée: N/A\n📅 Publié le: 24/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: pCT0ukMWqcQ\n📊 Position: 84', 'Learn JavaScript In Arabic 2021 - #084 - Create Object With Create Method', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('1650b5b1-88c7-4556-9099-4196f248383b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #153 - Class Inheritance\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: Rhjht0ATx-4\n📊 Position: 153', 'Learn JavaScript In Arabic 2021 - #153 - Class Inheritance', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('167f3430-74af-4bf9-8348-8f94ad61d901', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', b'0', '📹 Vidéo YouTube: Exercices pratiques et études de cas\n⏱️ Durée: 20:15\n🎬 ID: oHg5SJYRHA0\n👀 Vues: 45K', 'Exercices pratiques et études de cas', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('1929af46-eb25-44f1-a9a5-64e2c48b195d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #145 - Test Your Regular Expressions And Discussions\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: aTBNZ3jKHpA\n📊 Position: 145', 'Learn JavaScript In Arabic 2021 - #145 - Test Your Regular Expressions And Discussions', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('19689d2b-7623-40a5-b5c6-f98e3ff616a6', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: PHP Null Data Type - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 10/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: XspbsepnhQ4', 'PHP Null Data Type - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('1971323e-649e-4deb-960e-6775a51cc5ed', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP - Inheritance Explained - Is Inheritance Good? -  Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 12/04/2021\n👤 Chaîne: Program With Gio\n🎬 ID: LyyzeYOoH5s', 'PHP - Inheritance Explained - Is Inheritance Good? -  Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('19e20594-7118-40e7-8f87-db10d40f1580', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #161 - Set Date And Time\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: rahCIVgxc50\n📊 Position: 161', 'Learn JavaScript In Arabic 2021 - #161 - Set Date And Time', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('1aa5a110-93f6-47bb-bc28-f96dfb4fecd2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 13 - Event Handling\n⏱️ Durée: N/A\n📅 Publié le: 03/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: Znqv84xi8Vs\n📊 Position: 13', 'ReactJS Tutorial - 13 - Event Handling', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('1c06bcf3-fca1-487b-b161-e7ac51bb20a2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #033 - If Conditions\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: rUa4NQQn7Zc\n📊 Position: 33', 'Learn JavaScript In Arabic 2021 - #033 - If Conditions', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('1ca04d3e-2848-47f0-8db1-d741c434e6b4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #018 - Strings Formatting The New Ways\n⏱️ Durée: N/A\n📅 Publié le: 07/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: nn4qN90A7X4\n📊 Position: 18', 'Learn Python in Arabic #018 - Strings Formatting The New Ways', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 18, NULL),
('1ca3ba54-7b57-4d91-a9e6-2e0f4445a5e8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #077 - Higher Order Functions - ForEach And Practice\n⏱️ Durée: N/A\n📅 Publié le: 18/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: O1Fq0xZThAg\n📊 Position: 77', 'Learn JavaScript In Arabic 2021 - #077 - Higher Order Functions - ForEach And Practice', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('1cab122c-3e18-4351-845e-459e513c21f0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #043 - Control Flow - Ternary Conditional Operator\n⏱️ Durée: N/A\n📅 Publié le: 15/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 1E7z7r61b2s\n📊 Position: 43', 'Learn Python in Arabic #043 - Control Flow - Ternary Conditional Operator', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 43, NULL),
('1d90c907-839f-459e-b422-142d42ed8757', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #079 - Date And Time Introduction\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: NH7Qd1_IGqM\n📊 Position: 79', 'Learn Python in Arabic #079 - Date And Time Introduction', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 79, NULL),
('1dd3cf3f-7088-438d-9f11-8b08669aafa8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #055 - Loop Advanced Dictionary\n⏱️ Durée: N/A\n📅 Publié le: 22/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: zTLmupb3cKg\n📊 Position: 55', 'Learn Python in Arabic #055 - Loop Advanced Dictionary', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 55, NULL),
('1ddb5411-ebe4-4f4f-b0c9-a6de0c19292f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #064 - Anonymous Function And Practice\n⏱️ Durée: N/A\n📅 Publié le: 09/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: p2tjvCWSAfE\n📊 Position: 64', 'Learn JavaScript In Arabic 2021 - #064 - Anonymous Function And Practice', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('1edb6093-7597-41c3-9ddc-833ab82f4ac0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #050 - Loop - While Training\'s Password Guess
⏱️ Durée: N/A
📅 Publié le: 19/04/2020
👤 Chaîne: Elzero Web School
🎬 ID: 7NIcsmfHIrg
📊 Position: 50', 'Learn Python in Arabic #050 - Loop - While Training\'s Password Guess', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 50, NULL),
('1fa1c42d-8742-4eb5-b3cd-0b708e4f0db4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 25 - Fragments\n⏱️ Durée: N/A\n📅 Publié le: 02/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: bHdh1T0-US4\n📊 Position: 25', 'ReactJS Tutorial - 25 - Fragments', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('1fcd019b-a0eb-4feb-9126-0f38b20077f0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 6 - useEffect Hook\n⏱️ Durée: N/A\n📅 Publié le: 27/05/2019\n👤 Chaîne: Codevolution\n🎬 ID: 06Y6aJzTmXY\n📊 Position: 49', 'React Hooks Tutorial - 6 - useEffect Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('1ff21a33-4345-4809-b17f-833a3611fe74', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #160 - Get Date And Time\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: lljWW6UEEhI\n📊 Position: 160', 'Learn JavaScript In Arabic 2021 - #160 - Get Date And Time', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('201e412a-467a-4c90-8f74-17499a584af6', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 15 - Context and memo\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: OyW9wL1jf3A\n📊 Position: 92', 'React Render Tutorial - 15 - Context and memo', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('206c75a6-ae8f-438f-8ee8-9ac9415c9b1b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #033 - Boolean\n⏱️ Durée: N/A\n📅 Publié le: 13/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: eDmGoHk1Y8k\n📊 Position: 33', 'Learn Python in Arabic #033 - Boolean', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 33, NULL),
('2178044d-3e0f-4db5-9a56-3947fcbba4ea', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #007 - Output To Screen\n⏱️ Durée: N/A\n📅 Publié le: 26/05/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: FYRypqj4Epw\n📊 Position: 7', 'Learn JavaScript In Arabic 2021 - #007 - Output To Screen', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('219c2861-2473-4386-800e-a8760f202071', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #179 - Callback Hell Or Pyramid Of Doom\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: vZjHCcZJMi4\n📊 Position: 179', 'Learn JavaScript In Arabic 2021 - #179 - Callback Hell Or Pyramid Of Doom', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('22339c22-a1ac-49ec-b928-23c86a06f197', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 41 - HTTP and React\n⏱️ Durée: N/A\n📅 Publié le: 11/02/2019\n👤 Chaîne: Codevolution\n🎬 ID: GTmjthNvrxY\n📊 Position: 41', 'ReactJS Tutorial - 41 - HTTP and React', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('223da2e2-7c8e-42ad-b70a-1ddfb9fa3f8b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #088 - Docstring And Commenting vs Documenting\n⏱️ Durée: N/A\n📅 Publié le: 18/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 6skfWbMu9MY\n📊 Position: 88', 'Learn Python in Arabic #088 - Docstring And Commenting vs Documenting', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 88, NULL),
('22c2350e-2f8a-46b8-8282-35f1a05bee47', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 12 - Fetching data with useEffect Part 1\n⏱️ Durée: N/A\n📅 Publié le: 17/06/2019\n👤 Chaîne: Codevolution\n🎬 ID: bYFYF2GnMy8\n📊 Position: 55', 'React Hooks Tutorial - 12 - Fetching data with useEffect Part 1', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('22f00b15-004b-4516-99fc-4756ceaf69e6', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #091 - Deal With Children\'s
⏱️ Durée: N/A
📅 Publié le: 07/09/2021
👤 Chaîne: Elzero Web School
🎬 ID: DA3zF8Pm9Tc
📊 Position: 91', 'Learn JavaScript In Arabic 2021 - #091 - Deal With Children\'s', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('23400839-7f39-44c1-9351-52001c052ab3', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #106 - Window Location Object\n⏱️ Durée: N/A\n📅 Publié le: 26/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 6UZIhbPEUGg\n📊 Position: 106', 'Learn JavaScript In Arabic 2021 - #106 - Window Location Object', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('235dd7b3-3edd-4602-bbab-d2380c6ff702', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #19 - Semantic Elements\n⏱️ Durée: N/A\n📅 Publié le: 12/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: xlQwlfvrDuI\n📊 Position: 19', 'Learn HTML In Arabic 2021 - #19 - Semantic Elements', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 19, NULL),
('23bab695-cd0d-45ed-a36e-91aa95442dea', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 5 - Functional Components\n⏱️ Durée: N/A\n📅 Publié le: 29/10/2018\n👤 Chaîne: Codevolution\n🎬 ID: Cla1WwguArA\n📊 Position: 5', 'ReactJS Tutorial - 5 - Functional Components', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('23e264be-98d7-45ba-b485-18bf7b2f7477', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #082 - Generators\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: QNN3w7Na7HA\n📊 Position: 82', 'Learn Python in Arabic #082 - Generators', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 82, NULL),
('242ebaad-3890-499d-bb71-67326f3ed252', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: Variable, Anonymous, Callable, Closure & Arrow Functions In PHP - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 18/01/2021\n👤 Chaîne: Program With Gio\n🎬 ID: 7_FOIxYLF-s', 'Variable, Anonymous, Callable, Closure & Arrow Functions In PHP - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('246560eb-1078-4c55-929b-c2c2a16eb05c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #031 - Comparison Operators\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: YmgGtaCDP9Q\n📊 Position: 31', 'Learn JavaScript In Arabic 2021 - #031 - Comparison Operators', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('24e298be-29b8-4b70-b828-462273cf15f5', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #085 - Create Object With Assign Method\n⏱️ Durée: N/A\n📅 Publié le: 24/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 3DCEt5quosE\n📊 Position: 85', 'Learn JavaScript In Arabic 2021 - #085 - Create Object With Assign Method', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('24e7e0ee-22ec-4697-88ae-6670a06787ee', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #039 - Practical - Email Slice\n⏱️ Durée: N/A\n📅 Publié le: 15/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: jQVMF7kEzvI\n📊 Position: 39', 'Learn Python in Arabic #039 - Practical - Email Slice', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 39, NULL),
('260eaddc-c822-40ba-ba10-e3327a3b34d4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #166 - Generate Infinite Numbers\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: zjANdEj6QSs\n📊 Position: 166', 'Learn JavaScript In Arabic 2021 - #166 - Generate Infinite Numbers', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('262736ac-80fc-4c0b-a27a-64b1898487a7', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #006 - Some Data Types Overview\n⏱️ Durée: N/A\n📅 Publié le: 02/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 43lT7k0Zws0\n📊 Position: 6', 'Learn Python in Arabic #006 - Some Data Types Overview', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 6, NULL),
('26353373-e209-4432-bdbf-da6bd2eb3015', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #026 - Set\n⏱️ Durée: N/A\n📅 Publié le: 09/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: PSc6QX4Py7k\n📊 Position: 26', 'Learn Python in Arabic #026 - Set', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 26, NULL),
('2656e1b9-6401-4128-976c-e5971556279f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #165 - Delegate Generator Function\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: lYb4pnr1nYM\n📊 Position: 165', 'Learn JavaScript In Arabic 2021 - #165 - Delegate Generator Function', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('265a8ac2-8832-41aa-9965-71a776ca4802', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #017 - Variable And Concatenation Challenge\n⏱️ Durée: N/A\n📅 Publié le: 02/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: rzmKwzHaETI\n📊 Position: 17', 'Learn JavaScript In Arabic 2021 - #017 - Variable And Concatenation Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('26bcfb61-b2bf-4304-94d1-a83d1461f577', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: PHP Float Data Type - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 05/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: d3c_OOD4Jzs', 'PHP Float Data Type - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('27ea90f9-c91f-4777-b7a9-2d68c0ce7c7c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 25 - Wrapping up\n⏱️ Durée: N/A\n📅 Publié le: 29/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: YmATkdc-5NY\n📊 Position: 118', 'React TypeScript Tutorial - 25 - Wrapping up', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('2808cbd5-7abc-4e60-bbc2-eed4a90d7d6c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #155 - Prototype Introduction\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: iKEunMHFmVc\n📊 Position: 155', 'Learn JavaScript In Arabic 2021 - #155 - Prototype Introduction', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('292c7113-6015-4c8f-b356-4359257ab8cd', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #071 - Higher Order Functions - Map\n⏱️ Durée: N/A\n📅 Publié le: 18/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: hTUsHXxEvHc\n📊 Position: 71', 'Learn JavaScript In Arabic 2021 - #071 - Higher Order Functions - Map', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('295c0e7a-64c9-4f72-a829-3851094b6642', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #086 - Practical Loop On Many Iterators With Zip\n⏱️ Durée: N/A\n📅 Publié le: 18/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: Z1gwFze9e94\n📊 Position: 86', 'Learn Python in Arabic #086 - Practical Loop On Many Iterators With Zip', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 86, NULL),
('29a0e486-29ed-4647-a5c5-27e349675ff9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #107 - OOP Part 5 - Class Attributes\n⏱️ Durée: N/A\n📅 Publié le: 05/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 48OyTbNlveE\n📊 Position: 107', 'Learn Python in Arabic #107 - OOP Part 5 - Class Attributes', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 107, NULL),
('29c67688-fb7e-41d2-a8a5-6470bf00c1aa', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 2 - Hello World\n⏱️ Durée: N/A\n📅 Publié le: 29/10/2018\n👤 Chaîne: Codevolution\n🎬 ID: 9hb_0TZ_MVI\n📊 Position: 2', 'ReactJS Tutorial - 2 - Hello World', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('2a06a767-6576-4b93-834b-06843d625561', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #139 - Flask - Customizing App With Css\n⏱️ Durée: N/A\n📅 Publié le: 13/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: mciHTWGhh4w\n📊 Position: 139', 'Learn Python in Arabic #139 - Flask - Customizing App With Css', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 139, NULL),
('2a24178b-0e03-4179-aa7f-b7cd4443c1d4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #022 - Lists Methods Part One\n⏱️ Durée: N/A\n📅 Publié le: 08/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: b5cFjJ278Vk\n📊 Position: 22', 'Learn Python in Arabic #022 - Lists Methods Part One', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 22, NULL),
('2b158ca7-6b75-412c-820e-1868a2a8c659', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #116 - Destructuring Arrays Part 2\n⏱️ Durée: N/A\n📅 Publié le: 10/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: cv3LaTelG3I\n📊 Position: 116', 'Learn JavaScript In Arabic 2021 - #116 - Destructuring Arrays Part 2', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('2b717019-505f-416d-bf95-cdf1bb6e4288', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #015 - Strings Methods Part Three\n⏱️ Durée: N/A\n📅 Publié le: 06/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: kgb96E9ogUw\n📊 Position: 15', 'Learn Python in Arabic #015 - Strings Methods Part Three', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 15, NULL),
('2b80d7ef-1dd8-40b5-91ee-ffd90993394d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 30 - Forwarding Refs\n⏱️ Durée: N/A\n📅 Publié le: 07/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: RLWniwmfdq4\n📊 Position: 30', 'ReactJS Tutorial - 30 - Forwarding Refs', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('2b92c263-70fc-4237-8abe-af9f0a549cf0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 6 - Event Props\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: xNSIHFi8o2M\n📊 Position: 99', 'React TypeScript Tutorial - 6 - Event Props', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('2c1ac75d-2dc5-4950-a921-53df1ca21457', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #051 - Loop For and Else\n⏱️ Durée: N/A\n📅 Publié le: 22/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 4YolrVX6f1Q\n📊 Position: 51', 'Learn Python in Arabic #051 - Loop For and Else', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 51, NULL),
('2cd618bb-12ae-4c59-b805-ffcf54a3aa8e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #069 - Built In Functions Part One\n⏱️ Durée: N/A\n📅 Publié le: 04/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: -PfCcZ2Q_MI\n📊 Position: 69', 'Learn Python in Arabic #069 - Built In Functions Part One', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 69, NULL),
('2ce2c075-abb1-46d7-9d32-a5fa74836131', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 20 - useReducer (complex state & action)\n⏱️ Durée: N/A\n📅 Publié le: 01/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: uX7lxFrWUbA\n📊 Position: 63', 'React Hooks Tutorial - 20 - useReducer (complex state & action)', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('2dd9f0e1-df66-493a-bd33-21dd2bc5c01d', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP Namespace Tutorial - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 15/03/2021\n👤 Chaîne: Program With Gio\n🎬 ID: Jni9c0-NjrY', 'PHP Namespace Tutorial - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('2e3255ac-cf34-4787-8df6-5f93bce339c3', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: PHP Boolean Data Type - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 03/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: 1kO_g_ucYCQ', 'PHP Boolean Data Type - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('2eb56e0e-a9cd-43a1-b3ce-fe24d2353d5b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 26 - useCallback Hook\n⏱️ Durée: N/A\n📅 Publié le: 27/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: IL82CzlaCys\n📊 Position: 69', 'React Hooks Tutorial - 26 - useCallback Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('2ef14e7e-a908-4701-b020-9d1f18682384', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #008 - Console Methods And Styling And WebAPI\n⏱️ Durée: N/A\n📅 Publié le: 26/05/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: g0SBnmqOvgQ\n📊 Position: 8', 'Learn JavaScript In Arabic 2021 - #008 - Console Methods And Styling And WebAPI', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('2f0c1fcc-e060-4d95-b30e-9d2b163b2719', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 38 - Context (Part 1)\n⏱️ Durée: N/A\n📅 Publié le: 04/02/2019\n👤 Chaîne: Codevolution\n🎬 ID: j3j8St50fNY\n📊 Position: 38', 'ReactJS Tutorial - 38 - Context (Part 1)', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('2f2b652e-e36e-47a7-904a-2a8c2fbcf2a6', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #059 - Function Default Parameters\n⏱️ Durée: N/A\n📅 Publié le: 30/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: BNXasw_j4sY\n📊 Position: 59', 'Learn Python in Arabic #059 - Function Default Parameters', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 59, NULL),
('2f4b2e96-c8c1-4ea1-b8e3-44733797a854', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #103 - OOP Part 1 - Intro\n⏱️ Durée: N/A\n📅 Publié le: 01/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: V7WP_402HE0\n📊 Position: 103', 'Learn Python in Arabic #103 - OOP Part 1 - Intro', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 103, NULL),
('2f8d3672-7210-4d15-894a-8f06217b5023', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 4 - Basic Props\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: mDu54a5U3OU\n📊 Position: 97', 'React TypeScript Tutorial - 4 - Basic Props', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('3033ace3-e5c0-4b47-b825-0cc0babc3363', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #178 - Loop On Data\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: 26ZkK1JcSgE\n📊 Position: 178', 'Learn JavaScript In Arabic 2021 - #178 - Loop On Data', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('3047edcd-b7b0-4712-8190-3641a1e86658', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #138 - Flask - Skills Page Using List Data\n⏱️ Durée: N/A\n📅 Publié le: 13/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 7lFHUe-yQpI\n📊 Position: 138', 'Learn Python in Arabic #138 - Flask - Skills Page Using List Data', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 138, NULL),
('306b5762-e8c3-4b3b-8d40-a4dd988c0d0e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #059 - Function Return And Use Cases\n⏱️ Durée: N/A\n📅 Publié le: 31/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: QuO3APKjP7o\n📊 Position: 59', 'Learn JavaScript In Arabic 2021 - #059 - Function Return And Use Cases', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('3070dff7-2f55-4120-acf8-b9d00745ec48', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #042 - Add And Remove From Array\n⏱️ Durée: N/A\n📅 Publié le: 10/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: VvPxe6qj5XY\n📊 Position: 42', 'Learn JavaScript In Arabic 2021 - #042 - Add And Remove From Array', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('30a22d22-82e1-423f-8862-4bacf6415d89', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #002 - How To Study The Course ?\n⏱️ Durée: N/A\n📅 Publié le: 26/05/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: MAauLwSHO6Y\n📊 Position: 2', 'Learn JavaScript In Arabic 2021 - #002 - How To Study The Course ?', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('3126171d-b250-46f0-998f-ebde4fb15127', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #019 - Unary Plus And Negation Operators\n⏱️ Durée: N/A\n📅 Publié le: 08/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: liNl80DgHr8\n📊 Position: 19', 'Learn JavaScript In Arabic 2021 - #019 - Unary Plus And Negation Operators', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('31807344-dbd7-4d98-bf20-279efdce2964', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #175 - Event Loop And Callback Queue\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: e-oSGQz7eT8\n📊 Position: 175', 'Learn JavaScript In Arabic 2021 - #175 - Event Loop And Callback Queue', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('31956232-85a9-40a1-aa9f-2b76200a09b1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #020 - Type Coercion\n⏱️ Durée: N/A\n📅 Publié le: 08/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: YFUVqq68sZU\n📊 Position: 20', 'Learn JavaScript In Arabic 2021 - #020 - Type Coercion', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('31cdece4-af75-4755-9d59-60245edb0b80', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #063 - Function Recursion\n⏱️ Durée: N/A\n📅 Publié le: 30/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: zFVdMyr6CIo\n📊 Position: 63', 'Learn Python in Arabic #063 - Function Recursion', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 63, NULL),
('31ec415a-3773-4f8c-a2ea-e4297236c74b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #184 - Promise All And All Settled And Race\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: OipVzp0R7zs\n📊 Position: 184', 'Learn JavaScript In Arabic 2021 - #184 - Promise All And All Settled And Race', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('31fed4b0-0671-48a8-8890-6a5c5b04c77a', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 24 - Fetching data with useReducer Part 2\n⏱️ Durée: N/A\n📅 Publié le: 15/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: imjfiXxvMD8\n📊 Position: 67', 'React Hooks Tutorial - 24 - Fetching data with useReducer Part 2', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('32086900-a47c-4e5f-835a-39ef39bdeabd', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: Working With File System In PHP - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 08/02/2021\n👤 Chaîne: Program With Gio\n🎬 ID: p7F2GgVxHc0', 'Working With File System In PHP - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('321e759c-0747-4d63-95ab-c1a5063a15c4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #038 - Switch Statement\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 1-5bIDFybDk\n📊 Position: 38', 'Learn JavaScript In Arabic 2021 - #038 - Switch Statement', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('3258d177-10af-4b80-b2b9-8ff332378dc8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #131 - Array.every Method\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: A-Tb2nY1Kfo\n📊 Position: 131', 'Learn JavaScript In Arabic 2021 - #131 - Array.every Method', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('34141cc8-ca1a-4b6e-8c1d-a28b53628ee8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #27 - Form Part 4 - Hidden, Reset, Color, Range, Number\n⏱️ Durée: N/A\n📅 Publié le: 15/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: ZUax-YsT57I\n📊 Position: 27', 'Learn HTML In Arabic 2021 - #27 - Form Part 4 - Hidden, Reset, Color, Range, Number', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 27, NULL),
('34363977-ece1-4fbb-b1e4-25101e8fa219', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 10 - State\n⏱️ Durée: N/A\n📅 Publié le: 26/11/2018\n👤 Chaîne: Codevolution\n🎬 ID: 4ORZ1GmjaMc\n📊 Position: 10', 'ReactJS Tutorial - 10 - State', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('34827f28-1243-4c06-89a7-0779f33128dc', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #176 - What Is AJAX And Network Information\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: X-RkZHyzidc\n📊 Position: 176', 'Learn JavaScript In Arabic 2021 - #176 - What Is AJAX And Network Information', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('34bc0454-6ad3-4c9a-b087-cb85a066454d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 10 - useEffect with cleanup\n⏱️ Durée: N/A\n📅 Publié le: 10/06/2019\n👤 Chaîne: Codevolution\n🎬 ID: DTlmk6QeOHY\n📊 Position: 53', 'React Hooks Tutorial - 10 - useEffect with cleanup', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('34c01614-8c0b-4d5b-a481-d2d7ddca9801', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 30 - Custom Hooks\n⏱️ Durée: N/A\n📅 Publié le: 05/08/2019\n👤 Chaîne: Codevolution\n🎬 ID: l-s9MgoMwTI\n📊 Position: 73', 'React Hooks Tutorial - 30 - Custom Hooks', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('35645147-ec12-4032-9aa5-c05c3362b66b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #143 - Numpy - Create Arrays\n⏱️ Durée: N/A\n📅 Publié le: 23/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: vGJxavinB9M\n📊 Position: 143', 'Learn Python in Arabic #143 - Numpy - Create Arrays', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 143, NULL),
('3623904f-d8fa-4870-a456-f0e6900ee7ee', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #010 - Concatenation And Training\n⏱️ Durée: N/A\n📅 Publié le: 03/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 7I_fUo5mO-U\n📊 Position: 10', 'Learn Python in Arabic #010 - Concatenation And Training', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 10, NULL),
('3623916c-48e4-47c8-9d40-d65399657171', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #123 - Databases - SQLite Create Skills App Part 1\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: vcy5y04okBA\n📊 Position: 123', 'Learn Python in Arabic #123 - Databases - SQLite Create Skills App Part 1', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 123, NULL),
('36c30788-d495-4892-a911-bdececfc74f5', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP Abstract Classes & Methods - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 15/04/2021\n👤 Chaîne: Program With Gio\n🎬 ID: UnwaW13xJuw', 'PHP Abstract Classes & Methods - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('36c9072e-d55e-48ac-9148-ab32ddb4071b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #098 - Regular Expressions Part 4 Assertions & Email Pattern\n⏱️ Durée: N/A\n📅 Publié le: 25/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: bxssGTLjktA\n📊 Position: 98', 'Learn Python in Arabic #098 - Regular Expressions Part 4 Assertions & Email Pattern', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 98, NULL);
INSERT INTO `taches` (`id`, `created_by`, `created_date`, `modified_by`, `modified_date`, `completed`, `description`, `name`, `chapitre_id`, `date_validation`, `ordre`, `tache_order`, `markdown_content`) VALUES
('37510340-d9cf-4996-a276-6fb3f8b721a1', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP OOP Tutorial Section 2 - Intro to Object Oriented Programming - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 26/02/2021\n👤 Chaîne: Program With Gio\n🎬 ID: 1SujQeVK4MU', 'PHP OOP Tutorial Section 2 - Intro to Object Oriented Programming - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('37bddb83-284a-4538-8193-dd2e347194c5', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #146 - Numpy - Array Slicing\n⏱️ Durée: N/A\n📅 Publié le: 23/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: EJ_TW1qiFI0\n📊 Position: 146', 'Learn Python in Arabic #146 - Numpy - Array Slicing', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 146, NULL),
('38368e27-9c16-485b-b822-72ba3fdfa7bf', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 16 - useContext Hook Part 2\n⏱️ Durée: N/A\n📅 Publié le: 24/06/2019\n👤 Chaîne: Codevolution\n🎬 ID: tEqNSOhCHLU\n📊 Position: 59', 'React Hooks Tutorial - 16 - useContext Hook Part 2', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('38969b42-d729-4fbc-8106-e137baf7e7a5', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #067 - Scope - Global And Local\n⏱️ Durée: N/A\n📅 Publié le: 09/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: y1J61Ho_e4g\n📊 Position: 67', 'Learn JavaScript In Arabic 2021 - #067 - Scope - Global And Local', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('38a446ca-6316-4188-9797-3f4aa2434bcb', NULL, NULL, NULL, NULL, b'1', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #02 - Elements And Browser\n⏱️ Durée: N/A\n📅 Publié le: 08/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 7LxA9qXUY5k\n📊 Position: 2', 'Learn HTML In Arabic 2021 - #02 - Elements And Browser', '43e97305-7c34-4703-9d7f-613f67d3f071', '2025-08-24 19:24:14.000000', NULL, 2, NULL),
('38bf4cbf-651b-445c-93f5-d9f321d505f1', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: Constructor Property Promotion - Nullsafe Operator - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 11/03/2021\n👤 Chaîne: Program With Gio\n🎬 ID: T1PbFz-o6kw', 'Constructor Property Promotion - Nullsafe Operator - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('3980c4d2-7390-4788-9956-6a9134018592', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #134 - Intro And What Is Regular Expression\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: V-8vs_teVlo\n📊 Position: 134', 'Learn JavaScript In Arabic 2021 - #134 - Intro And What Is Regular Expression', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('39995ff7-cd31-4cbf-9abd-a3291286ec4b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #14 - Lists - UL, OL, DL\n⏱️ Durée: N/A\n📅 Publié le: 10/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 8Z7zR-UGjcQ\n📊 Position: 14', 'Learn HTML In Arabic 2021 - #14 - Lists - UL, OL, DL', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 14, NULL),
('39c2898b-194f-46d8-ae54-95fb473e8354', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #105 - setInterval and clearInterval\n⏱️ Durée: N/A\n📅 Publié le: 26/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: -4tIbTx55nQ\n📊 Position: 105', 'Learn JavaScript In Arabic 2021 - #105 - setInterval and clearInterval', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('3a00ab8a-b85c-4e7d-9a66-12f06d84e0fc', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #152 - The End And Resources\n⏱️ Durée: N/A\n📅 Publié le: 05/10/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: OwV5R8Qy1e4\n📊 Position: 152', 'Learn Python in Arabic #152 - The End And Resources', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 152, NULL),
('3a457092-f091-47f3-a377-387fbd89a429', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 26 - Pure Components\n⏱️ Durée: N/A\n📅 Publié le: 02/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: YCRuTT31qR0\n📊 Position: 26', 'ReactJS Tutorial - 26 - Pure Components', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('3a937ab6-2009-4684-833a-9408c97ff441', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 11 - Incorrect memo with Impure Component\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: orrme2ydRfs\n📊 Position: 88', 'React Render Tutorial - 11 - Incorrect memo with Impure Component', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('3c809403-5243-4523-9d62-5661d02e3119', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 22 - Wrapping HTML Elements\n⏱️ Durée: N/A\n📅 Publié le: 27/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: 4GchlC06ca0\n📊 Position: 115', 'React TypeScript Tutorial - 22 - Wrapping HTML Elements', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('3dae99e4-5e5f-4c0a-bf30-06a23b0d194d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #066 - Arrow Function Syntax\n⏱️ Durée: N/A\n📅 Publié le: 09/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: UdCzA_upIbw\n📊 Position: 66', 'Learn JavaScript In Arabic 2021 - #066 - Arrow Function Syntax', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('3e6de5c6-eace-4d63-a15a-c0a5cc68d717', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #22 - Audio\n⏱️ Durée: N/A\n📅 Publié le: 12/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: KltQb6cJSd8\n📊 Position: 22', 'Learn HTML In Arabic 2021 - #22 - Audio', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 22, NULL),
('3f431180-190e-4c85-9312-69e5971cb282', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 3 - Typing Props\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: KpA6oEaCHtk\n📊 Position: 96', 'React TypeScript Tutorial - 3 - Typing Props', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('3fbee478-dc2b-4e93-81d5-d4ae69191fff', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #069 - Scope - Lexical (Static)\n⏱️ Durée: N/A\n📅 Publié le: 09/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: mM8U1qOq2hg\n📊 Position: 69', 'Learn JavaScript In Arabic 2021 - #069 - Scope - Lexical (Static)', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('403ae40f-dc42-46b7-8b49-da5a01ef6864', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: Object Oriented PHP - Class Constants - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 29/06/2021\n👤 Chaîne: Program With Gio\n🎬 ID: bEGNvUxYf2o', 'Object Oriented PHP - Class Constants - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('428e57ba-55fb-4e49-9ec4-d7dd3dd950df', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #032 - Dictionary Methods Part Two\n⏱️ Durée: N/A\n📅 Publié le: 11/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: rgOdxQa830Q\n📊 Position: 32', 'Learn Python in Arabic #032 - Dictionary Methods Part Two', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 32, NULL),
('42ddd755-d167-4f0b-acbc-d002cb16e11b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 19 - useReducer (simple state & action)\n⏱️ Durée: N/A\n📅 Publié le: 01/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: IHJ-TO_1nME\n📊 Position: 62', 'React Hooks Tutorial - 19 - useReducer (simple state & action)', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('4337e443-4748-4d96-8fa4-330e350bb53e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #135 - Flask - Create And Extends HTML Templates\n⏱️ Durée: N/A\n📅 Publié le: 06/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: LeQaQde-RZc\n📊 Position: 135', 'Learn Python in Arabic #135 - Flask - Create And Extends HTML Templates', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 135, NULL),
('43c70040-d2cc-4a4f-be8f-a63bae6f71e2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #119 - Databases - SQLite Insert Data Into Database\n⏱️ Durée: N/A\n📅 Publié le: 18/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: JCjGtiKCYO4\n📊 Position: 119', 'Learn Python in Arabic #119 - Databases - SQLite Insert Data Into Database', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 119, NULL),
('44bd1c7c-009e-42a0-8789-87bd1964cb4d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #013 - Strings Methods Part One\n⏱️ Durée: N/A\n📅 Publié le: 06/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: HmDLsnLgt0M\n📊 Position: 13', 'Learn Python in Arabic #013 - Strings Methods Part One', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 13, NULL),
('44c72129-c95d-4fd4-b15b-247135e985a1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 12 - useReducer Hook\n⏱️ Durée: N/A\n📅 Publié le: 14/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: lSh9RyYcnPA\n📊 Position: 105', 'React TypeScript Tutorial - 12 - useReducer Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('45956f40-c5b9-45ae-8acb-40484db3362c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #135 - Regular Expressions - Modifiers\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: c5ZyMM0CKzk\n📊 Position: 135', 'Learn JavaScript In Arabic 2021 - #135 - Regular Expressions - Modifiers', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('45b3290f-0b61-4535-89a2-48da7f483ea4', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: How To Include Files In PHP - Include and Require - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 07/01/2021\n👤 Chaîne: Program With Gio\n🎬 ID: pQLO6l5lp-Y', 'How To Include Files In PHP - Include and Require - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('4694e7b6-aaa5-4895-a1a3-2525f110cd76', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: Full PHP 8 Tutorial - Learn PHP The Right Way\n⏱️ Durée: N/A\n📅 Publié le: 21/11/2020\n👤 Chaîne: Program With Gio\n🎬 ID: sVbEyFZKgqk', 'Full PHP 8 Tutorial - Learn PHP The Right Way', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('46c41d9c-9735-4c6a-833a-0d6ede9eda67', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 23 - Component Mounting Lifecycle Methods\n⏱️ Durée: N/A\n📅 Publié le: 24/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: KDXZibVdiEI\n📊 Position: 23', 'ReactJS Tutorial - 23 - Component Mounting Lifecycle Methods', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('46cff3ed-f5f3-4223-9327-b45fb247a960', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 13 - useReducer Strict Action Types\n⏱️ Durée: N/A\n📅 Publié le: 14/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: bcmes6hUO3U\n📊 Position: 106', 'React TypeScript Tutorial - 13 - useReducer Strict Action Types', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('48167780-c0bb-4df6-a5f9-b2ad8c1381f8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #041 - Control Flow - If, Elif, Else\n⏱️ Durée: N/A\n📅 Publié le: 15/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: v8ZehXS3XF0\n📊 Position: 41', 'Learn Python in Arabic #041 - Control Flow - If, Elif, Else', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 41, NULL),
('4833b958-43a6-4372-8c2b-f8a83ba702c5', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #130 - Advanced Lessons - Add Logging To Your Code\n⏱️ Durée: N/A\n📅 Publié le: 03/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: VwDzQKfYs_k\n📊 Position: 130', 'Learn Python in Arabic #130 - Advanced Lessons - Add Logging To Your Code', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 130, NULL),
('48358ced-2c0c-4881-91bd-fedf3218d07f', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP Traits - How They Work & Drawbacks - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 10/05/2021\n👤 Chaîne: Program With Gio\n🎬 ID: PMruqUC4Qpc', 'PHP Traits - How They Work & Drawbacks - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('484eac77-a9b7-495a-a8b3-57c70a7cad56', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #052 - Loop - For Advanced Example\n⏱️ Durée: N/A\n📅 Publié le: 19/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 2bK3u5qbzik\n📊 Position: 52', 'Learn JavaScript In Arabic 2021 - #052 - Loop - For Advanced Example', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('485e94a1-9f13-41eb-a879-f7fbb4c7a6ec', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 33 - useInput Custom Hook\n⏱️ Durée: N/A\n📅 Publié le: 05/08/2019\n👤 Chaîne: Codevolution\n🎬 ID: 6am-yn3ZLEw\n📊 Position: 76', 'React Hooks Tutorial - 33 - useInput Custom Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('488207a6-2495-4c1c-a806-1684c4260dda', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #078 - Modules Part 3 - Install External Packages\n⏱️ Durée: N/A\n📅 Publié le: 10/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: aA96q7oBdVk\n📊 Position: 78', 'Learn Python in Arabic #078 - Modules Part 3 - Install External Packages', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 78, NULL),
('48eaa4f4-e0e5-4015-8ab5-5d1c19450190', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #049 - Looping On Sequences\n⏱️ Durée: N/A\n📅 Publié le: 19/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: cgr2f_wmxmY\n📊 Position: 49', 'Learn JavaScript In Arabic 2021 - #049 - Looping On Sequences', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('48f52f50-c14a-418f-9b94-54c870ceee87', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 2 - Rendering\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: VPtL6dU0YXc\n📊 Position: 79', 'React Render Tutorial - 2 - Rendering', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('49c1a0d0-8122-4066-936a-0a8cde8baeac', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #083 - This Keyword\n⏱️ Durée: N/A\n📅 Publié le: 24/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: XnK3JYPtAJI\n📊 Position: 83', 'Learn JavaScript In Arabic 2021 - #083 - This Keyword', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('4a3da934-eb47-4646-829f-2ed02802c5fd', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #061 - Function Rest Parameters\n⏱️ Durée: N/A\n📅 Publié le: 31/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: XTZVhG90lM0\n📊 Position: 61', 'Learn JavaScript In Arabic 2021 - #061 - Function Rest Parameters', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('4afefc3a-e5ea-4203-89f5-414530921f8b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #060 - Function Packing Unpacking Keyword Arguments\n⏱️ Durée: N/A\n📅 Publié le: 30/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: pMeKs94OrxQ\n📊 Position: 60', 'Learn Python in Arabic #060 - Function Packing Unpacking Keyword Arguments', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 60, NULL),
('4b2a37ce-3e0f-4c4f-b0d4-9ec2cf0e1bda', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #122 - Databases - SQLite Update And Delete From Database\n⏱️ Durée: N/A\n📅 Publié le: 21/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 8B9EZt-4980\n📊 Position: 122', 'Learn Python in Arabic #122 - Databases - SQLite Update And Delete From Database', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 122, NULL),
('4b363bed-b94f-4044-8bd5-3bc18c9fd402', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: How To Create Functions In PHP - Functions Tutorial - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 10/01/2021\n👤 Chaîne: Program With Gio\n🎬 ID: ba1rulfNhLk', 'How To Create Functions In PHP - Functions Tutorial - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('4b63d19d-3b6b-4a26-8b0c-58c714700bc2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #099 - DOM Cloning\n⏱️ Durée: N/A\n📅 Publié le: 17/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: b3YxfLUzaFc\n📊 Position: 99', 'Learn JavaScript In Arabic 2021 - #099 - DOM Cloning', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('4bbed41d-0c74-4e46-accf-c6ee789ac75b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #147 - Numpy - Data Types And Control Array\n⏱️ Durée: N/A\n📅 Publié le: 13/08/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 630vRn-VzsM\n📊 Position: 147', 'Learn Python in Arabic #147 - Numpy - Data Types And Control Array', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 147, NULL),
('4caffe52-52bf-4e9e-93d2-5b9d6a926189', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #045 - Slicing Array\n⏱️ Durée: N/A\n📅 Publié le: 10/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: MLcZ-12YW0U\n📊 Position: 45', 'Learn JavaScript In Arabic 2021 - #045 - Slicing Array', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('4da014d6-d552-4b7a-bf9c-c44aeab5220f', NULL, NULL, NULL, NULL, b'1', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #01 - Introduction and What I Need To Learn\n⏱️ Durée: N/A\n📅 Publié le: 08/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 6QAELgirvjs\n📊 Position: 1', 'Learn HTML In Arabic 2021 - #01 - Introduction and What I Need To Learn', '43e97305-7c34-4703-9d7f-613f67d3f071', '2025-08-24 19:24:17.000000', NULL, 1, NULL),
('4dc0b3d1-b1d0-41b9-bc9c-4d3916899580', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 19 - Index as Key Anti-pattern\n⏱️ Durée: N/A\n📅 Publié le: 10/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: xlPxnc5uUPQ\n📊 Position: 19', 'ReactJS Tutorial - 19 - Index as Key Anti-pattern', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('4dcd1ec8-06d2-45ac-bcd9-6b1682230c25', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP Docker Tutorial - Nginx - PHPFPM VS Apache - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 03/03/2021\n👤 Chaîne: Program With Gio\n🎬 ID: I_9-xWmkh28', 'PHP Docker Tutorial - Nginx - PHPFPM VS Apache - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('4e073d7e-21cc-4eab-88bb-3f8b4943e5e1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 39 - Context (Part 2)\n⏱️ Durée: N/A\n📅 Publié le: 04/02/2019\n👤 Chaîne: Codevolution\n🎬 ID: lTjQjWemKgE\n📊 Position: 39', 'ReactJS Tutorial - 39 - Context (Part 2)', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('4e3c3bc9-7048-4cce-99ba-b0e27bc9582b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #109 - OOP Part 7 - Magic Methods\n⏱️ Durée: N/A\n📅 Publié le: 05/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: dz78-WPduag\n📊 Position: 109', 'Learn Python in Arabic #109 - OOP Part 7 - Magic Methods', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 109, NULL),
('4e5370a8-79cb-4953-b5b2-b4e1ee5efe27', NULL, NULL, NULL, NULL, b'1', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #152 - Class Static Properties And Methods\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: xFCh7Whz5gw\n📊 Position: 152', 'Learn JavaScript In Arabic 2021 - #152 - Class Static Properties And Methods', '610d61b5-e010-4217-8931-c56455400dd1', '2025-08-24 18:40:40.000000', NULL, 0, NULL),
('4f389cbe-d6bc-412c-994f-9fa47d1afddf', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #142 - Regular Expressions - Quantifiers Part 3\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: k0JeghEiRBg\n📊 Position: 142', 'Learn JavaScript In Arabic 2021 - #142 - Regular Expressions - Quantifiers Part 3', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('503bbec5-1ce7-4f99-84b6-f0008b6a9b28', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #089 - Installing And Use Pylint For Better Code\n⏱️ Durée: N/A\n📅 Publié le: 18/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: YvqKqam_3zY\n📊 Position: 89', 'Learn Python in Arabic #089 - Installing And Use Pylint For Better Code', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 89, NULL),
('5048879e-6474-4e2b-adfc-5d74bf78c9e9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #062 - Function Ultimate Practice\n⏱️ Durée: N/A\n📅 Publié le: 31/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: fx7IxbfDEFY\n📊 Position: 62', 'Learn JavaScript In Arabic 2021 - #062 - Function Ultimate Practice', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('50f48b40-e66c-4363-96a0-0d42ec6a4caa', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #092 - DOM Events\n⏱️ Durée: N/A\n📅 Publié le: 07/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: BFd05UsHP48\n📊 Position: 92', 'Learn JavaScript In Arabic 2021 - #092 - DOM Events', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('511a1bab-b716-46bc-80be-dfabd112775d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #125 - Databases - SQLite Create Skills App Part 3\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: Bi5BMs9fc80\n📊 Position: 125', 'Learn Python in Arabic #125 - Databases - SQLite Create Skills App Part 3', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 125, NULL),
('51c9ef55-2cec-4127-9695-0f03c10f3e1b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #022 - Operators Challenges\n⏱️ Durée: N/A\n📅 Publié le: 08/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: yCogS7sHyxk\n📊 Position: 22', 'Learn JavaScript In Arabic 2021 - #022 - Operators Challenges', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('52570e83-6652-4cf4-9f2b-4d8eae491e27', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #170 - JSON Syntax And Compare With JS Object\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: mCAe4RZSLrM\n📊 Position: 170', 'Learn JavaScript In Arabic 2021 - #170 - JSON Syntax And Compare With JS Object', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('52ad36fd-63d2-49e0-910f-741996ece482', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #074 - Built In Functions Part 6 Reduce\n⏱️ Durée: N/A\n📅 Publié le: 06/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: bgV0RHfRhB4\n📊 Position: 74', 'Learn Python in Arabic #074 - Built In Functions Part 6 Reduce', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 74, NULL),
('532d071e-b951-4a81-8f8a-384056951362', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #036 - Comparison Operators\n⏱️ Durée: N/A\n📅 Publié le: 13/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: bBxO141Jq6I\n📊 Position: 36', 'Learn Python in Arabic #036 - Comparison Operators', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 36, NULL),
('5343c4e4-9bd5-4578-a209-a54cf17809e4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #084 - Decorators - Function With Parameters\n⏱️ Durée: N/A\n📅 Publié le: 15/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: ZVCPwfyAcBE\n📊 Position: 84', 'Learn Python in Arabic #084 - Decorators - Function With Parameters', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 84, NULL),
('535c9e06-69c8-499b-8379-7bc183c232c9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #13 - Image And Deal With Paths\n⏱️ Durée: N/A\n📅 Publié le: 10/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: FmIUk3bWGmU\n📊 Position: 13', 'Learn HTML In Arabic 2021 - #13 - Image And Deal With Paths', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 13, NULL),
('53648277-cb21-4a6d-a5fd-eb24d804915d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 18 - Component Prop\n⏱️ Durée: N/A\n📅 Publié le: 21/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: qvdnTfyv7y8\n📊 Position: 111', 'React TypeScript Tutorial - 18 - Component Prop', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('53828a41-faf0-4514-bead-415228cf77a3', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #021 - Assignment Operators\n⏱️ Durée: N/A\n📅 Publié le: 08/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: n2BSsnzPr5c\n📊 Position: 21', 'Learn JavaScript In Arabic 2021 - #021 - Assignment Operators', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('54099a64-1551-4527-a994-2d638b67bc89', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 14 - Context\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: QIhKdivu0ok\n📊 Position: 91', 'React Render Tutorial - 14 - Context', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('5540fafc-e771-46a2-9978-ceb1a4e22649', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #12 - Links - Anchor Tag\n⏱️ Durée: N/A\n📅 Publié le: 10/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 7TQhxAOjd1w\n📊 Position: 12', 'Learn HTML In Arabic 2021 - #12 - Links - Anchor Tag', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 12, NULL),
('5549881d-73b5-4a8e-b0d1-2bc5af862a23', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 36 - Render Props (Part 1)\n⏱️ Durée: N/A\n📅 Publié le: 28/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: NdapMDgNhtE\n📊 Position: 36', 'ReactJS Tutorial - 36 - Render Props (Part 1)', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('565b1f6d-9167-4b69-9699-e6687eaed396', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #047 - Array Challenge\n⏱️ Durée: N/A\n📅 Publié le: 10/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: YSxfPXLfSQM\n📊 Position: 47', 'Learn JavaScript In Arabic 2021 - #047 - Array Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('570c188c-5413-460e-941e-73b6c2a4211f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 22 - Component Lifecycle Methods\n⏱️ Durée: N/A\n📅 Publié le: 24/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: qnN_FuFNq2g\n📊 Position: 22', 'ReactJS Tutorial - 22 - Component Lifecycle Methods', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('574b6081-59fe-489c-9b0f-48c4398e1bdb', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #151 - Update Properties And Built In Constructors\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: vBqlMWCejSA\n📊 Position: 151', 'Learn JavaScript In Arabic 2021 - #151 - Update Properties And Built In Constructors', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('5794816c-c880-4aeb-8e34-0f0113172947', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #151 - Virtual Environment Part 2\n⏱️ Durée: N/A\n📅 Publié le: 05/10/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: holkKfN7qhY\n📊 Position: 151', 'Learn Python in Arabic #151 - Virtual Environment Part 2', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 151, NULL),
('590a25a1-eae8-4eb6-b008-04b5c2a9bef5', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #21 - Layout With Semantic Elements\n⏱️ Durée: N/A\n📅 Publié le: 12/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: uj5lC-GQPEw\n📊 Position: 21', 'Learn HTML In Arabic 2021 - #21 - Layout With Semantic Elements', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 21, NULL),
('59230eee-5df0-4625-8e50-deea5fbd8d55', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #015 - Concatenation\n⏱️ Durée: N/A\n📅 Publié le: 02/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: ikK5I2gcrag\n📊 Position: 15', 'Learn JavaScript In Arabic 2021 - #015 - Concatenation', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('592c8645-5315-4522-a17f-4fe5e42c7b7b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #125 - Map Data Type Vs Object\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: VN8btoo2DII\n📊 Position: 125', 'Learn JavaScript In Arabic 2021 - #125 - Map Data Type Vs Object', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('59bec55a-1d17-40da-b8ec-b67dee447496', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #113 - OOP Part 11 -  Encapsulation\n⏱️ Durée: N/A\n📅 Publié le: 08/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: _zJ1nQto7Mw\n📊 Position: 113', 'Learn Python in Arabic #113 - OOP Part 11 -  Encapsulation', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 113, NULL),
('59d885a2-7678-47e3-87b1-275a41893b43', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #122 - Destructuring Challenge\n⏱️ Durée: N/A\n📅 Publié le: 10/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: n21fO9TER7c\n📊 Position: 122', 'Learn JavaScript In Arabic 2021 - #122 - Destructuring Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('5a1c9d7f-ef8b-4124-a4cc-c9d4eb4e06b9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 9 - Questions on Optimization\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: 8T1TRh8xDig\n📊 Position: 86', 'React Render Tutorial - 9 - Questions on Optimization', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('5a622843-e2c0-4ee8-9d8d-61c33517c1ff', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: What Are Expressions In PHP & How They Are Evaluated - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 14/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: bPntels5hw8', 'What Are Expressions In PHP & How They Are Evaluated - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('5a9b0b72-6b5f-4916-9739-90a6c38da2e9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #027 - String Methods Part 1\n⏱️ Durée: N/A\n📅 Publié le: 19/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: GtmsTGAq64s\n📊 Position: 27', 'Learn JavaScript In Arabic 2021 - #027 - String Methods Part 1', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('5b019e62-28bc-4a92-8bb9-421db4853e32', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #088 - Check Attributes And Examples\n⏱️ Durée: N/A\n📅 Publié le: 07/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: H6KTmUWx9A0\n📊 Position: 88', 'Learn JavaScript In Arabic 2021 - #088 - Check Attributes And Examples', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('5b1439ad-5e45-4881-8033-1b97a1f22a17', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #093 - Debugging Code\n⏱️ Durée: N/A\n📅 Publié le: 20/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: U2ePyJsiVdw\n📊 Position: 93', 'Learn Python in Arabic #093 - Debugging Code', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 93, NULL),
('5b8f7087-594e-4c00-9c5a-cab2ce5f0320', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #104 - setTimeout and clearTimeout\n⏱️ Durée: N/A\n📅 Publié le: 26/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: vwERdirszK4\n📊 Position: 104', 'Learn JavaScript In Arabic 2021 - #104 - setTimeout and clearTimeout', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('5be7ad01-e295-4610-be78-7146266e8691', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #058 - Function Packing, Unpacking Arguments\n⏱️ Durée: N/A\n📅 Publié le: 26/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 61i7VvPLVns\n📊 Position: 58', 'Learn Python in Arabic #058 - Function Packing, Unpacking Arguments', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 58, NULL),
('5c537805-563f-4b93-84f3-dbca0e429ad9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #101 - Regular Expressions Part 7 Re Module Split & Sub\n⏱️ Durée: N/A\n📅 Publié le: 25/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: ZGizsqwe4ps\n📊 Position: 101', 'Learn Python in Arabic #101 - Regular Expressions Part 7 Re Module Split & Sub', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 101, NULL),
('5d968481-9fd5-4532-9a55-2c1fd9672ec4', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: What Are PHP Magic Methods & How They Work - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 27/04/2021\n👤 Chaîne: Program With Gio\n🎬 ID: nCxnzj83poQ', 'What Are PHP Magic Methods & How They Work - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('5decd373-0c52-4fa8-8039-9debe9b8575a', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #36 - ARIA And Screen Readers\n⏱️ Durée: N/A\n📅 Publié le: 25/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: UnTxFfbpqco\n📊 Position: 36', 'Learn HTML In Arabic 2021 - #36 - ARIA And Screen Readers', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 36, NULL),
('5dfc725e-7946-4032-9fd1-24347cf2e861', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 40 - Context (Part 3)\n⏱️ Durée: N/A\n📅 Publié le: 04/02/2019\n👤 Chaîne: Codevolution\n🎬 ID: A9WlkhdLnn0\n📊 Position: 40', 'ReactJS Tutorial - 40 - Context (Part 3)', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('5e003718-1860-4bee-8176-734ca86c2a46', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 10 - Incorrect memo with children\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: fVnnPImZ6a8\n📊 Position: 87', 'React Render Tutorial - 10 - Incorrect memo with children', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('5e324353-0269-4e07-ad03-8383779288ee', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #106 - OOP Part 4 - Instance Attributes And Methods Part 2\n⏱️ Durée: N/A\n📅 Publié le: 01/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: ImXpb95dXGc\n📊 Position: 106', 'Learn Python in Arabic #106 - OOP Part 4 - Instance Attributes And Methods Part 2', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 106, NULL),
('5f05c9fb-117c-4737-89b2-08b8eba913c7', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #108 - OOP Part 6 - Class Methods And Static Methods\n⏱️ Durée: N/A\n📅 Publié le: 05/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: GQVGcJblo6U\n📊 Position: 108', 'Learn Python in Arabic #108 - OOP Part 6 - Class Methods And Static Methods', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 108, NULL),
('5fc56400-11df-41fe-bddd-989d1b89661b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #040 - Array Big Introduction\n⏱️ Durée: N/A\n📅 Publié le: 10/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: MLVJhya1CV0\n📊 Position: 40', 'Learn JavaScript In Arabic 2021 - #040 - Array Big Introduction', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('60013e32-bb1b-46e7-bf3c-ef29053e71e1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 9 - useState Hook\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: 2NKNjeB0WVs\n📊 Position: 102', 'React TypeScript Tutorial - 9 - useState Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('60a0c65d-66e7-419a-8fd2-3c60aa2f2864', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #177 - Request And Response From Real API\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: -RmWQYMGeIs\n📊 Position: 177', 'Learn JavaScript In Arabic 2021 - #177 - Request And Response From Real API', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('6177fb39-96a7-48a0-8cb8-7438021a1a35', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #34 - iFrame, Pre, Code\n⏱️ Durée: N/A\n📅 Publié le: 20/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: aycYLVSOtZo\n📊 Position: 34', 'Learn HTML In Arabic 2021 - #34 - iFrame, Pre, Code', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 34, NULL),
('6178e6cf-cdb7-406a-9ffd-92e29a2755aa', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #014 - String Syntax And Character Escape Sequences\n⏱️ Durée: N/A\n📅 Publié le: 02/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: TzWla9f9VCY\n📊 Position: 14', 'Learn JavaScript In Arabic 2021 - #014 - String Syntax And Character Escape Sequences', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('633981ea-96da-4ed7-ad24-42c5a5710cfd', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #132 - Spread Syntax And Use Cases\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: D9UdBHoAOzg\n📊 Position: 132', 'Learn JavaScript In Arabic 2021 - #132 - Spread Syntax And Use Cases', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('634b3d72-3c9b-4aba-ba2f-305dc65f2724', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 32 - useCounter Custom Hook\n⏱️ Durée: N/A\n📅 Publié le: 05/08/2019\n👤 Chaîne: Codevolution\n🎬 ID: W3_GIiN-nuc\n📊 Position: 75', 'React Hooks Tutorial - 32 - useCounter Custom Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('63e4133b-1bcc-4fb4-94a8-db0cce612e11', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 20 - Restricting Props\n⏱️ Durée: N/A\n📅 Publié le: 23/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: yqn9Fkv7f2M\n📊 Position: 113', 'React TypeScript Tutorial - 20 - Restricting Props', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('652da11b-f8a8-4a08-9014-e4eddbfdb5aa', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 1 - Introduction\n⏱️ Durée: N/A\n📅 Publié le: 13/05/2019\n👤 Chaîne: Codevolution\n🎬 ID: cF2lQ_gZeA8\n📊 Position: 44', 'React Hooks Tutorial - 1 - Introduction', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('653c4eaa-dcb1-4a91-8fc7-dac4819a64c1', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: How To Install PHP & What Are Web Servers - PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2020\n👤 Chaîne: Program With Gio\n🎬 ID: KgUp3FomMoc', 'How To Install PHP & What Are Web Servers - PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('6579c3a7-bf00-4bb3-b6b6-33101589ecc8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 2 - Getting Started\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: Kt4PQlcLHco\n📊 Position: 95', 'React TypeScript Tutorial - 2 - Getting Started', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('658e88ce-e4c5-4a8f-995d-ab12142e047e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 33 - Higher Order Components (Part 1)\n⏱️ Durée: N/A\n📅 Publié le: 21/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: B6aNv8nkUSw\n📊 Position: 33', 'ReactJS Tutorial - 33 - Higher Order Components (Part 1)', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('681bc5ff-1997-4eef-8137-0d358bba7e85', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: Control Structures in PHP - Conditional Statements - if/else - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 27/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: PUWrc6vzRMw', 'Control Structures in PHP - Conditional Statements - if/else - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('687a01b2-0375-4381-afd3-35ef4f9c2f84', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #028 - String Methods Part 2\n⏱️ Durée: N/A\n📅 Publié le: 19/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 3h2FBrcNOMQ\n📊 Position: 28', 'Learn JavaScript In Arabic 2021 - #028 - String Methods Part 2', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('68894b2c-208f-4be1-b268-b13f575436d8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 3 - useState with previous state\n⏱️ Durée: N/A\n📅 Publié le: 21/05/2019\n👤 Chaîne: Codevolution\n🎬 ID: d0plTCQgsXs\n📊 Position: 46', 'React Hooks Tutorial - 3 - useState with previous state', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('68f3b2cd-9367-4e1d-a498-5c05d007aef6', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 25 - useState vs useReducer\n⏱️ Durée: N/A\n📅 Publié le: 15/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: 3VClygDRSsU\n📊 Position: 68', 'React Hooks Tutorial - 25 - useState vs useReducer', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('68f6b124-b5f6-4a72-a158-bbc3a432cf67', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: Basic Apache Webserver Configuration & Virtual Hosts - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 04/02/2021\n👤 Chaîne: Program With Gio\n🎬 ID: ytVPiYILz80', 'Basic Apache Webserver Configuration & Virtual Hosts - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('6c0b86ac-69fe-4b99-87a9-14e875405092', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 7 - Same Element Reference\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: K19dWjcI1Jk\n📊 Position: 84', 'React Render Tutorial - 7 - Same Element Reference', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('6c2a032d-1e2b-4042-aab5-0f0734203293', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #017 - Strings Formatting The Old Way\n⏱️ Durée: N/A\n📅 Publié le: 07/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: m_OUIywn_XE\n📊 Position: 17', 'Learn Python in Arabic #017 - Strings Formatting The Old Way', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 17, NULL),
('6c8a2e3f-65c9-443b-ab2e-f59622801047', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', b'0', '📹 Vidéo YouTube: Introduction au cours et présentation des objectifs\n⏱️ Durée: 10:30\n🎬 ID: dQw4w9WgXcQ\n👀 Vues: 15K', 'Introduction au cours et présentation des objectifs', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('6d5e4929-ebe3-42c3-a9e0-9e5958359794', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #001 - Introduction And What Is JavaScript ?\n⏱️ Durée: N/A\n📅 Publié le: 26/05/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: GM6dQBmc-Xg\n📊 Position: 1', 'Learn JavaScript In Arabic 2021 - #001 - Introduction And What Is JavaScript ?', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('6d661c4c-db28-43f4-ac4a-1fd79e263558', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #089 - Create And Append Elements\n⏱️ Durée: N/A\n📅 Publié le: 07/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: JNCu3XIjluk\n📊 Position: 89', 'Learn JavaScript In Arabic 2021 - #089 - Create And Append Elements', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('6d851795-0fa7-405c-9a33-3ccb5d8ebfe7', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: PHP Operator Precedence & Associativity - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 21/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: pmX_-x3LX-k', 'PHP Operator Precedence & Associativity - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('6dcc20b0-90ce-40c2-a193-13e6fdbd5865', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #20 - Layout With Div And Classes\n⏱️ Durée: N/A\n📅 Publié le: 12/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: r6LhFImQxeE\n📊 Position: 20', 'Learn HTML In Arabic 2021 - #20 - Layout With Div And Classes', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 20, NULL),
('6ea14e0b-d971-422c-b0c8-0fdb678b7b40', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #03 - First Project And First Page\n⏱️ Durée: N/A\n📅 Publié le: 08/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: QG5aEmS9Fu0\n📊 Position: 3', 'Learn HTML In Arabic 2021 - #03 - First Project And First Page', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 3, NULL),
('6ebe5eb0-422d-409a-815d-3e8f09599331', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #169 - What Is JSON\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: VA_AROETZ58\n📊 Position: 169', 'Learn JavaScript In Arabic 2021 - #169 - What Is JSON', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('6f1bc96c-8de1-48f5-b4e0-1279d82702d7', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #057 - Function Parameters And Arguments\n⏱️ Durée: N/A\n📅 Publié le: 26/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: CCMKMBGUxkc\n📊 Position: 57', 'Learn Python in Arabic #057 - Function Parameters And Arguments', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 57, NULL),
('6f31c78f-3ec6-4425-bfdf-b1cbd5735926', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #068 - Files Handling Part 4 Important Info\n⏱️ Durée: N/A\n📅 Publié le: 02/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: wwe40Ngpp3A\n📊 Position: 68', 'Learn Python in Arabic #068 - Files Handling Part 4 Important Info', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 68, NULL),
('6f7d7365-f8a2-45e3-ab7c-9e0bc47cf598', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #021 - Lists\n⏱️ Durée: N/A\n📅 Publié le: 08/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: EpZH9JozUzA\n📊 Position: 21', 'Learn Python in Arabic #021 - Lists', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 21, NULL),
('707cd0b7-93d9-4a1e-a82e-1aaaeee59522', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #16 - Span And Break And Horizontal Rule\n⏱️ Durée: N/A\n📅 Publié le: 11/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: T2myRpY2iN4\n📊 Position: 16', 'Learn HTML In Arabic 2021 - #16 - Span And Break And Horizontal Rule', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 16, NULL),
('71baed06-312e-4371-8990-6953242218a3', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #126 - Map Methods\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: xLfjINocEok\n📊 Position: 126', 'Learn JavaScript In Arabic 2021 - #126 - Map Methods', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('71dc8757-d3cc-4644-99f0-a83b22b14c43', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #144 - Regular Expressions - Form Validation\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: tFtDqOzD1g0\n📊 Position: 144', 'Learn JavaScript In Arabic 2021 - #144 - Regular Expressions - Form Validation', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('72538d04-a051-48e8-8013-57787d70d3bc', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #074 - Higher Order Functions - Filter Practice\n⏱️ Durée: N/A\n📅 Publié le: 18/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: -7UzTnJeUL8\n📊 Position: 74', 'Learn JavaScript In Arabic 2021 - #074 - Higher Order Functions - Filter Practice', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('725757bb-81af-47e0-aa2b-bef1a3987df0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #058 - Function Advanced Examples\n⏱️ Durée: N/A\n📅 Publié le: 31/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: zIy3YMFhy-o\n📊 Position: 58', 'Learn JavaScript In Arabic 2021 - #058 - Function Advanced Examples', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('72d06d3e-3e6a-48fa-bafd-07709ac4febc', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: PHP Array Data Type - Indexed, Associative & Multi-Dimensional Arrays - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 12/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: C8ZFLq24g_A', 'PHP Array Data Type - Indexed, Associative & Multi-Dimensional Arrays - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('73ec7191-1b58-4f28-88c4-37b2dea63a32', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #054 - Loop - Break Continue Pass\n⏱️ Durée: N/A\n📅 Publié le: 22/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: KtjJxOr5sp0\n📊 Position: 54', 'Learn Python in Arabic #054 - Loop - Break Continue Pass', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 54, NULL);
INSERT INTO `taches` (`id`, `created_by`, `created_date`, `modified_by`, `modified_date`, `completed`, `description`, `name`, `chapitre_id`, `date_validation`, `ordre`, `tache_order`, `markdown_content`) VALUES
('745e28e8-9f47-467c-a303-22d773d89b27', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 24 - Polymorphic Components\n⏱️ Durée: N/A\n📅 Publié le: 29/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: uZ8GZm5KEXY\n📊 Position: 117', 'React TypeScript Tutorial - 24 - Polymorphic Components', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('748e7ba8-86e6-49a8-a6d5-bf915cb8b452', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #109 - Scroll, ScrollTo, ScrollBy, Focus, Print, Stop\n⏱️ Durée: N/A\n📅 Publié le: 26/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: kJslAJD39Nk\n📊 Position: 109', 'Learn JavaScript In Arabic 2021 - #109 - Scroll, ScrollTo, ScrollBy, Focus, Print, Stop', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('74a0e581-8896-4810-9429-739975bf0e58', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP Anonymous Classes - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 14/05/2021\n👤 Chaîne: Program With Gio\n🎬 ID: zQ4Znj3RT3E', 'PHP Anonymous Classes - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('74dad5c8-36ef-4b44-b5ab-b389334fce30', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #130 - Array.some Method\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: nrmA_yGlG0g\n📊 Position: 130', 'Learn JavaScript In Arabic 2021 - #130 - Array.some Method', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('757cdd82-fe0c-4d9b-bdb2-a8524b522171', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #128 - Array.from Method\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: gaesHQz41oc\n📊 Position: 128', 'Learn JavaScript In Arabic 2021 - #128 - Array.from Method', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('75d61e68-6527-4a0d-bec1-40f4e15bf1db', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 31 - useDocumentTitle Custom Hook\n⏱️ Durée: N/A\n📅 Publié le: 05/08/2019\n👤 Chaîne: Codevolution\n🎬 ID: 4yp6T-hF5ZY\n📊 Position: 74', 'React Hooks Tutorial - 31 - useDocumentTitle Custom Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('75fe8877-37a3-4a5f-a6eb-4ea607af0fe0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #062 - Function Scope\n⏱️ Durée: N/A\n📅 Publié le: 30/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: VQHLn1wuDBw\n📊 Position: 62', 'Learn Python in Arabic #062 - Function Scope', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 62, NULL),
('764fda75-dead-46c1-b168-ca5f68637092', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #05 - Comments And Use Cases\n⏱️ Durée: N/A\n📅 Publié le: 08/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 3lXuWHtm7PM\n📊 Position: 5', 'Learn HTML In Arabic 2021 - #05 - Comments And Use Cases', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 5, NULL),
('7652e571-b2ca-4077-8c9a-58823b1bbcd1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #004 - Comments And How To Use It\n⏱️ Durée: N/A\n📅 Publié le: 02/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: YsENRLNaYug\n📊 Position: 4', 'Learn Python in Arabic #004 - Comments And How To Use It', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 4, NULL),
('78a84398-fc3f-4de1-8a78-f5f55941496d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #111 - Local Storage\n⏱️ Durée: N/A\n📅 Publié le: 08/10/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: n64yffJXsHY\n📊 Position: 111', 'Learn JavaScript In Arabic 2021 - #111 - Local Storage', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('78ff3c80-4cff-4c14-a69a-7c2b8812416e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 7 - useEffect after render\n⏱️ Durée: N/A\n📅 Publié le: 27/05/2019\n👤 Chaîne: Codevolution\n🎬 ID: nAuWOnFMlOw\n📊 Position: 50', 'React Hooks Tutorial - 7 - useEffect after render', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('7936460b-150c-468f-9fed-cc2877cee6b7', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 28 - useRef Hook Part 1\n⏱️ Durée: N/A\n📅 Publié le: 29/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: yCS2m01bQ6w\n📊 Position: 71', 'React Hooks Tutorial - 28 - useRef Hook Part 1', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('79517e07-7c72-4ee0-8680-3aaad6da8e72', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 37 - Render Props (Part 2)\n⏱️ Durée: N/A\n📅 Publié le: 28/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: EZil2OTyB4w\n📊 Position: 37', 'ReactJS Tutorial - 37 - Render Props (Part 2)', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('79a6f1c7-1bd3-412a-bc3e-c267e8d5a208', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #133 - Flask - Intro And Your First Page\n⏱️ Durée: N/A\n📅 Publié le: 06/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: Ze_lPWFQmXI\n📊 Position: 133', 'Learn Python in Arabic #133 - Flask - Intro And Your First Page', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 133, NULL),
('79f64b64-a823-434a-9fb5-4520a0279a0b', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: Static Properties & Methods In Object Oriented PHP -  Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 25/03/2021\n👤 Chaîne: Program With Gio\n🎬 ID: 6VVN-2SCx7Q', 'Static Properties & Methods In Object Oriented PHP -  Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('7a15c03b-a9b3-4c9e-9650-e56015003caa', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #102 - What Is BOM?\n⏱️ Durée: N/A\n📅 Publié le: 26/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: KxhIRUjcdxQ\n📊 Position: 102', 'Learn JavaScript In Arabic 2021 - #102 - What Is BOM?', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('7b265155-753c-4d29-afe4-c1532d8befcd', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #075 - Built In Functions Part 7\n⏱️ Durée: N/A\n📅 Publié le: 06/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: nS-uled9biI\n📊 Position: 75', 'Learn Python in Arabic #075 - Built In Functions Part 7', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 75, NULL),
('7bf705fd-09f1-4a13-8273-e8fa2b67f017', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #044 - Sorting Arrays\n⏱️ Durée: N/A\n📅 Publié le: 10/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 1hOTVQKYtNY\n📊 Position: 44', 'Learn JavaScript In Arabic 2021 - #044 - Sorting Arrays', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('7c5bb46d-774d-4764-9b9a-7cb5c97b3cc8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #093 - Validate Form And Prevent Default\n⏱️ Durée: N/A\n📅 Publié le: 07/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: Iq0K54HzdGs\n📊 Position: 93', 'Learn JavaScript In Arabic 2021 - #093 - Validate Form And Prevent Default', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('7c8411f7-6dad-495c-abd4-f787f024a8bc', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 6 - Class Components\n⏱️ Durée: N/A\n📅 Publié le: 29/10/2018\n👤 Chaîne: Codevolution\n🎬 ID: lnV34uLEzis\n📊 Position: 6', 'ReactJS Tutorial - 6 - Class Components', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('7caf2002-5e83-44c3-a8d7-90f53bfd4aae', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', b'0', '📹 Vidéo YouTube: Concepts fondamentaux et théorie de base\n⏱️ Durée: 15:45\n🎬 ID: jNQXAC9IVRw\n👀 Vues: 23K', 'Concepts fondamentaux et théorie de base', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('7d1f513f-7917-440d-8a89-6b8ca6982bbd', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #013 - Var, Let, Const Compare\n⏱️ Durée: N/A\n📅 Publié le: 02/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: gyWwPypW4OU\n📊 Position: 13', 'Learn JavaScript In Arabic 2021 - #013 - Var, Let, Const Compare', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('7d695eac-f24e-43fd-87b9-33b3c94df738', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #112 - Local Storage Color Application Practice\n⏱️ Durée: N/A\n📅 Publié le: 08/10/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: QsGN8B8g8QE\n📊 Position: 112', 'Learn JavaScript In Arabic 2021 - #112 - Local Storage Color Application Practice', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('7d890f56-7e5f-4ac1-9438-cc2742b8871c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #142 - Numpy - Intro\n⏱️ Durée: N/A\n📅 Publié le: 23/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: AFIaWjcUgW8\n📊 Position: 142', 'Learn Python in Arabic #142 - Numpy - Intro', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 142, NULL),
('7e33f75b-1399-4c21-83e3-b31491a61a0f', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: PHP Operators Part 2 - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 21/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: gCVlQdbddXY', 'PHP Operators Part 2 - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('7f6186bc-5bc1-40cc-bdd3-f9f6113ec1a3', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 1 - Introduction\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: TiSGujM22OI\n📊 Position: 94', 'React TypeScript Tutorial - 1 - Introduction', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('7fafe9bb-9e26-4960-a515-5edebc5e500e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 32 - Error Boundary\n⏱️ Durée: N/A\n📅 Publié le: 14/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: DNYXgtZBRPE\n📊 Position: 32', 'ReactJS Tutorial - 32 - Error Boundary', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('809a42ed-f131-444a-9295-5a81fcb8a37e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #121 - Databases - SQLite Training On Everything\n⏱️ Durée: N/A\n📅 Publié le: 21/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 4dhxFHgsLyY\n📊 Position: 121', 'Learn Python in Arabic #121 - Databases - SQLite Training On Everything', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 121, NULL),
('8158d02c-3398-4f7f-9358-4b9c46269ce9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #146 - Regular Expressions - Challenge\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: _n_oiZRqH_k\n📊 Position: 146', 'Learn JavaScript In Arabic 2021 - #146 - Regular Expressions - Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('825707c9-208b-4c41-a2d2-473e8fe3a321', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #173 - Asynchronous vs Synchronous Programming\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: qsncfaOUpyg\n📊 Position: 173', 'Learn JavaScript In Arabic 2021 - #173 - Asynchronous vs Synchronous Programming', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('82bafaa9-1d4a-4a12-9949-c765ac9e6d20', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #164 - Generator Function Introduction\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: 6t4YL6aa2XU\n📊 Position: 164', 'Learn JavaScript In Arabic 2021 - #164 - Generator Function Introduction', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('82c1bd73-00f4-4683-92dd-b35c1a4fa8a7', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #04 - Head And Nested Elements\n⏱️ Durée: N/A\n📅 Publié le: 08/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: dVgTBEYCseU\n📊 Position: 4', 'Learn HTML In Arabic 2021 - #04 - Head And Nested Elements', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 4, NULL),
('8337dafb-0909-4ae3-b0d1-4ba0450d7d06', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #032 - Logical Operators\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: SR3wFWdsEaM\n📊 Position: 32', 'Learn JavaScript In Arabic 2021 - #032 - Logical Operators', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('840753d7-a115-4e49-8cc6-13098593c126', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #030 - Dictionary\n⏱️ Durée: N/A\n📅 Publié le: 11/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: BQ7jFrysbQU\n📊 Position: 30', 'Learn Python in Arabic #030 - Dictionary', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 30, NULL),
('85115ef3-371a-4d34-bfcf-6497604ccabd', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #124 - Set vs WeakSet And Garbage Collector\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: umjMxxzvYsI\n📊 Position: 124', 'Learn JavaScript In Arabic 2021 - #124 - Set vs WeakSet And Garbage Collector', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('8521550f-979e-41ec-9761-5f1c7796e1f2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #187 - Try, Catch And Finally With Fetch\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: nb3Hh-gAbM4\n📊 Position: 187', 'Learn JavaScript In Arabic 2021 - #187 - Try, Catch And Finally With Fetch', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('8527e5ca-4fc7-427d-b6d4-68c9021e2702', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 34 - Higher Order Components (Part 2)\n⏱️ Durée: N/A\n📅 Publié le: 21/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: rsBQj6X7UK8\n📊 Position: 34', 'ReactJS Tutorial - 34 - Higher Order Components (Part 2)', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('8587857c-c225-4314-b9c8-9e96ec345064', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 43 - HTTP Post Request\n⏱️ Durée: N/A\n📅 Publié le: 11/02/2019\n👤 Chaîne: Codevolution\n🎬 ID: x9UEDRbLhJE\n📊 Position: 43', 'ReactJS Tutorial - 43 - HTTP Post Request', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('86268d8a-d1bb-436f-ba39-a0758d7bd22a', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #041 - Using Length With Array\n⏱️ Durée: N/A\n📅 Publié le: 10/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: COMiJl7l6kw\n📊 Position: 41', 'Learn JavaScript In Arabic 2021 - #041 - Using Length With Array', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('86b900c5-6ea2-4cfd-b845-690395f49d2d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #085 - Decorators - Practical Speed Test\n⏱️ Durée: N/A\n📅 Publié le: 15/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: WQk_j8KMExY\n📊 Position: 85', 'Learn Python in Arabic #085 - Decorators - Practical Speed Test', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 85, NULL),
('874bc121-1d14-47bf-a297-4d16639505a8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #26 - Form Part 3 - Action, Name, Method\n⏱️ Durée: N/A\n📅 Publié le: 15/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: Anfn7RzoDHw\n📊 Position: 26', 'Learn HTML In Arabic 2021 - #26 - Form Part 3 - Action, Name, Method', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 26, NULL),
('87d996e7-bcc1-4f18-98fb-eb1c8faaa6bb', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #016 - Template Literals Template Strings\n⏱️ Durée: N/A\n📅 Publié le: 02/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 8KjqKNlvVXk\n📊 Position: 16', 'Learn JavaScript In Arabic 2021 - #016 - Template Literals Template Strings', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('881c42a1-7c2b-4b73-b1b1-8a558d641daf', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: What Are Constants & Variable Variables In PHP - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 27/11/2020\n👤 Chaîne: Program With Gio\n🎬 ID: 6JtP8xk1U_k', 'What Are Constants & Variable Variables In PHP - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('88433c67-8ce9-4d74-9446-d2cd4fd6fdc0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #143 - Regular Expressions - Replace With Pattern\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: 08ny8Udc4Ug\n📊 Position: 143', 'Learn JavaScript In Arabic 2021 - #143 - Regular Expressions - Replace With Pattern', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('88780f5e-2044-49fb-b6fc-5ed0348e2593', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 29 - Refs with Class Components\n⏱️ Durée: N/A\n📅 Publié le: 07/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: 8aCXVC9Qmto\n📊 Position: 29', 'ReactJS Tutorial - 29 - Refs with Class Components', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('889b6535-7f11-42dd-980b-089a7dc5f3bc', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #003 - Setting Up Environment And Tools\n⏱️ Durée: N/A\n📅 Publié le: 26/05/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 5wAtDN_CLgI\n📊 Position: 3', 'Learn JavaScript In Arabic 2021 - #003 - Setting Up Environment And Tools', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('89195a31-87e4-42ef-b059-d87641e15970', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #33 - Q, BlockQuote, Wbr, Bdi, Button\n⏱️ Durée: N/A\n📅 Publié le: 20/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: AzjtVtxoBLc\n📊 Position: 33', 'Learn HTML In Arabic 2021 - #33 - Q, BlockQuote, Wbr, Bdi, Button', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 33, NULL),
('89cdce8b-06ff-425d-9b2a-53ce2157377c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 11 - setState\n⏱️ Durée: N/A\n📅 Publié le: 26/11/2018\n👤 Chaîne: Codevolution\n🎬 ID: uirRaVjRsf4\n📊 Position: 11', 'ReactJS Tutorial - 11 - setState', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('89d587c8-ba42-452c-93a6-d4189668cb3f', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: PHP Error Handling & Error Handlers - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 30/01/2021\n👤 Chaîne: Program With Gio\n🎬 ID: rQntgj7yink', 'PHP Error Handling & Error Handlers - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('8a23c677-8304-4cea-83d5-e5f8f3db8c55', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 4 - useState with object\n⏱️ Durée: N/A\n📅 Publié le: 21/05/2019\n👤 Chaîne: Codevolution\n🎬 ID: -3lL8oyev9w\n📊 Position: 47', 'React Hooks Tutorial - 4 - useState with object', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('8b099314-a315-4c45-a3e5-f7584eb15481', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #121 - Destructuring Mixed Content\n⏱️ Durée: N/A\n📅 Publié le: 10/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: I6mI4GW6Du4\n📊 Position: 121', 'Learn JavaScript In Arabic 2021 - #121 - Destructuring Mixed Content', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('8b25c73d-c8f6-48bd-81ef-f8454b7bfa5b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 6 - Parent and Child\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: b_DtnmQkhWM\n📊 Position: 83', 'React Render Tutorial - 6 - Parent and Child', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('8b360e61-7d04-4cd4-b549-27192d969833', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 7 - Hooks Update\n⏱️ Durée: N/A\n📅 Publié le: 29/10/2018\n👤 Chaîne: Codevolution\n🎬 ID: oecI26cWqzk\n📊 Position: 7', 'ReactJS Tutorial - 7 - Hooks Update', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('8b42406c-87b1-49a9-8d4f-0b891e72c747', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #027 - Set Methods Part One\n⏱️ Durée: N/A\n📅 Publié le: 09/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: N06_D5wWobg\n📊 Position: 27', 'Learn Python in Arabic #027 - Set Methods Part One', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 27, NULL),
('8b9d4814-4506-4b13-863e-a15cc091b104', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #023 - Lists Methods Part Two\n⏱️ Durée: N/A\n📅 Publié le: 08/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: pP0QJbJalik\n📊 Position: 23', 'Learn Python in Arabic #023 - Lists Methods Part Two', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 23, NULL),
('8cc00138-e7e1-4b53-a4a2-50a35bd8911e', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: PHP Data Types - Typecasting Overview & How It Works - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 01/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: KH4MmQsCDuw', 'PHP Data Types - Typecasting Overview & How It Works - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('8cce693b-bb92-46dc-81bd-c0b7f4a0811c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #004 - Work With Chrome Developer Tools\n⏱️ Durée: N/A\n📅 Publié le: 26/05/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: ig_1bvufUPo\n📊 Position: 4', 'Learn JavaScript In Arabic 2021 - #004 - Work With Chrome Developer Tools', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('8d6217cf-7e72-4338-b3e7-73828849276c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #037 - If Condition Challenge\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: qQ8AOc69GEI\n📊 Position: 37', 'Learn JavaScript In Arabic 2021 - #037 - If Condition Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('8db34629-bb3b-4272-bfdb-0579f2872104', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #090 - Product With Title And Description Practice\n⏱️ Durée: N/A\n📅 Publié le: 07/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: QQ6g0Yryh_s\n📊 Position: 90', 'Learn JavaScript In Arabic 2021 - #090 - Product With Title And Description Practice', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('8ddd3e1c-6ffd-435c-8ab5-474f9334b3b8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #124 - Databases - SQLite Create Skills App Part 2\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: hJjY4vzrduE\n📊 Position: 124', 'Learn Python in Arabic #124 - Databases - SQLite Create Skills App Part 2', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 124, NULL),
('8e7d269f-7524-49f6-9773-d205bab18dbb', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #096 - Regular Expressions Part 2 Quantifiers\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 3B8qYBBml68\n📊 Position: 96', 'Learn Python in Arabic #096 - Regular Expressions Part 2 Quantifiers', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 96, NULL),
('8f271e66-037c-4ba2-b78a-023f17e3a827', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #025 - Tuples And Methods Part Two\n⏱️ Durée: N/A\n📅 Publié le: 08/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: MDR7c5ozo7I\n📊 Position: 25', 'Learn Python in Arabic #025 - Tuples And Methods Part Two', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 25, NULL),
('8f476c23-4c44-4895-84a9-f1a7bcfb057e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #035 - Conditional Ternary Operator\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: zfBgIOaDBOM\n📊 Position: 35', 'Learn JavaScript In Arabic 2021 - #035 - Conditional Ternary Operator', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('8f6b22ec-c792-4f16-b44e-205ed4470418', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #115 - OOP Part 13 @Property Decorator\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: UgpyNxNiPRg\n📊 Position: 115', 'Learn Python in Arabic #115 - OOP Part 13 @Property Decorator', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 115, NULL),
('8fb38fd0-b5f7-4fb4-b1ad-540f8e80219a', NULL, NULL, NULL, NULL, b'1', '📹 Vidéo YouTube: Learn Python in Arabic #001 - Introduction And What\'s Python
⏱️ Durée: N/A
📅 Publié le: 01/04/2020
👤 Chaîne: Elzero Web School
🎬 ID: mvZHDpCHphk
📊 Position: 1', 'Learn Python in Arabic #001 - Introduction And What\'s Python', '9ecd129a-4682-4a41-be1d-cd0d381864e8', '2025-08-25 10:36:40.000000', NULL, 1, NULL),
('8fc7190e-a2ba-45ae-81fe-703ecbc60543', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 11 - useEffect with incorrect dependency\n⏱️ Durée: N/A\n📅 Publié le: 10/06/2019\n👤 Chaîne: Codevolution\n🎬 ID: SP-NrbQHFww\n📊 Position: 54', 'React Hooks Tutorial - 11 - useEffect with incorrect dependency', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('8ffcc574-1b2f-4f17-9d39-115aeeb6f5f1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 42 - HTTP GET Request\n⏱️ Durée: N/A\n📅 Publié le: 11/02/2019\n👤 Chaîne: Codevolution\n🎬 ID: NEYrSUM4Umw\n📊 Position: 42', 'ReactJS Tutorial - 42 - HTTP GET Request', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('90b5d066-d62b-404d-a283-b7e98e72a89d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 14 - useContext Hook\n⏱️ Durée: N/A\n📅 Publié le: 15/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: rbtTb9hLYS8\n📊 Position: 107', 'React TypeScript Tutorial - 14 - useContext Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('925b5346-45c2-4080-85be-a774119c7231', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #129 - Array.copyWithin Method\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: M5aiQTPJQ10\n📊 Position: 129', 'Learn JavaScript In Arabic 2021 - #129 - Array.copyWithin Method', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('927a00d1-8e5e-444c-aed5-3f9245e480b0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #185 - Async And Training\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: PI2zuNkELTs\n📊 Position: 185', 'Learn JavaScript In Arabic 2021 - #185 - Async And Training', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('9293d90d-1be5-4776-8f73-03f25e7a31b0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 21 - Template Literals and Exclude\n⏱️ Durée: N/A\n📅 Publié le: 27/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: jrnIh0RPeCw\n📊 Position: 114', 'React TypeScript Tutorial - 21 - Template Literals and Exclude', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('93433588-fed1-41c0-bfc2-d0c80047ce7a', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #016 - Strings Methods Part Four\n⏱️ Durée: N/A\n📅 Publié le: 06/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: jbV9d9H-udY\n📊 Position: 16', 'Learn Python in Arabic #016 - Strings Methods Part Four', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 16, NULL),
('934c706b-ed3e-47e1-b2dd-e0cdebddb97c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #024 - Tuples And Methods Part One\n⏱️ Durée: N/A\n📅 Publié le: 08/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: gwKxpFG_h_8\n📊 Position: 24', 'Learn Python in Arabic #024 - Tuples And Methods Part One', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 24, NULL),
('9449fe46-ccaa-408c-83e7-8e947a0497b6', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #118 - Destructuring Objects Part 1\n⏱️ Durée: N/A\n📅 Publié le: 10/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 4_McBh1NcAk\n📊 Position: 118', 'Learn JavaScript In Arabic 2021 - #118 - Destructuring Objects Part 1', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('951bd505-72cf-49dc-9bff-0d9d7dd20395', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #188 - The End And Advices\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: P2M11Inc6EM\n📊 Position: 188', 'Learn JavaScript In Arabic 2021 - #188 - The End And Advices', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('95f97eaa-6d80-4213-9573-c9446bd42047', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #127 - Map Vs WeakMap\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: kA3Xjh3WQlA\n📊 Position: 127', 'Learn JavaScript In Arabic 2021 - #127 - Map Vs WeakMap', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('967a1401-9e90-49c0-978e-912847a2ca3b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #082 - Create Object With New Keyword\n⏱️ Durée: N/A\n📅 Publié le: 24/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: OIu_q4Ekg3w\n📊 Position: 82', 'Learn JavaScript In Arabic 2021 - #082 - Create Object With New Keyword', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('96b5d3b5-4044-4c78-9ac9-f91166b6dc31', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 23 - Fetching data with useReducer Part 1\n⏱️ Durée: N/A\n📅 Publié le: 15/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: snzS7-73SEQ\n📊 Position: 66', 'React Hooks Tutorial - 23 - Fetching data with useReducer Part 1', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('96c0ffb3-abed-4c4f-a1fa-0785d0c36dc8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #025 - Math Object\n⏱️ Durée: N/A\n📅 Publié le: 19/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: xBNM5Zbnh8Q\n📊 Position: 25', 'Learn JavaScript In Arabic 2021 - #025 - Math Object', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('96fb26a8-c6e4-4468-bafb-56c55dc17d16', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #071 - Built In Functions Part 3\n⏱️ Durée: N/A\n📅 Publié le: 04/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: XRw7mArOyok\n📊 Position: 71', 'Learn Python in Arabic #071 - Built In Functions Part 3', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 71, NULL),
('97d9c38c-8ea1-411a-a953-6f390d1fe293', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 22 - useReducer with useContext\n⏱️ Durée: N/A\n📅 Publié le: 08/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: BCD2irXaVoE\n📊 Position: 65', 'React Hooks Tutorial - 22 - useReducer with useContext', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('98a0fd55-c582-4fd9-89ba-ebf116e92d1a', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #35 - Accessibility Intro\n⏱️ Durée: N/A\n📅 Publié le: 25/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: lSqXHePabFo\n📊 Position: 35', 'Learn HTML In Arabic 2021 - #35 - Accessibility Intro', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 35, NULL),
('9b01a8c6-6ee9-496d-9453-f093418b2d22', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #158 - Object Meta Data And Descriptor Part 2\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: IMy3si0WJkE\n📊 Position: 158', 'Learn JavaScript In Arabic 2021 - #158 - Object Meta Data And Descriptor Part 2', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('9be282f5-2f14-4856-8ff2-b41085861bcb', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn react-admin in 30 minutes\n⏱️ Durée: N/A\n📅 Publié le: 13/05/2024\n👤 Chaîne: Codevolution\n🎬 ID: vYnk_SxVJKE\n📊 Position: 120', 'Learn react-admin in 30 minutes', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('9c5532b8-2f2b-489b-8be5-ce6718ba6769', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #048 - Loop - While Training\'s
⏱️ Durée: N/A
📅 Publié le: 19/04/2020
👤 Chaîne: Elzero Web School
🎬 ID: 9rU2fImqSR4
📊 Position: 48', 'Learn Python in Arabic #048 - Loop - While Training\'s', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 48, NULL),
('9cab3513-6c65-4167-9bb5-25fac396b203', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #108 - Window History Object\n⏱️ Durée: N/A\n📅 Publié le: 26/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: UhQ0RIdCB3M\n📊 Position: 108', 'Learn JavaScript In Arabic 2021 - #108 - Window History Object', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('9cb4c01d-8ed7-4cd5-a9ee-e7143915bf4a', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: PHP Variable Scopes - Static Variables - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 15/01/2021\n👤 Chaîne: Program With Gio\n🎬 ID: et1aVZWMvVE', 'PHP Variable Scopes - Static Variables - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('9da32330-0cd3-46e8-aa56-7d7e63aebc19', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 10 - useState Future Value\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: LNpWuRUIR5A\n📊 Position: 103', 'React TypeScript Tutorial - 10 - useState Future Value', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('9db5034f-919a-4f4a-8f74-074a4488ba33', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #050 - Nested Loops And Trainings\n⏱️ Durée: N/A\n📅 Publié le: 19/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: xPAk_2sed_M\n📊 Position: 50', 'Learn JavaScript In Arabic 2021 - #050 - Nested Loops And Trainings', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('9dbd4412-8635-4171-b153-f279b7d9e267', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #078 - Higher Order Functions - Challenge\n⏱️ Durée: N/A\n📅 Publié le: 18/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: Wn-JbwQLAlA\n📊 Position: 78', 'Learn JavaScript In Arabic 2021 - #078 - Higher Order Functions - Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('9dd23b3b-cdfb-4c0f-9ed5-785f6a69072f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #012 - Identifiers Name Conventions And Rules\n⏱️ Durée: N/A\n📅 Publié le: 02/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 8ADaKFTeB3M\n📊 Position: 12', 'Learn JavaScript In Arabic 2021 - #012 - Identifiers Name Conventions And Rules', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('9e2643cb-a494-42c2-a941-0a36ba36762e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #053 - Loop For Nested Loop\n⏱️ Durée: N/A\n📅 Publié le: 22/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: x_GyjV2Nb6k\n📊 Position: 53', 'Learn Python in Arabic #053 - Loop For Nested Loop', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 53, NULL),
('9e2d1b60-2320-494a-bb3a-3b879d7e31c3', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 11 - useState Type Assertion\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: U3UizPM4aSk\n📊 Position: 104', 'React TypeScript Tutorial - 11 - useState Type Assertion', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('9e622df8-70e1-4713-b840-710ca14f7d67', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #087 - Practical Image Manipulation With Pillow\n⏱️ Durée: N/A\n📅 Publié le: 18/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: mwmyhIzfkl4\n📊 Position: 87', 'Learn Python in Arabic #087 - Practical Image Manipulation With Pillow', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 87, NULL),
('a03c075e-4474-43d9-b896-b4194c7c1ce7', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 31 - Portals\n⏱️ Durée: N/A\n📅 Publié le: 14/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: HpHLa-5Wdys\n📊 Position: 31', 'ReactJS Tutorial - 31 - Portals', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('a0b61c89-f572-44df-9783-0648955f8fa9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #072 - Built In Functions Part 4 Map\n⏱️ Durée: N/A\n📅 Publié le: 06/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: JvbLI0z8t8c\n📊 Position: 72', 'Learn Python in Arabic #072 - Built In Functions Part 4 Map', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 72, NULL),
('a1753474-b81c-460b-8e53-c80f86a67d47', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #052 - Loop For Training\'s
⏱️ Durée: N/A
📅 Publié le: 22/04/2020
👤 Chaîne: Elzero Web School
🎬 ID: 9JJDDKj_tGA
📊 Position: 52', 'Learn Python in Arabic #052 - Loop For Training\'s', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 52, NULL),
('a1b43da9-22c0-44fa-b3ca-4ab69e7d00b1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #150 - Virtual Environment Part 1\n⏱️ Durée: N/A\n📅 Publié le: 05/10/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: RSZEZ3WJn18\n📊 Position: 150', 'Learn Python in Arabic #150 - Virtual Environment Part 1', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 150, NULL),
('a363c6cd-3eb7-4fac-8e8b-058932e30bc0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #065 - Return Nested Function\n⏱️ Durée: N/A\n📅 Publié le: 09/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: N2skhUPDWjw\n📊 Position: 65', 'Learn JavaScript In Arabic 2021 - #065 - Return Nested Function', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('a3d3039e-659e-4466-9751-8e81a13d503d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #094 - Event Simulation - Click Focus Blur\n⏱️ Durée: N/A\n📅 Publié le: 17/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: XY7GjH0DwYM\n📊 Position: 94', 'Learn JavaScript In Arabic 2021 - #094 - Event Simulation - Click Focus Blur', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('a4439caf-6444-41b5-9c8f-eab8192ed01e', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: How To Work With Arrays In PHP - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 24/01/2021\n👤 Chaîne: Program With Gio\n🎬 ID: E4FUeWa3WQk', 'How To Work With Arrays In PHP - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('a5abef0a-7119-4701-ae22-85ddad53bf08', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: PHP Loops Tutorial - Break & Continue Statements - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 30/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: NhXvpHB_PMQ', 'PHP Loops Tutorial - Break & Continue Statements - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('a5aeb79f-23ac-4ed8-bbf5-dd787e8ed35c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #162 - Formatting Date And Time\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: N4aYazqnvYQ\n📊 Position: 162', 'Learn JavaScript In Arabic 2021 - #162 - Formatting Date And Time', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('a5cdeb06-6e10-49fb-9789-d3fa19eb37e2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #15 - Table\n⏱️ Durée: N/A\n📅 Publié le: 11/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: SUW49Jjxvac\n📊 Position: 15', 'Learn HTML In Arabic 2021 - #15 - Table', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 15, NULL),
('a6c429f2-ae64-4743-a243-c80ca4ba5bba', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #101 - DOM Challenge\n⏱️ Durée: N/A\n📅 Publié le: 17/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: mGhGjzIKEqk\n📊 Position: 101', 'Learn JavaScript In Arabic 2021 - #101 - DOM Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('a6c83c49-eb28-404f-9848-78ab29be4c3f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #070 - Built In Functions Part Two\n⏱️ Durée: N/A\n📅 Publié le: 04/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 2ed3aomFliA\n📊 Position: 70', 'Learn Python in Arabic #070 - Built In Functions Part Two', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 70, NULL),
('a72b0783-2b10-492a-aaea-860221463014', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 15 - useContext Hook Part 1\n⏱️ Durée: N/A\n📅 Publié le: 24/06/2019\n👤 Chaîne: Codevolution\n🎬 ID: CI7EYWmRDJE\n📊 Position: 58', 'React Hooks Tutorial - 15 - useContext Hook Part 1', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('a82182dc-032f-4013-b1e1-e82bcfd7b1f6', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #149 - Constructor Function New Syntax\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: QvE2IJxF2H4\n📊 Position: 149', 'Learn JavaScript In Arabic 2021 - #149 - Constructor Function New Syntax', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('a9427893-dd97-4c51-b3ab-9c242341e9dc', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #010 - Data Types And Typeof Operator\n⏱️ Durée: N/A\n📅 Publié le: 02/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: WaMYDuohE1A\n📊 Position: 10', 'Learn JavaScript In Arabic 2021 - #010 - Data Types And Typeof Operator', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('a9f7ac0e-de70-4ecc-bcbd-75ad39b7d248', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #159 - Date And Time Introduction\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: G5Ql9pQFxJA\n📊 Position: 159', 'Learn JavaScript In Arabic 2021 - #159 - Date And Time Introduction', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('aa43644a-d587-4ff0-8502-15f89f2c0d83', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #046 - Practical Membership Control\n⏱️ Durée: N/A\n📅 Publié le: 18/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: r9MaqQ0Iis0\n📊 Position: 46', 'Learn Python in Arabic #046 - Practical Membership Control', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 46, NULL),
('aa75dc22-6ac2-4e6b-8609-79e883522916', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #116 - OOP Part 14 ABCs Abstract Base Class\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: bRHRoB28sxk\n📊 Position: 116', 'Learn Python in Arabic #116 - OOP Part 14 ABCs Abstract Base Class', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 116, NULL),
('aa7b84a3-d20a-4911-9e8d-41fadfb54988', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #102 - Regular Expressions Part 8 Group Training\'s & Flags
⏱️ Durée: N/A
📅 Publié le: 25/05/2020
👤 Chaîne: Elzero Web School
🎬 ID: MLb7pPOEJlg
📊 Position: 102', 'Learn Python in Arabic #102 - Regular Expressions Part 8 Group Training\'s & Flags', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 102, NULL),
('ab1aeaca-49b4-4fff-bc08-9c648a469b8d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #045 - Membership Operators\n⏱️ Durée: N/A\n📅 Publié le: 18/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: FGnMK1y9TkE\n📊 Position: 45', 'Learn Python in Arabic #045 - Membership Operators', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 45, NULL),
('ab5bb122-f43d-45f9-855b-3ca5802144b4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 5 - State Immutability\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: -hi-QQHWlHg\n📊 Position: 82', 'React Render Tutorial - 5 - State Immutability', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('ab8b724c-b12e-496c-9000-292ab6676e1b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #009 - What Is ECMAScript ?\n⏱️ Durée: N/A\n📅 Publié le: 26/05/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 6RLo08fmGXg\n📊 Position: 9', 'Learn JavaScript In Arabic 2021 - #009 - What Is ECMAScript ?', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('ab8db942-ed37-4f31-a8a4-1740e3610a47', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #048 - Loop - For And Concept Of Loop\n⏱️ Durée: N/A\n📅 Publié le: 19/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: NnR4sYnnBoI\n📊 Position: 48', 'Learn JavaScript In Arabic 2021 - #048 - Loop - For And Concept Of Loop', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('ab9246e0-a322-426a-b6d2-41e369765f87', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #005 - Where To Put The Code\n⏱️ Durée: N/A\n📅 Publié le: 26/05/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: XQCG-zf71Mk\n📊 Position: 5', 'Learn JavaScript In Arabic 2021 - #005 - Where To Put The Code', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('add2ee9c-8ff8-4204-99be-efca1b2b31a2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #139 - Regular Expressions - Character Classes Part 2\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: jrg1p3Xv6E0\n📊 Position: 139', 'Learn JavaScript In Arabic 2021 - #139 - Regular Expressions - Character Classes Part 2', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('ade7989e-e45b-4341-992f-703f3b87021a', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #31 - Form Part 8 - File, Search, URL, Time\n⏱️ Durée: N/A\n📅 Publié le: 20/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: cSmE9cVeaYg\n📊 Position: 31', 'Learn HTML In Arabic 2021 - #31 - Form Part 8 - File, Search, URL, Time', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 31, NULL),
('ae22baa9-faba-416a-b35e-4557cc1ae769', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 8 - React memo\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: bZeBToIqaR4\n📊 Position: 85', 'React Render Tutorial - 8 - React memo', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('ae616ccb-83c3-4b64-b2a3-b15904721ffa', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #011 - Strings\n⏱️ Durée: N/A\n📅 Publié le: 04/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: j0Wktr70Cgw\n📊 Position: 11', 'Learn Python in Arabic #011 - Strings', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 11, NULL),
('ae91c467-3d1c-41c2-b557-cb67555d5b34', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #104 - OOP Part 2 - Class Syntax And Info\n⏱️ Durée: N/A\n📅 Publié le: 01/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: Sphiyp42cp0\n📊 Position: 104', 'Learn Python in Arabic #104 - OOP Part 2 - Class Syntax And Info', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 104, NULL),
('af2098b1-8ccc-4351-a340-239b47674b42', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Interview Questions | A Preparation Guide\n⏱️ Durée: N/A\n📅 Publié le: 16/03/2021\n👤 Chaîne: Codevolution\n🎬 ID: tfPq0iCJioQ\n📊 Position: 119', 'React Interview Questions | A Preparation Guide', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('af317169-1732-4e3c-bdb6-30208f81de1b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #103 - Alert, Confirm, Prompt\n⏱️ Durée: N/A\n📅 Publié le: 26/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: bRvu4_3uubQ\n📊 Position: 103', 'Learn JavaScript In Arabic 2021 - #103 - Alert, Confirm, Prompt', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('af9c6513-9a34-40f4-b257-f0eb5e634538', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #07 - Headings And Use Cases\n⏱️ Durée: N/A\n📅 Publié le: 09/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: XxkX8wnRq3s\n📊 Position: 7', 'Learn HTML In Arabic 2021 - #07 - Headings And Use Cases', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 7, NULL),
('b0067b50-8b21-4bf7-90b1-13629b446baa', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #075 - Higher Order Functions - Reduce\n⏱️ Durée: N/A\n📅 Publié le: 18/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: F2dIgixMePE\n📊 Position: 75', 'Learn JavaScript In Arabic 2021 - #075 - Higher Order Functions - Reduce', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('b030508c-4e2a-4090-b40c-b593b73a1312', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #023 - Number\n⏱️ Durée: N/A\n📅 Publié le: 19/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 7dMp1Iwtf24\n📊 Position: 23', 'Learn JavaScript In Arabic 2021 - #023 - Number', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('b0e939cc-befc-4b77-a238-9d43bce702d0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #073 - Higher Order Functions - Filter\n⏱️ Durée: N/A\n📅 Publié le: 18/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: Np6AzHRR38s\n📊 Position: 73', 'Learn JavaScript In Arabic 2021 - #073 - Higher Order Functions - Filter', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL);
INSERT INTO `taches` (`id`, `created_by`, `created_date`, `modified_by`, `modified_date`, `completed`, `description`, `name`, `chapitre_id`, `date_validation`, `ordre`, `tache_order`, `markdown_content`) VALUES
('b12b9084-3433-43d3-934c-d80bd1bf8e69', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 18 - Lists and Keys\n⏱️ Durée: N/A\n📅 Publié le: 10/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: 0sasRxl35_8\n📊 Position: 18', 'ReactJS Tutorial - 18 - Lists and Keys', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('b140da8d-8111-4c24-bd47-5a7623d1010d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #171 - What Is API\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: J8_DaHkqw5o\n📊 Position: 171', 'Learn JavaScript In Arabic 2021 - #171 - What Is API', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('b1f4bf92-01b9-4083-a551-8d488f2005c3', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #112 - OOP Part 10 -  Polymorphism\n⏱️ Durée: N/A\n📅 Publié le: 08/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: eaGhE6EpmBI\n📊 Position: 112', 'Learn Python in Arabic #112 - OOP Part 10 -  Polymorphism', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 112, NULL),
('b27e2c14-7f7c-47b6-9d50-5f9554cfdba3', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #120 - Destructuring Function Parameters\n⏱️ Durée: N/A\n📅 Publié le: 10/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 2WtdhvOkgcs\n📊 Position: 120', 'Learn JavaScript In Arabic 2021 - #120 - Destructuring Function Parameters', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('b2ea25f0-4db7-48fb-a55e-0af5a06eed71', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 5 - useState with array\n⏱️ Durée: N/A\n📅 Publié le: 21/05/2019\n👤 Chaîne: Codevolution\n🎬 ID: RZ5wKYbOM_I\n📊 Position: 48', 'React Hooks Tutorial - 5 - useState with array', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('b30668cd-ece2-4706-b54a-b9beb11a1580', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #119 - Destructuring Objects Part 2\n⏱️ Durée: N/A\n📅 Publié le: 10/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: zq-ErjysJ84\n📊 Position: 119', 'Learn JavaScript In Arabic 2021 - #119 - Destructuring Objects Part 2', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('b33f8906-a32a-4d9a-9757-7f0a161d0222', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #081 - Iterable Vs Iterator\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: MwBk42xwjjA\n📊 Position: 81', 'Learn Python in Arabic #081 - Iterable Vs Iterator', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 81, NULL),
('b4c2ebfc-8d62-433e-81db-3d6f502dd440', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #026 - Number Challenge\n⏱️ Durée: N/A\n📅 Publié le: 19/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: bu9_Wx-vO44\n📊 Position: 26', 'Learn JavaScript In Arabic 2021 - #026 - Number Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('b5c7460d-885d-46c8-b215-156af223aaad', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #076 - Modules Part 1 - Intro And Built In Modules\n⏱️ Durée: N/A\n📅 Publié le: 10/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: z7g9gCYYLiU\n📊 Position: 76', 'Learn Python in Arabic #076 - Modules Part 1 - Intro And Built In Modules', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 76, NULL),
('b6168cbc-a61d-4ced-baf3-a6d9eed70975', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #067 - Files Handling Part 3 Write and Append In Files\n⏱️ Durée: N/A\n📅 Publié le: 02/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: FBcElrNaiZQ\n📊 Position: 67', 'Learn Python in Arabic #067 - Files Handling Part 3 Write and Append In Files', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 67, NULL),
('b6532cb9-8754-442e-9264-66673edaec34', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 19 - Generic Props\n⏱️ Durée: N/A\n📅 Publié le: 21/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: xFNk2nfDh4M\n📊 Position: 112', 'React TypeScript Tutorial - 19 - Generic Props', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('b6696625-2ae5-48fa-bac4-2d692dacdc2b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #110 - Scroll To Top Using Y Practice\n⏱️ Durée: N/A\n📅 Publié le: 26/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: TkAgnDT3ZjM\n📊 Position: 110', 'Learn JavaScript In Arabic 2021 - #110 - Scroll To Top Using Y Practice', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('b6b56e2f-c50e-4c55-8a16-4c93b34b4cfa', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #056 - Loop - Challenge\n⏱️ Durée: N/A\n📅 Publié le: 19/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: Db2QlMCFOIY\n📊 Position: 56', 'Learn JavaScript In Arabic 2021 - #056 - Loop - Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('b827a42e-23c5-4842-a9b3-81a24c11ef1e', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: PHP Switch Statement - Switch vs if/else statement - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 31/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: egDgLO8kvtI', 'PHP Switch Statement - Switch vs if/else statement - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('b88f297b-65f6-4aaa-a2f9-e9b3160dadc0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #138 - Regular Expressions - Character Classes Part 1\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: gYB66iXxKlM\n📊 Position: 138', 'Learn JavaScript In Arabic 2021 - #138 - Regular Expressions - Character Classes Part 1', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('b964dd58-6843-4c90-9baa-131d43268937', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #006 - Comments And Bad Practices\n⏱️ Durée: N/A\n📅 Publié le: 26/05/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: x6kJMXxqmNo\n📊 Position: 6', 'Learn JavaScript In Arabic 2021 - #006 - Comments And Bad Practices', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('b96c8fee-2aa2-4a0b-80cf-8046e0f686af', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #057 - Function Intro And Basic Usage\n⏱️ Durée: N/A\n📅 Publié le: 31/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: wJ7hjluDQHI\n📊 Position: 57', 'Learn JavaScript In Arabic 2021 - #057 - Function Intro And Basic Usage', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('b9c18756-b5ea-4822-b381-379f9ac25ac8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #090 - Errors And Exceptions Raising\n⏱️ Durée: N/A\n📅 Publié le: 20/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 5umR9zAidoc\n📊 Position: 90', 'Learn Python in Arabic #090 - Errors And Exceptions Raising', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 90, NULL),
('bc0199fe-0cf7-4461-add2-413d8d4f148f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 14 - Binding Event Handlers\n⏱️ Durée: N/A\n📅 Publié le: 03/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: kVWpBtRjkCk\n📊 Position: 14', 'ReactJS Tutorial - 14 - Binding Event Handlers', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('bcd2dffa-e9f5-4a43-8529-0013046ad2c3', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #163 - Tracking Operations Time\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: YhOuTEAImyk\n📊 Position: 163', 'Learn JavaScript In Arabic 2021 - #163 - Tracking Operations Time', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('bd022ddd-bb70-4278-96bd-e3486a2da8bf', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #068 - Scope - Block\n⏱️ Durée: N/A\n📅 Publié le: 09/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: MPJSE3lNkD4\n📊 Position: 68', 'Learn JavaScript In Arabic 2021 - #068 - Scope - Block', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('bd4c0d01-8631-4d2b-bf45-eba719047afc', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: Mini Exercise Project Overview - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 11/02/2021\n👤 Chaîne: Program With Gio\n🎬 ID: oXcX4ucj32M', 'Mini Exercise Project Overview - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('bd8e0ff6-0295-44c6-a6ce-6b446422fc77', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #140 - Regular Expressions - Quantifiers Part 1\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: n_E9It_E2eo\n📊 Position: 140', 'Learn JavaScript In Arabic 2021 - #140 - Regular Expressions - Quantifiers Part 1', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('bda2d065-3d78-4ce4-ac0d-e69018e6d45a', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #061 - Function Packing Unpacking Arguments Training\'s
⏱️ Durée: N/A
📅 Publié le: 30/04/2020
👤 Chaîne: Elzero Web School
🎬 ID: 7o58LMti2po
📊 Position: 61', 'Learn Python in Arabic #061 - Function Packing Unpacking Arguments Training\'s', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 61, NULL),
('bdcbc658-0687-4bb5-b8ff-49d147592651', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: How To Debug React Apps\n⏱️ Durée: N/A\n📅 Publié le: 18/11/2024\n👤 Chaîne: Codevolution\n🎬 ID: d10qxIXgLbg\n📊 Position: 77', 'How To Debug React Apps', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('be70a17b-806d-4033-9297-09ac46a26f9b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 7 - Style Props\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: FNfHtujZE4k\n📊 Position: 100', 'React TypeScript Tutorial - 7 - Style Props', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('beae2988-0d95-4809-8342-eb4d7cbc4795', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: Basic PHP Syntax - PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 26/11/2020\n👤 Chaîne: Program With Gio\n🎬 ID: HrtS-FkPBqk', 'Basic PHP Syntax - PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('bf34abb3-ea47-40c0-b023-503e4e201184', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 20 - Styling and CSS Basics\n⏱️ Durée: N/A\n📅 Publié le: 17/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: j5P9FHiBVNo\n📊 Position: 20', 'ReactJS Tutorial - 20 - Styling and CSS Basics', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('c0f67619-422d-4414-8d42-b762c9127953', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #019 - Numbers\n⏱️ Durée: N/A\n📅 Publié le: 07/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: x7fFnKVAzDI\n📊 Position: 19', 'Learn Python in Arabic #019 - Numbers', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 19, NULL),
('c0f846e7-5dcb-44ba-b8ae-e7b3a654f6d7', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #23 - Video\n⏱️ Durée: N/A\n📅 Publié le: 12/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: oJbo28ewnL4\n📊 Position: 23', 'Learn HTML In Arabic 2021 - #23 - Video', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 23, NULL),
('c0faeffe-9b24-41eb-bac5-8525735bcdad', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #097 - Before, After, Prepend, Append, Remove\n⏱️ Durée: N/A\n📅 Publié le: 17/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 5dTV-28Z868\n📊 Position: 97', 'Learn JavaScript In Arabic 2021 - #097 - Before, After, Prepend, Append, Remove', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('c1595bb1-f6ff-4729-a11d-a411cfcd1d48', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #081 - Nested Object And Advanced Trainings\n⏱️ Durée: N/A\n📅 Publié le: 24/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: PbWkJcPrA1g\n📊 Position: 81', 'Learn JavaScript In Arabic 2021 - #081 - Nested Object And Advanced Trainings', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('c30bdb70-bc03-4808-82e3-9a97d6afb88d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #147 - OOP Introduction\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: uv5OULDiCXg\n📊 Position: 147', 'Learn JavaScript In Arabic 2021 - #147 - OOP Introduction', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('c3879b34-a924-4dd4-9844-572d7a2e2769', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #141 - Web Scraping Control Browser With Selenium\n⏱️ Durée: N/A\n📅 Publié le: 13/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: rovYCAv8_tU\n📊 Position: 141', 'Learn Python in Arabic #141 - Web Scraping Control Browser With Selenium', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 141, NULL),
('c3efc637-0efb-4cac-90ab-904808302834', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 15 - useContext Future Value\n⏱️ Durée: N/A\n📅 Publié le: 15/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: 9726Yq3Scjk\n📊 Position: 108', 'React TypeScript Tutorial - 15 - useContext Future Value', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('c48b65c9-51f1-401c-a9f4-ca767984cb68', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #156 - Add To Prototype Chain And Extend Constructors Features\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: boUkOH37_tM\n📊 Position: 156', 'Learn JavaScript In Arabic 2021 - #156 - Add To Prototype Chain And Extend Constructors Features', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('c4bc3a02-1ad2-4eb4-ab50-567cae9da5f2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #080 - Dot Notation vs Bracket Notation\n⏱️ Durée: N/A\n📅 Publié le: 24/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: C9AWlPyd9lo\n📊 Position: 80', 'Learn JavaScript In Arabic 2021 - #080 - Dot Notation vs Bracket Notation', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('c591ef80-d29e-4854-a35a-feb8fe8d3c65', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', b'0', '📹 Vidéo YouTube: Études de cas avancées et analyses\n⏱️ Durée: 25:30\n🎬 ID: L_jWHffIx5E\n👀 Vues: 67K', 'Études de cas avancées et analyses', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('c6148128-9f5a-44aa-8145-73bdb6b7fb43', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #056 - Function And Return\n⏱️ Durée: N/A\n📅 Publié le: 26/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: Izwd_n-Ufqo\n📊 Position: 56', 'Learn Python in Arabic #056 - Function And Return', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 56, NULL),
('c61fbdbc-068e-469e-bb04-106b709ca519', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #28 - Form Part 5 - ReadOnly, Disabled, Autofocus\n⏱️ Durée: N/A\n📅 Publié le: 17/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: rpPIRitcAn8\n📊 Position: 28', 'Learn HTML In Arabic 2021 - #28 - Form Part 5 - ReadOnly, Disabled, Autofocus', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 28, NULL),
('c6711b27-8c90-4175-afe9-02f9467d6128', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #172 - Parse And Stringify\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: Hoj5Kkn5tSU\n📊 Position: 172', 'Learn JavaScript In Arabic 2021 - #172 - Parse And Stringify', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('c6d69bb2-7b51-412c-a37d-8346844e17e2', NULL, NULL, NULL, NULL, b'1', '📹 Vidéo YouTube: Learn Python in Arabic #003 - Syntax And Your First App\n⏱️ Durée: N/A\n📅 Publié le: 01/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: xiMHoMVWdI4\n📊 Position: 3', 'Learn Python in Arabic #003 - Syntax And Your First App', '9ecd129a-4682-4a41-be1d-cd0d381864e8', '2025-08-25 10:47:45.000000', NULL, 3, NULL),
('c7fcc163-2e1d-4f57-b11f-08f731ee9554', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: PHP Integer Data type - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 03/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: rjEP_GUdg6o', 'PHP Integer Data type - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('c86e6d1d-431b-4562-9448-4849bad603f6', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #029 - Set Methods Part Three\n⏱️ Durée: N/A\n📅 Publié le: 09/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: rs9eebZpcaE\n📊 Position: 29', 'Learn Python in Arabic #029 - Set Methods Part Three', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 29, NULL),
('c9754f02-bcd8-4515-a7c0-c7823d941fa0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #096 - CSS Styling And Stylesheets\n⏱️ Durée: N/A\n📅 Publié le: 17/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: GELiBxWNdmo\n📊 Position: 96', 'Learn JavaScript In Arabic 2021 - #096 - CSS Styling And Stylesheets', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('ca08cdd0-96ee-4b6e-87e1-5048d658ce73', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #118 - Databases - SQLite Create Database And Connect\n⏱️ Durée: N/A\n📅 Publié le: 18/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: UokVrMqeu4o\n📊 Position: 118', 'Learn Python in Arabic #118 - Databases - SQLite Create Database And Connect', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 118, NULL),
('ca447459-d61d-4c7a-8ce3-d38400b2c3e1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #065 - Files Handling Part One Intro\n⏱️ Durée: N/A\n📅 Publié le: 02/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 6TFJs9uzEjI\n📊 Position: 65', 'Learn Python in Arabic #065 - Files Handling Part One Intro', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 65, NULL),
('ca726cbe-9464-4c4a-8988-61c336166c18', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #064 - Function Lambda\n⏱️ Durée: N/A\n📅 Publié le: 30/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: oNp5wwu9S7c\n📊 Position: 64', 'Learn Python in Arabic #064 - Function Lambda', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 64, NULL),
('cbfb2110-0467-4fb8-b3f8-f1a40e8a6dd6', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #126 - Databases - SQLite Create Skills App Part 4\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 4yI-WVndsuY\n📊 Position: 126', 'Learn Python in Arabic #126 - Databases - SQLite Create Skills App Part 4', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 126, NULL),
('cc438431-4017-450b-bb74-0ec494d6ca9f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #157 - Object Meta Data And Descriptor Part 1\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: Fn33wjewamg\n📊 Position: 157', 'Learn JavaScript In Arabic 2021 - #157 - Object Meta Data And Descriptor Part 1', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('cceb4373-c3ca-452a-994b-d55f71618b58', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #042 - Control Flow - Nested If And Training\n⏱️ Durée: N/A\n📅 Publié le: 15/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: W6KsrqVvg2E\n📊 Position: 42', 'Learn Python in Arabic #042 - Control Flow - Nested If And Training', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 42, NULL),
('cd1f481e-dea2-45f4-91cf-50fa44605c78', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #114 - OOP Part 12 Getters And Setters\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: vsOcbPE_Ih4\n📊 Position: 114', 'Learn Python in Arabic #114 - OOP Part 12 Getters And Setters', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 114, NULL),
('cd57c9b9-eec9-48bf-97a5-ab37e2ed0315', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React - 16 - Context and Same Element Reference\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: C5ORrpny8Nw\n📊 Position: 93', 'React - 16 - Context and Same Element Reference', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('cdb6b185-2ec4-4713-9810-e3170939cbda', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: How To Work With Dates & Time Zones - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 20/01/2021\n👤 Chaîne: Program With Gio\n🎬 ID: Zf9MWSUKpVM', 'How To Work With Dates & Time Zones - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('cdd4fbca-438d-4bb9-9813-749ade63234b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #008 - Variables Part Two\n⏱️ Durée: N/A\n📅 Publié le: 03/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: U0307lBCiDk\n📊 Position: 8', 'Learn Python in Arabic #008 - Variables Part Two', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 8, NULL),
('cde55a81-44c5-4135-8f3c-509bd6187653', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: How To Work With PHPs Configuration File - PHP.INI - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 26/01/2021\n👤 Chaîne: Program With Gio\n🎬 ID: LVEhccXXnOo', 'How To Work With PHPs Configuration File - PHP.INI - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('ce579628-ede6-4195-8ba2-a5d15b7a045b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #134 - Flask - Create Html Files\n⏱️ Durée: N/A\n📅 Publié le: 06/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 07qgoQngK2Q\n📊 Position: 134', 'Learn Python in Arabic #134 - Flask - Create Html Files', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 134, NULL),
('ce74cfb8-f745-4ea4-b8b3-da477c4f550d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #09 - Paragraph Element\n⏱️ Durée: N/A\n📅 Publié le: 09/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: Fpibp-291xQ\n📊 Position: 9', 'Learn HTML In Arabic 2021 - #09 - Paragraph Element', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 9, NULL),
('cf437354-585c-471a-9863-ef1aa66b2f86', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 8 - Prop Types and Tips\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: 4Ml7Lp_QcSo\n📊 Position: 101', 'React TypeScript Tutorial - 8 - Prop Types and Tips', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('cf5b3409-68c6-48f3-a0ee-20b5a263d357', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', b'0', '📹 Vidéo YouTube: Questions fréquentes et réponses\n⏱️ Durée: 12:45\n🎬 ID: fJ9rUzIMcZQ\n👀 Vues: 28K', 'Questions fréquentes et réponses', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('d0a74708-a240-4abb-b62f-e91804ec1faf', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #039 - Switch And If Condition Challenge\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: UYOmHW-5vwQ\n📊 Position: 39', 'Learn JavaScript In Arabic 2021 - #039 - Switch And If Condition Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('d0fda2d7-d5d7-4083-bc64-15a66ebc3016', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #077 - Modules Part 2 - Create Your Module\n⏱️ Durée: N/A\n📅 Publié le: 10/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: tyOULB29Hs8\n📊 Position: 77', 'Learn Python in Arabic #077 - Modules Part 2 - Create Your Module', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 77, NULL),
('d202135d-4a6d-48ea-95aa-479387826440', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #100 - Regular Expressions Part 6 Re Module Search & FindAll\n⏱️ Durée: N/A\n📅 Publié le: 25/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: UKA-3O7XwPs\n📊 Position: 100', 'Learn Python in Arabic #100 - Regular Expressions Part 6 Re Module Search & FindAll', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 100, NULL),
('d2913460-dfdd-4ab8-9a7b-55e1deeea364', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #091 - Exceptions Handling Try, Except, Else, Finally\n⏱️ Durée: N/A\n📅 Publié le: 20/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: LBf_8txij3I\n📊 Position: 91', 'Learn Python in Arabic #091 - Exceptions Handling Try, Except, Else, Finally', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 91, NULL),
('d2a8ccfe-06c7-48b0-b469-6e0f727c8b15', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 28 - Refs\n⏱️ Durée: N/A\n📅 Publié le: 07/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: FXa9mMTKOu8\n📊 Position: 28', 'ReactJS Tutorial - 28 - Refs', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('d3412d57-96ca-4422-8c1f-79e2a23ae770', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #131 - Advanced Lessons - Unit Testing With Unittest\n⏱️ Durée: N/A\n📅 Publié le: 03/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 7qDuqwRYEhI\n📊 Position: 131', 'Learn Python in Arabic #131 - Advanced Lessons - Unit Testing With Unittest', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 131, NULL),
('d3ae7bb5-07de-4446-b1c0-a1e0ce78a8f0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #076 - Higher Order Functions - Reduce Practice\n⏱️ Durée: N/A\n📅 Publié le: 18/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: EvZdtTz4KAs\n📊 Position: 76', 'Learn JavaScript In Arabic 2021 - #076 - Higher Order Functions - Reduce Practice', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('d3d8ac61-b166-472e-8c31-0bc97c3227b6', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 13 - useMemo and useCallback\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: v3J9hYAMVPc\n📊 Position: 90', 'React Render Tutorial - 13 - useMemo and useCallback', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('d3e685e7-7b13-48f7-850b-5e03c45b54ab', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 21 - Basics of Form Handling\n⏱️ Durée: N/A\n📅 Publié le: 17/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: 7Vo_VCcWupQ\n📊 Position: 21', 'ReactJS Tutorial - 21 - Basics of Form Handling', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('d469e0e6-d494-4ce0-bcb7-35cbcc34594e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #044 - Calculate Age Advanced Version and Training\n⏱️ Durée: N/A\n📅 Publié le: 18/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: MpO84gVARdE\n📊 Position: 44', 'Learn Python in Arabic #044 - Calculate Age Advanced Version and Training', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 44, NULL),
('d511f474-6dcb-4ea1-9434-613fe54127f8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #144 - Numpy - Compare Data Location And Type\n⏱️ Durée: N/A\n📅 Publié le: 23/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 5rkKhsdJ0UU\n📊 Position: 144', 'Learn Python in Arabic #144 - Numpy - Compare Data Location And Type', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 144, NULL),
('d537728c-1896-4728-aab1-ecbf36d24579', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #148 - Numpy - Arithmetic And Useful Operations\n⏱️ Durée: N/A\n📅 Publié le: 13/08/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: QbHFEo-YAPU\n📊 Position: 148', 'Learn Python in Arabic #148 - Numpy - Arithmetic And Useful Operations', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 148, NULL),
('d56a84aa-a7f6-4f92-8b99-e7e031b616a6', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #148 - Constructor Function Introduction\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: _zBImgVB3Pk\n📊 Position: 148', 'Learn JavaScript In Arabic 2021 - #148 - Constructor Function Introduction', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('d59996e5-1b24-4bd2-927e-8d0737c7a8db', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #036 - Nullish Coalescing Operator And Logical Or\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: -VU6Gumxs4k\n📊 Position: 36', 'Learn JavaScript In Arabic 2021 - #036 - Nullish Coalescing Operator And Logical Or', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('d5ece39e-dbe7-4e20-b6e8-2d0f56316626', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #018 - Arithmetic Operators\n⏱️ Durée: N/A\n📅 Publié le: 08/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: jhy86kqiSsk\n📊 Position: 18', 'Learn JavaScript In Arabic 2021 - #018 - Arithmetic Operators', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('d6760b95-9191-4241-920c-df1f5a670a63', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 27 - useMemo Hook\n⏱️ Durée: N/A\n📅 Publié le: 27/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: qySZIzZvZOY\n📊 Position: 70', 'React Hooks Tutorial - 27 - useMemo Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('d6bea81d-6bff-4a4f-a80c-02ef21934a6b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #035 - Assignment Operators\n⏱️ Durée: N/A\n📅 Publié le: 13/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: mvyEHxIX_lE\n📊 Position: 35', 'Learn Python in Arabic #035 - Assignment Operators', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 35, NULL),
('d760e876-7f98-4095-b78b-71fffba41364', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #11 - Formatting Elements\n⏱️ Durée: N/A\n📅 Publié le: 10/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: zhwqvfoi50Q\n📊 Position: 11', 'Learn HTML In Arabic 2021 - #11 - Formatting Elements', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 11, NULL),
('d79512f0-4934-40ed-b9e5-bc9f8739131b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #133 - Map And Set Challenge\n⏱️ Durée: N/A\n📅 Publié le: 24/11/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: SuxyO5je5XY\n📊 Position: 133', 'Learn JavaScript In Arabic 2021 - #133 - Map And Set Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('d7f66416-bb47-48b8-b6bf-af3762afd387', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #095 - Class List Object And Methods\n⏱️ Durée: N/A\n📅 Publié le: 17/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: ShSLbgFu4gg\n📊 Position: 95', 'Learn JavaScript In Arabic 2021 - #095 - Class List Object And Methods', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('d7ff07a3-d406-46a1-a599-6e2c731934a1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 18 - useReducer Hook\n⏱️ Durée: N/A\n📅 Publié le: 01/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: cVYp4u1m6iA\n📊 Position: 61', 'React Hooks Tutorial - 18 - useReducer Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('d86cdc0c-63b6-48b0-9ab9-649f05964496', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #37 - The End And What To Do\n⏱️ Durée: N/A\n📅 Publié le: 25/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: ysJQH5uPfTg\n📊 Position: 37', 'Learn HTML In Arabic 2021 - #37 - The End And What To Do', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 37, NULL),
('d9eeb96b-e957-4bf9-9c8a-da6e34a49850', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #174 - Call Stack And Web API\n⏱️ Durée: N/A\n📅 Publié le: 23/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: AzBaH0wNEos\n📊 Position: 174', 'Learn JavaScript In Arabic 2021 - #174 - Call Stack And Web API', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('db1612b6-25ad-4d10-bc14-5d32cf7aa7e0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #100 - AddEventListener\n⏱️ Durée: N/A\n📅 Publié le: 17/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: OsrT0kxQCvA\n📊 Position: 100', 'Learn JavaScript In Arabic 2021 - #100 - AddEventListener', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('db2dd2e6-6114-45d9-aba1-1f41acf0fef3', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #105 - OOP Part 3 - Instance Attributes And Methods Part 1\n⏱️ Durée: N/A\n📅 Publié le: 01/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: YNm5Go1NM9M\n📊 Position: 105', 'Learn Python in Arabic #105 - OOP Part 3 - Instance Attributes And Methods Part 1', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 105, NULL),
('db636ddf-547f-4d45-8bbd-6abbcdcfd706', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #028 - Set Methods Part Two\n⏱️ Durée: N/A\n📅 Publié le: 09/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: o8pr--y5vuU\n📊 Position: 28', 'Learn Python in Arabic #028 - Set Methods Part Two', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 28, NULL),
('dc39b3e2-32db-410d-b9e1-c899c09de8c4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #009 - Escape Sequences Characters\n⏱️ Durée: N/A\n📅 Publié le: 03/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: cr2Nk2E0f5A\n📊 Position: 9', 'Learn Python in Arabic #009 - Escape Sequences Characters', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 9, NULL),
('dc3d1e5b-5458-44fc-b72f-0b6c130f5d43', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #005 - Dealing With Data in Python\n⏱️ Durée: N/A\n📅 Publié le: 02/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: zlkIcCHj3Dg\n📊 Position: 5', 'Learn Python in Arabic #005 - Dealing With Data in Python', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 5, NULL),
('dc644bde-da89-4aab-a3f9-333246a3b78c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 21 - Multiple useReducers\n⏱️ Durée: N/A\n📅 Publié le: 08/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: 5DsCKNRA8s4\n📊 Position: 64', 'React Hooks Tutorial - 21 - Multiple useReducers', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('dcf2f678-f692-463a-be30-cbba23c2bbe4', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #132 - Advanced Lessons - Generate Random Serial Numbers\n⏱️ Durée: N/A\n📅 Publié le: 03/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: GW78NkdM7bU\n📊 Position: 132', 'Learn Python in Arabic #132 - Advanced Lessons - Generate Random Serial Numbers', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 132, NULL),
('dd0c8854-7e0f-4be8-bd99-84bff2f2c982', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 15 - Methods as props\n⏱️ Durée: N/A\n📅 Publié le: 03/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: QpfyjwhY9kg\n📊 Position: 15', 'ReactJS Tutorial - 15 - Methods as props', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('de08a664-6ca3-4592-8501-e17f60420340', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 3 - Folder Structure\n⏱️ Durée: N/A\n📅 Publié le: 29/10/2018\n👤 Chaîne: Codevolution\n🎬 ID: 9VIiLJL0H4Y\n📊 Position: 3', 'ReactJS Tutorial - 3 - Folder Structure', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('de32ad85-a61b-4dae-97db-b9880dcf064b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #070 - Arrow Function Challenge\n⏱️ Durée: N/A\n📅 Publié le: 09/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: JHOaa3dmMSU\n📊 Position: 70', 'Learn JavaScript In Arabic 2021 - #070 - Arrow Function Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('e0223ae3-c4bb-4b1e-aa4b-00b6f5433623', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #063 - Random Arguments Function Challenge\n⏱️ Durée: N/A\n📅 Publié le: 31/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: rLbr9bPrNcg\n📊 Position: 63', 'Learn JavaScript In Arabic 2021 - #063 - Random Arguments Function Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('e10cc45d-8135-47f2-b0d8-6088b400b814', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 17 - useContext Hook Part 3\n⏱️ Durée: N/A\n📅 Publié le: 24/06/2019\n👤 Chaîne: Codevolution\n🎬 ID: UjjtvroahBU\n📊 Position: 60', 'React Hooks Tutorial - 17 - useContext Hook Part 3', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('e1325b87-3270-4496-ac54-031bf1298d2d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #038 - User Input\n⏱️ Durée: N/A\n📅 Publié le: 15/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 2EY1CCnByK4\n📊 Position: 38', 'Learn Python in Arabic #038 - User Input', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 38, NULL),
('e2257402-fd2f-449b-b1d8-a12916f20746', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP - Encapsulation & Abstraction -  Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 30/03/2021\n👤 Chaîne: Program With Gio\n🎬 ID: kA9BTNPFObo', 'PHP - Encapsulation & Abstraction -  Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('e24f8d26-7b6f-4e77-8692-103a23346834', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 12 - Destructuring props and state\n⏱️ Durée: N/A\n📅 Publié le: 26/11/2018\n👤 Chaîne: Codevolution\n🎬 ID: 5_PdMS9CLLI\n📊 Position: 12', 'ReactJS Tutorial - 12 - Destructuring props and state', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('e2b84757-1ac3-45bb-b381-0d772302d0d9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #098 - DOM Traversing\n⏱️ Durée: N/A\n📅 Publié le: 17/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: oTvOBJO5KHQ\n📊 Position: 98', 'Learn JavaScript In Arabic 2021 - #098 - DOM Traversing', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('e2d108b3-6e22-48e0-9762-5cda0b8d6a9d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #079 - Object - Introduction\n⏱️ Durée: N/A\n📅 Publié le: 24/08/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 9dkSSPWu_qY\n📊 Position: 79', 'Learn JavaScript In Arabic 2021 - #079 - Object - Introduction', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('e33b4095-fc02-481d-a4a0-65a1854bd700', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP Interfaces & Polymorphism - Interfaces Explained - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 20/04/2021\n👤 Chaîne: Program With Gio\n🎬 ID: -AJic0FjuAA', 'PHP Interfaces & Polymorphism - Interfaces Explained - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('e33ebea3-70ac-4290-bb61-e07b6ab497a9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #099 - Regular Expressions Part 5 Logical Or & Escaping\n⏱️ Durée: N/A\n📅 Publié le: 25/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: CD8HsbCG-T8\n📊 Position: 99', 'Learn Python in Arabic #099 - Regular Expressions Part 5 Logical Or & Escaping', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 99, NULL),
('e37cc528-2281-4b5d-89f7-a7fb0e47c66b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #107 - Window Open And Close\n⏱️ Durée: N/A\n📅 Publié le: 26/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: M7LO4aTXW_I\n📊 Position: 107', 'Learn JavaScript In Arabic 2021 - #107 - Window Open And Close', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('e44238ab-2503-4221-91bd-bae789b76446', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 4 - Components\n⏱️ Durée: N/A\n📅 Publié le: 29/10/2018\n👤 Chaîne: Codevolution\n🎬 ID: Y2hgEGPzTZY\n📊 Position: 4', 'ReactJS Tutorial - 4 - Components', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('e452ae5d-0673-4416-a8c7-8c85b40ac7d9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 27 - memo\n⏱️ Durée: N/A\n📅 Publié le: 02/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: 7TaBhrnPH78\n📊 Position: 27', 'ReactJS Tutorial - 27 - memo', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('e452b26a-dfd7-4058-9bf6-8bd4b895a221', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #111 - OOP Part 9 - Multiple Inheritance And Method Overriding\n⏱️ Durée: N/A\n📅 Publié le: 08/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: OwfiogOFIF4\n📊 Position: 111', 'Learn Python in Arabic #111 - OOP Part 9 - Multiple Inheritance And Method Overriding', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 111, NULL),
('e48fd16b-5015-4ad6-98f1-b4276cd22fde', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #040 - Practical - Your Age Full Details\n⏱️ Durée: N/A\n📅 Publié le: 15/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: S6dhvob-4DM\n📊 Position: 40', 'Learn Python in Arabic #040 - Practical - Your Age Full Details', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 40, NULL),
('e601814c-b6f9-4b29-b9cc-da98b5c5f3a9', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #182 - Promise And XHR\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: QvzH9Y8dw2s\n📊 Position: 182', 'Learn JavaScript In Arabic 2021 - #182 - Promise And XHR', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('e61c0baa-16de-429a-9a79-dfd437d588b2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #136 - Regular Expressions - Ranges Part 1\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: HcVBlbDHbFA\n📊 Position: 136', 'Learn JavaScript In Arabic 2021 - #136 - Regular Expressions - Ranges Part 1', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('e66cc70e-0821-4f44-8a95-8eaa412d6a3d', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 15:55:05.000000', b'0', '📹 Vidéo YouTube: Conclusion et synthèse du module\n⏱️ Durée: 18:20\n🎬 ID: yb4AQ6Tunfc\n👀 Vues: 32K', 'Conclusion et synthèse du module', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('e6dfd29a-97f0-4193-8bb0-cb2b5f3d2ecc', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #08 - Syntax And Tests\n⏱️ Durée: N/A\n📅 Publié le: 09/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: S58smWj5Yn0\n📊 Position: 8', 'Learn HTML In Arabic 2021 - #08 - Syntax And Tests', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 8, NULL),
('e6f6721b-8de3-42ea-95ca-b8abcfd720e1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #054 - Loop - While\n⏱️ Durée: N/A\n📅 Publié le: 19/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: CkTIcjLufCE\n📊 Position: 54', 'Learn JavaScript In Arabic 2021 - #054 - Loop - While', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('e76332c5-4480-417b-8560-6e768c97baa7', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 23 - Extracting a Components Prop Types\n⏱️ Durée: N/A\n📅 Publié le: 29/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: AHadSDk7i6s\n📊 Position: 116', 'React TypeScript Tutorial - 23 - Extracting a Components Prop Types', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('e796e1cc-c19e-4ea0-8fb0-cdee51bf8da2', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:03.000000', b'0', '📹 Vidéo YouTube: PHP String Data Type - Heredoc & Nowdoc Syntax - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 07/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: 97LnEncGx2c', 'PHP String Data Type - Heredoc & Nowdoc Syntax - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('e7aa742c-4c19-43a7-bbb3-550a756b21f0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #127 - Databases - SQLite Very Important Information\n⏱️ Durée: N/A\n📅 Publié le: 28/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: DgaGUpb7ttQ\n📊 Position: 127', 'Learn Python in Arabic #127 - Databases - SQLite Very Important Information', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 127, NULL),
('e8b6ae54-9930-4e94-82b7-0f1e97c9c58a', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #030 - String Challenge\n⏱️ Durée: N/A\n📅 Publié le: 19/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: -m-XctesrVM\n📊 Position: 30', 'Learn JavaScript In Arabic 2021 - #030 - String Challenge', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('e8ed967e-d172-4e06-b1a6-5028b285cc80', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #186 - Await And Training\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: 5iLxtN4POts\n📊 Position: 186', 'Learn JavaScript In Arabic 2021 - #186 - Await And Training', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('e9b07d02-5a4f-432d-bc3c-1e1805ccaeec', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 9 - Run effects only once\n⏱️ Durée: N/A\n📅 Publié le: 10/06/2019\n👤 Chaîne: Codevolution\n🎬 ID: BH4xvzHa7H8\n📊 Position: 52', 'React Hooks Tutorial - 9 - Run effects only once', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('e9cd69bf-14a6-46d5-bb01-8a11ead85971', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #012 - Strings - Indexing And Slicing\n⏱️ Durée: N/A\n📅 Publié le: 04/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: PEp4oqzthnw\n📊 Position: 12', 'Learn Python in Arabic #012 - Strings - Indexing And Slicing', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 12, NULL),
('ea29e10b-28f1-4fbc-b4ae-30c24f0057d2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 3 - useState\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: OQYsHvEq7nE\n📊 Position: 80', 'React Render Tutorial - 3 - useState', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('ea379ba5-580e-423e-b815-ce67654b250e', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #011 - Variables Introduction\n⏱️ Durée: N/A\n📅 Publié le: 02/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: NgLgguhL2to\n📊 Position: 11', 'Learn JavaScript In Arabic 2021 - #011 - Variables Introduction', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('eb141678-4a1c-41de-9c28-7df5077d40da', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 13 - Fetching data with useEffect Part 2\n⏱️ Durée: N/A\n📅 Publié le: 17/06/2019\n👤 Chaîne: Codevolution\n🎬 ID: 1tfd6ANaNRY\n📊 Position: 56', 'React Hooks Tutorial - 13 - Fetching data with useEffect Part 2', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('eb74d03a-4e3a-4505-b26d-ec20cacf398c', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #087 - Get Set Elements Content And Attributes\n⏱️ Durée: N/A\n📅 Publié le: 07/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 9j9XvUnWndI\n📊 Position: 87', 'Learn JavaScript In Arabic 2021 - #087 - Get Set Elements Content And Attributes', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('ec17c43e-4820-4177-9225-49b9358eae0b', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP Coding Standards, Autoloading (PSR-4) & Composer - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 19/03/2021\n👤 Chaîne: Program With Gio\n🎬 ID: rqzYdHdyMH0', 'PHP Coding Standards, Autoloading (PSR-4) & Composer - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('ec33ef73-7b6f-4c20-8dfa-71242351bc46', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: What Is Late Static Binding & How It Works In PHP - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 29/04/2021\n👤 Chaîne: Program With Gio\n🎬 ID: 4W5t8g3Rp_0', 'What Is Late Static Binding & How It Works In PHP - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('ecc7885e-7fd5-4bda-a5d3-4ce2330f549d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #007 - Variables Part One\n⏱️ Durée: N/A\n📅 Publié le: 03/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: hQnZxqp3Q0Y\n📊 Position: 7', 'Learn Python in Arabic #007 - Variables Part One', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 7, NULL),
('ed3e7932-cc76-4e10-a3cc-fa8125774bdf', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #136 - Flask - Jinja Template\n⏱️ Durée: N/A\n📅 Publié le: 06/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: VdANhdo9pTo\n📊 Position: 136', 'Learn Python in Arabic #136 - Flask - Jinja Template', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 136, NULL),
('ee0c158b-92b9-4d58-a6dd-b83eeeff24f0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #046 - Joining Arrays\n⏱️ Durée: N/A\n📅 Publié le: 10/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: gDgw2sobpdU\n📊 Position: 46', 'Learn JavaScript In Arabic 2021 - #046 - Joining Arrays', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL);
INSERT INTO `taches` (`id`, `created_by`, `created_date`, `modified_by`, `modified_date`, `completed`, `description`, `name`, `chapitre_id`, `date_validation`, `ordre`, `tache_order`, `markdown_content`) VALUES
('ee5278e0-80bc-4272-8c45-12474508faf7', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #32 - Form Part 9 - Data List, Novalidate, Target\n⏱️ Durée: N/A\n📅 Publié le: 20/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: X_TGbRuZ80Q\n📊 Position: 32', 'Learn HTML In Arabic 2021 - #32 - Form Part 9 - Data List, Novalidate, Target', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 32, NULL),
('ee8e5783-3e52-42a8-8bd2-bd6ecf99078d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #020 - Arithmetic Operators\n⏱️ Durée: N/A\n📅 Publié le: 07/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: prv7cVm2dxE\n📊 Position: 20', 'Learn Python in Arabic #020 - Arithmetic Operators', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 20, NULL),
('ef05ba02-7d41-40ec-8976-bf6fc3e37647', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #181 - Promise - Then, Catch And Finally\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: EOysmTtZzzc\n📊 Position: 181', 'Learn JavaScript In Arabic 2021 - #181 - Promise - Then, Catch And Finally', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('ef388325-311f-4cb7-a6d1-f04e8198698b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #092 - Exceptions Handling Advanced Example\n⏱️ Durée: N/A\n📅 Publié le: 20/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: RjkKwZ-p7YU\n📊 Position: 92', 'Learn Python in Arabic #092 - Exceptions Handling Advanced Example', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 92, NULL),
('efb540dc-081b-42ee-b5b0-d573a7b11311', NULL, NULL, NULL, NULL, b'1', '📹 Vidéo YouTube: Learn Python in Arabic #002 - What I Need To Learn ?\n⏱️ Durée: N/A\n📅 Publié le: 01/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 02a5T6ktx8M\n📊 Position: 2', 'Learn Python in Arabic #002 - What I Need To Learn ?', '9ecd129a-4682-4a41-be1d-cd0d381864e8', '2025-08-25 10:46:53.000000', NULL, 2, NULL),
('efd9b366-01f9-4e0d-9388-f6249b565c3d', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #086 - What Is DOM And Select Elements\n⏱️ Durée: N/A\n📅 Publié le: 07/09/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: AOabnOI4vOQ\n📊 Position: 86', 'Learn JavaScript In Arabic 2021 - #086 - What Is DOM And Select Elements', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('efdff236-22bc-4476-babd-18a583a61d18', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #137 - Regular Expressions - Ranges Part 2\n⏱️ Durée: N/A\n📅 Publié le: 02/02/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: 3f30hJMi4jI\n📊 Position: 137', 'Learn JavaScript In Arabic 2021 - #137 - Regular Expressions - Ranges Part 2', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('f06dd937-7b2a-4900-9d1c-748e735196ae', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #137 - Flask - Advanced Css Task Using Jinja\n⏱️ Durée: N/A\n📅 Publié le: 13/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: CP8gG1gDbAw\n📊 Position: 137', 'Learn Python in Arabic #137 - Flask - Advanced Css Task Using Jinja', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 137, NULL),
('f0e724b5-e91b-44fa-8ff0-e37005084ca9', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP Classes & Objects - Typed Properties - Constructors & Destructors - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 08/03/2021\n👤 Chaîne: Program With Gio\n🎬 ID: 6FW72q5fIx8', 'PHP Classes & Objects - Typed Properties - Constructors & Destructors - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('f1134f3f-08d0-4c9c-b3be-c9e984222001', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 35 - Higher Order Components (Part 3)\n⏱️ Durée: N/A\n📅 Publié le: 21/01/2019\n👤 Chaîne: Codevolution\n🎬 ID: l8V59zIdBXU\n📊 Position: 35', 'ReactJS Tutorial - 35 - Higher Order Components (Part 3)', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('f1301dfc-85f2-4aca-a2a1-7f9e9cf42807', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #117 - Databases - Intro About Databases\n⏱️ Durée: N/A\n📅 Publié le: 18/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 7F_4DYQG6LM\n📊 Position: 117', 'Learn Python in Arabic #117 - Databases - Intro About Databases', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 117, NULL),
('f1d51aba-c570-4a92-b7be-898213c054cd', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #097 - Regular Expressions Part 3 Characters Classes Training\'s
⏱️ Durée: N/A
📅 Publié le: 23/05/2020
👤 Chaîne: Elzero Web School
🎬 ID: MnIPbqYoOaI
📊 Position: 97', 'Learn Python in Arabic #097 - Regular Expressions Part 3 Characters Classes Training\'s', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 97, NULL),
('f2316879-aef0-4e0d-bb9d-3a9013ec13ac', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #080 - Date And Time Format Date\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: Qa6p-eQ7k0U\n📊 Position: 80', 'Learn Python in Arabic #080 - Date And Time Format Date', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 80, NULL),
('f25caeff-a84a-4dd5-908e-3dfc7fc54fd8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #094 - Type Hinting\n⏱️ Durée: N/A\n📅 Publié le: 20/05/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: J_e-r7NcwPU\n📊 Position: 94', 'Learn Python in Arabic #094 - Type Hinting', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 94, NULL),
('f33ca47a-6bc5-448b-8cc4-f6e3bcb05621', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #113 - Session Storage And Use Cases\n⏱️ Durée: N/A\n📅 Publié le: 08/10/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: lT-hZqsKfu4\n📊 Position: 113', 'Learn JavaScript In Arabic 2021 - #113 - Session Storage And Use Cases', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('f377f0d5-08f1-4854-be38-44c10a1e9fa8', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #051 - Loop Control - Break, Continue, Label\n⏱️ Durée: N/A\n📅 Publié le: 19/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: Z3fF7MrBPXc\n📊 Position: 51', 'Learn JavaScript In Arabic 2021 - #051 - Loop Control - Break, Continue, Label', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('f3d7cbc7-6d61-4c5c-b5a7-c47abe10a5f2', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #183 - Fetch API\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: oO0a7tQcGps\n📊 Position: 183', 'Learn JavaScript In Arabic 2021 - #183 - Fetch API', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('f4339968-b8af-47f5-b738-7cae10c10904', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #180 - Promise Intro And Syntax\n⏱️ Durée: N/A\n📅 Publié le: 13/06/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: UXmqduAHxzY\n📊 Position: 180', 'Learn JavaScript In Arabic 2021 - #180 - Promise Intro And Syntax', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('f4c7a090-69a4-450f-a2ca-898cd5455920', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #10 - Elements Attributes\n⏱️ Durée: N/A\n📅 Publié le: 09/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: nCpNsMgyzh4\n📊 Position: 10', 'Learn HTML In Arabic 2021 - #10 - Elements Attributes', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 10, NULL),
('f4ec470b-a2f5-4e5d-b1ef-29f6e32d1c3f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #17 - Div And How To Use\n⏱️ Durée: N/A\n📅 Publié le: 11/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: IGeh2mlM9Rg\n📊 Position: 17', 'Learn HTML In Arabic 2021 - #17 - Div And How To Use', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 17, NULL),
('f52e1090-5169-41e0-acbb-6d6d42d8f394', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Render Tutorial - 12 - Incorrect memo with props Reference\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: df6OFeIl2l0\n📊 Position: 89', 'React Render Tutorial - 12 - Incorrect memo with props Reference', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('f57460ac-6e8a-4ee7-9003-aa79ab6d5d5f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #168 - Named vs Default Export And Import All\n⏱️ Durée: N/A\n📅 Publié le: 11/05/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: xbW_gX9KIak\n📊 Position: 168', 'Learn JavaScript In Arabic 2021 - #168 - Named vs Default Export And Import All', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('f619960b-dfb4-4819-bed5-2584bc97cfc5', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #120 - Databases - SQLite Retrieve Data From Database\n⏱️ Durée: N/A\n📅 Publié le: 21/06/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: vYkNQmwGTpQ\n📊 Position: 120', 'Learn Python in Arabic #120 - Databases - SQLite Retrieve Data From Database', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 120, NULL),
('f64cc617-077a-4a38-9318-c14abf79061f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #129 - Advanced Lessons - Timing Your Code With Timeit\n⏱️ Durée: N/A\n📅 Publié le: 03/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: 4tKWqrBiLjo\n📊 Position: 129', 'Learn Python in Arabic #129 - Advanced Lessons - Timing Your Code With Timeit', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 129, NULL),
('f650da0b-bd9e-4533-9754-39e0d1f6bed1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 5 - Advanced Props\n⏱️ Durée: N/A\n📅 Publié le: 12/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: zLyeWSfTMa8\n📊 Position: 98', 'React TypeScript Tutorial - 5 - Advanced Props', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('f6912356-f9d7-4ad7-98da-03350b980f79', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: PHP Return, Declare & Tickable Statements - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 03/01/2021\n👤 Chaîne: Program With Gio\n🎬 ID: 6cPc_SEfgSw', 'PHP Return, Declare & Tickable Statements - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('f70f94cb-7ae1-4523-b0b0-1fcfe2716b28', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 2 - useState Hook\n⏱️ Durée: N/A\n📅 Publié le: 21/05/2019\n👤 Chaîne: Codevolution\n🎬 ID: lAW1Jmmr9hc\n📊 Position: 45', 'React Hooks Tutorial - 2 - useState Hook', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('f78f6b8d-2efa-48e4-8f50-e19da8987b7a', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #154 - Class Encapsulation\n⏱️ Durée: N/A\n📅 Publié le: 28/04/2022\n👤 Chaîne: Elzero Web School\n🎬 ID: EPp4KTSpVFY\n📊 Position: 154', 'Learn JavaScript In Arabic 2021 - #154 - Class Encapsulation', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('f87adea6-789e-4cf0-904d-58d8a7733598', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:04.000000', b'0', '📹 Vidéo YouTube: PHP Operators Part 1 - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 18/12/2020\n👤 Chaîne: Program With Gio\n🎬 ID: t8U2FGjjqM8', 'PHP Operators Part 1 - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('f8f087af-0210-4463-82d6-5f01cc4c92d1', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #047 - Loop - While and Else\n⏱️ Durée: N/A\n📅 Publié le: 19/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: A0oBGPSUbeI\n📊 Position: 47', 'Learn Python in Arabic #047 - Loop - While and Else', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 47, NULL),
('f9274571-910c-47c1-891d-b590e38d8ea0', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React TypeScript Tutorial - 17 - Class Component\n⏱️ Durée: N/A\n📅 Publié le: 21/09/2021\n👤 Chaîne: Codevolution\n🎬 ID: JOhIMtMxjpU\n📊 Position: 110', 'React TypeScript Tutorial - 17 - Class Component', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('f93e5553-7044-4ff0-8a38-0d677b78817b', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #043 - Searching Array\n⏱️ Durée: N/A\n📅 Publié le: 10/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: ss75DBXkZ4Y\n📊 Position: 43', 'Learn JavaScript In Arabic 2021 - #043 - Searching Array', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('f9e5c74a-b481-4987-951a-6f557b42fa23', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #140 - Flask - Adding The JS Files\n⏱️ Durée: N/A\n📅 Publié le: 13/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: KdctidbJBtQ\n📊 Position: 140', 'Learn Python in Arabic #140 - Flask - Adding The JS Files', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 140, NULL),
('fa37d9c4-3f48-48ac-a25c-a60130cbc446', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: React Hooks Tutorial - 29 - useRef Hook Part 2\n⏱️ Durée: N/A\n📅 Publié le: 29/07/2019\n👤 Chaîne: Codevolution\n🎬 ID: LWg0OyZQffc\n📊 Position: 72', 'React Hooks Tutorial - 29 - useRef Hook Part 2', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('fa510eff-dc8d-4c87-a4a9-868ed0f92935', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: ReactJS Tutorial - 24 - Component Updating Lifecycle Methods\n⏱️ Durée: N/A\n📅 Publié le: 24/12/2018\n👤 Chaîne: Codevolution\n🎬 ID: DyPkojd1fas\n📊 Position: 24', 'ReactJS Tutorial - 24 - Component Updating Lifecycle Methods', '9bc2b26a-7006-4bcf-9469-81b897d7851b', NULL, NULL, 0, NULL),
('fad0cbcf-c01e-4cc8-b905-2cb61543821f', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #053 - Practice - Add Products To Page\n⏱️ Durée: N/A\n📅 Publié le: 19/07/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: 5kD2LeFKPzE\n📊 Position: 53', 'Learn JavaScript In Arabic 2021 - #053 - Practice - Add Products To Page', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('fb9cccab-284d-4e5c-80af-c184a2fcf483', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn JavaScript In Arabic 2021 - #029 - String Methods Part 3\n⏱️ Durée: N/A\n📅 Publié le: 19/06/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: _vg-kxWEubk\n📊 Position: 29', 'Learn JavaScript In Arabic 2021 - #029 - String Methods Part 3', '610d61b5-e010-4217-8931-c56455400dd1', NULL, NULL, 0, NULL),
('fca3d5b8-9ab0-4ed4-b5ff-db308cbed150', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #145 - Numpy - Compare Performance And Memory Use\n⏱️ Durée: N/A\n📅 Publié le: 23/07/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: koMDndoAvCc\n📊 Position: 145', 'Learn Python in Arabic #145 - Numpy - Compare Performance And Memory Use', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 145, NULL),
('fd440f94-c186-4042-9ec4-eb5565d80376', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc', '2025-08-23 16:07:05.000000', b'0', '📹 Vidéo YouTube: PHP Variable Storage & Object Comparison - Zend Value (zval) - Full PHP 8 Tutorial\n⏱️ Durée: N/A\n📅 Publié le: 18/05/2021\n👤 Chaîne: Program With Gio\n🎬 ID: zCGmZb3z-r8', 'PHP Variable Storage & Object Comparison - Zend Value (zval) - Full PHP 8 Tutorial', '01e4b465-2b06-4fbb-8d00-92c1e7c1e02a', NULL, NULL, 0, NULL),
('fe96dd01-f027-4f19-96db-1d58b43d9f24', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #29 - Form Part 6 - Radio And Checkbox\n⏱️ Durée: N/A\n📅 Publié le: 17/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: YAcn1MyAcDM\n📊 Position: 29', 'Learn HTML In Arabic 2021 - #29 - Form Part 6 - Radio And Checkbox', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 29, NULL),
('fed36135-d746-48c5-a57c-9babdcc0ca28', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn Python in Arabic #037 - Type Conversion\n⏱️ Durée: N/A\n📅 Publié le: 13/04/2020\n👤 Chaîne: Elzero Web School\n🎬 ID: j26DuY69HYA\n📊 Position: 37', 'Learn Python in Arabic #037 - Type Conversion', '9ecd129a-4682-4a41-be1d-cd0d381864e8', NULL, NULL, 37, NULL),
('ffcdfff7-9012-4a62-81b2-6488a62f9634', NULL, NULL, NULL, NULL, b'0', '📹 Vidéo YouTube: Learn HTML In Arabic 2021 - #30 - Form Part 7 - Select And Textarea\n⏱️ Durée: N/A\n📅 Publié le: 17/01/2021\n👤 Chaîne: Elzero Web School\n🎬 ID: HGB42mnD0o4\n📊 Position: 30', 'Learn HTML In Arabic 2021 - #30 - Form Part 7 - Select And Textarea', '43e97305-7c34-4703-9d7f-613f67d3f071', NULL, NULL, 30, NULL);

-- --------------------------------------------------------

--
-- بنية الجدول `token`
--

CREATE TABLE `token` (
  `id` int(11) NOT NULL,
  `expiration_date` datetime(6) DEFAULT NULL,
  `expired` bit(1) NOT NULL,
  `revoked` bit(1) NOT NULL,
  `token` varchar(255) DEFAULT NULL,
  `token_type` enum('BEARER') DEFAULT NULL,
  `user_id` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `token`
--

INSERT INTO `token` (`id`, `expiration_date`, `expired`, `revoked`, `token`, `token_type`, `user_id`) VALUES
(1, '2025-08-28 15:23:36.000000', b'1', b'1', 'a32b711c-65f6-41c0-b9d9-1eeaf7c74a19', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(2, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjVAY29tcGFueS5jb20iLCJpYXQiOjE3NTU3ODk4MTYsImV4cCI6MTc1NTg3NjIxNn0.akufrRT5mPcDtIMnBg7OW-chutKNI3KU9UZtZFfVU8Q', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(52, '2025-08-28 15:27:04.000000', b'1', b'1', 'a0ad6710-f7ab-49d4-bf8f-14f2b63025da', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(53, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjVAY29tcGFueS5jb20iLCJpYXQiOjE3NTU3OTAwMjQsImV4cCI6MTc1NTg3NjQyNH0.HOJC5X4thEWwbnDzLbwVgVEqeZzvnylbLdZt2ZrZr9w', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(102, '2025-08-28 15:30:07.000000', b'1', b'1', '61bb13ee-5baf-455b-9d42-8eaece29e7a7', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(103, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjVAY29tcGFueS5jb20iLCJpYXQiOjE3NTU3OTAyMDcsImV4cCI6MTc1NTg3NjYwN30.qVt0yA8PT2cHHVLzv3x73izpgajlnJGYJz-pA4YxOtg', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(152, '2025-08-28 15:43:52.000000', b'1', b'1', 'e69b52a2-1b49-4317-bc0a-ae2e5cd10b71', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc'),
(153, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjFAY29tcGFueS5jb20iLCJpYXQiOjE3NTU3OTEwMzIsImV4cCI6MTc1NTg3NzQzMn0.n_yEVyCsp8Lsko6rXz8hAA36YPIit6BGNm-p0Ymc7yg', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc'),
(154, '2025-08-28 15:45:41.000000', b'1', b'1', 'e24ac5b6-00b2-441d-aaa5-98d1aa3ebf85', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(155, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTU3OTExNDEsImV4cCI6MTc1NTg3NzU0MX0.lEEa-X2n4LjuQrsx_sbO86T2_RFBHPPAQfrNJ-5w_tQ', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(156, '2025-08-28 16:05:24.000000', b'1', b'1', '5eb8e607-0480-4ab1-816e-342a3cb5a539', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(157, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTU3OTIzMjQsImV4cCI6MTc1NTg3ODcyNH0.vOetDY3hJk7HCGmlTeMu_m0wLmMFRb5a95kXzup7Uhk', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(158, '2025-08-28 17:05:31.000000', b'1', b'1', '8d5cae5d-fe33-412e-aca6-6f93c591149c', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(159, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjRAY29tcGFueS5jb20iLCJpYXQiOjE3NTU3OTU5MzEsImV4cCI6MTc1NTg4MjMzMX0.ogYP8z0YmdfLaT0TPM73-Bif_ojJFkD9ZpiipshgWj8', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(160, '2025-08-28 17:36:18.000000', b'1', b'1', 'ced8e7f8-5360-4958-9a17-0b5d2fd947ea', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc'),
(161, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjFAY29tcGFueS5jb20iLCJpYXQiOjE3NTU3OTc3NzgsImV4cCI6MTc1NTg4NDE3OH0.mVJQcPZ-17l8NYRpV61XP9iK0TO26Nv8hGskyKXZ424', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc'),
(202, '2025-08-28 20:21:40.000000', b'1', b'1', '84d363ce-fda9-4e5b-b44a-aa9efb1bb850', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(203, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjRAY29tcGFueS5jb20iLCJpYXQiOjE3NTU4MDc3MDAsImV4cCI6MTc1NTg5NDEwMH0.OyqPxvHtCyEODSnufDRy2P-ylVsPr0q01AZJ68_ybuA', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(252, '2025-08-28 20:54:16.000000', b'1', b'1', '0bc2f24d-cf82-4c5a-bbe3-2c476edbc2e8', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(253, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTU4MDk2NTYsImV4cCI6MTc1NTg5NjA1Nn0.lI9OxW30-q8Z_-dLK65zoEiJqhZSIw7eWS7KLESXUfM', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(254, '2025-08-28 20:55:39.000000', b'1', b'1', 'ec949030-6e9d-4ae2-b698-b8a992024f5a', 'BEARER', 'f3d46c8d-ff12-4476-9177-012f74c4f0c1'),
(255, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjZAY29tcGFueS5jb20iLCJpYXQiOjE3NTU4MDk3MzksImV4cCI6MTc1NTg5NjEzOX0.jJt_bjEb-uFIjQVQyBCxx1Ct8TqzUdYg80lP263Q9TQ', 'BEARER', 'f3d46c8d-ff12-4476-9177-012f74c4f0c1'),
(256, '2025-08-28 20:56:31.000000', b'1', b'1', '949bd63b-bd42-483b-abfc-133e77552c57', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(257, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjRAY29tcGFueS5jb20iLCJpYXQiOjE3NTU4MDk3OTEsImV4cCI6MTc1NTg5NjE5MX0.FP0AdYf3Pp7AxI1lRM5w92oj7JSGOtbTqlpfJiB44qQ', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(302, '2025-08-28 21:03:16.000000', b'0', b'0', '8a4ed104-2cde-4259-a027-f14b359f18d4', 'BEARER', 'f3d46c8d-ff12-4476-9177-012f74c4f0c1'),
(303, NULL, b'0', b'0', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjZAY29tcGFueS5jb20iLCJpYXQiOjE3NTU4MTAxOTUsImV4cCI6MTc1NTg5NjU5NX0.n6MVc0Qo0LUgvsjS0mY_uWVva_mslKVCbNgr3CrcBVA', 'BEARER', 'f3d46c8d-ff12-4476-9177-012f74c4f0c1'),
(352, '2025-08-29 12:08:03.000000', b'1', b'1', '46c0f609-e9bb-4082-9f69-7419a306e568', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(353, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjVAY29tcGFueS5jb20iLCJpYXQiOjE3NTU4NjQ0ODIsImV4cCI6MTc1NTk1MDg4Mn0.T--njCY3peIg7G_az16OIBF5jniqnH_pCFHn4ecsgyA', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(354, '2025-08-29 12:09:50.000000', b'1', b'1', 'f3ec654e-c30c-4d95-8f5e-4c0eab3f0f66', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(355, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjRAY29tcGFueS5jb20iLCJpYXQiOjE3NTU4NjQ1OTAsImV4cCI6MTc1NTk1MDk5MH0.76M--Y9RfPXLQiggcc_o5dqDt6sfpOTSzS5bcjZbghc', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(402, '2025-08-29 12:16:01.000000', b'0', b'0', 'c22b783f-bb2e-4006-a7db-4dcbb2449b51', 'BEARER', '95e01a59-4e56-44d4-afa7-9a48c99954f4'),
(403, NULL, b'0', b'0', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjdAY29tcGFueS5jb20iLCJpYXQiOjE3NTU4NjQ5NjEsImV4cCI6MTc1NTk1MTM2MX0.JbESbV71CWSbkl8SeONg1LrsRDOdtciF81TIk-CSGmo', 'BEARER', '95e01a59-4e56-44d4-afa7-9a48c99954f4'),
(452, '2025-08-30 13:29:04.000000', b'1', b'1', '62d0becd-2da0-4e4f-be91-7d6c5fe19ed8', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(453, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTU5NTU3NDQsImV4cCI6MTc1NjA0MjE0NH0.PuFN9C1cJXCrJsZCwqIB6h57I97F89Xc7bY8b7w9Wd0', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(454, '2025-08-30 13:30:40.000000', b'1', b'1', 'c46c3989-1b61-44bd-9dbe-5bcbcfcb0e43', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc'),
(455, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjFAY29tcGFueS5jb20iLCJpYXQiOjE3NTU5NTU4NDAsImV4cCI6MTc1NjA0MjI0MH0.BUPppd9ljJCIVzKFB8y1dN-QIFnRoNrVaoYLZs55fv0', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc'),
(502, '2025-08-30 14:40:51.000000', b'1', b'1', '049d4df1-8f2f-4821-92de-d35f6fe7b08e', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(503, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTU5NjAwNTAsImV4cCI6MTc1NjA0NjQ1MH0.y5Rm0HQgSkGaoh23o1o94MHe3WrjtUlz2R8Ka0hJqM0', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(504, '2025-08-30 14:45:38.000000', b'1', b'1', 'ad57f811-473c-421f-a53e-22a84e349875', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(505, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjRAY29tcGFueS5jb20iLCJpYXQiOjE3NTU5NjAzMzgsImV4cCI6MTc1NjA0NjczOH0.btLWzw7S4nYXimUqupg3Kvv_qjM1sECUqb6lKC5tv-g', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(506, '2025-08-30 14:46:44.000000', b'1', b'1', 'bde3fcb9-55e8-42a7-9cc6-6a38819d124d', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc'),
(507, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjFAY29tcGFueS5jb20iLCJpYXQiOjE3NTU5NjA0MDQsImV4cCI6MTc1NjA0NjgwNH0.XGjIq5pExBxA36stlIzC7O0M6WT4XwQ5hJT5beK25YY', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc'),
(552, '2025-08-30 18:13:20.000000', b'1', b'1', '8c246ff2-96e4-4653-9277-6b299b10b88c', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(553, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTU5NzI4MDAsImV4cCI6MTc1NjA1OTIwMH0.7j3yeuA7Gb2b8d20OC2HyB06IvajsqMesg4-BK4Oaco', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(602, '2025-08-31 17:24:29.000000', b'1', b'1', '749e1525-35ac-480d-b252-f70fa80dcafe', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(603, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTYwNTYyNjksImV4cCI6MTc1NjE0MjY2OX0.3uEg_uUixAcQOXG3oGD5wuj_m6gRZ3G2M_T-gNhfhRM', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(604, '2025-08-31 18:12:33.000000', b'1', b'1', '4ae99bf3-faf8-4684-a6cf-7476c4e782cc', 'BEARER', 'fee9a2f5-c3c5-4025-86e6-9502d6de354d'),
(605, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjJAY29tcGFueS5jb20iLCJpYXQiOjE3NTYwNTkxNTMsImV4cCI6MTc1NjE0NTU1M30.Ck1UR2opDYNBogPYkW0H0InSe2A0nG3eACqJQF5IvnY', 'BEARER', 'fee9a2f5-c3c5-4025-86e6-9502d6de354d'),
(606, '2025-08-31 18:20:01.000000', b'1', b'1', '0fb4c2d7-b20a-4ad2-83b1-5ef5d96e0755', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(607, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjRAY29tcGFueS5jb20iLCJpYXQiOjE3NTYwNTk2MDEsImV4cCI6MTc1NjE0NjAwMX0.n8GapvjomFOnG-sxcTCHtA9l7Qv_0ZO4N1UN00p2nDE', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(608, '2025-08-31 18:23:57.000000', b'1', b'1', 'b923305a-6103-45a2-a701-28718270da60', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(609, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjVAY29tcGFueS5jb20iLCJpYXQiOjE3NTYwNTk4MzcsImV4cCI6MTc1NjE0NjIzN30.H9UTmW1oyaJxHt5XgejJtgEo5Jd91nIc1IpAuTbyhos', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(610, '2025-08-31 18:26:00.000000', b'1', b'1', 'ddd8d313-3f4a-4fe6-856f-0acf702029e6', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(611, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTYwNTk5NjAsImV4cCI6MTc1NjE0NjM2MH0.D4TbMqATh8VhdzwLcqfLohlAbNx8uPEpcTOCrjhS4nY', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(612, '2025-08-31 18:27:17.000000', b'0', b'0', '2648c921-1007-457a-87ec-df95130cc085', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(613, NULL, b'0', b'0', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjVAY29tcGFueS5jb20iLCJpYXQiOjE3NTYwNjAwMzcsImV4cCI6MTc1NjE0NjQzN30.QM7mU_124qMWnRQc4xzkEHfulBTEy2jgNJjKhRdjhMU', 'BEARER', '039ba269-3f11-4fc1-8535-bda757717195'),
(652, '2025-08-31 21:40:27.000000', b'1', b'1', '8b0f83bb-620d-4fef-a522-0523cadf2d0b', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(653, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTYwNzE2MjcsImV4cCI6MTc1NjE1ODAyN30.DoA6pwKCWHmJUeqzcm_Z3ebR1qPMGb9hC-71tl63ooU', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(702, '2025-08-31 21:52:21.000000', b'1', b'1', '6fbbaebf-a642-4cc0-8df0-cb4c9a883fa9', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(703, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTYwNzIzNDEsImV4cCI6MTc1NjE1ODc0MX0.vA1QCXfIdKPf8OmbfTsqwwfVQqaq3qHyeRyr05RsX_s', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(752, '2025-09-01 09:37:55.000000', b'1', b'1', 'a47f58e0-a893-4a86-bb30-c9a8cb1baa06', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(753, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTYxMTQ2NzUsImV4cCI6MTc1NjIwMTA3NX0.-sI2Q7KxO9lBAz0E2hBh-tJFUfDmZxHwuN7VNq4JiB4', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(754, '2025-09-01 09:38:25.000000', b'0', b'0', 'c29143b4-73c3-4971-8055-22808105392c', 'BEARER', 'fee9a2f5-c3c5-4025-86e6-9502d6de354d'),
(755, NULL, b'0', b'0', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjJAY29tcGFueS5jb20iLCJpYXQiOjE3NTYxMTQ3MDUsImV4cCI6MTc1NjIwMTEwNX0.2qaVs2zCzoX7hlpXKm2uEVW5G5axdiY82N9uylRnQjM', 'BEARER', 'fee9a2f5-c3c5-4025-86e6-9502d6de354d'),
(756, '2025-09-01 09:39:21.000000', b'1', b'1', '66834379-2edd-4c2c-a611-2b67f2114a49', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc'),
(757, NULL, b'1', b'1', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjFAY29tcGFueS5jb20iLCJpYXQiOjE3NTYxMTQ3NjEsImV4cCI6MTc1NjIwMTE2MX0.vtg4ekmiAP34dW8T7t1KokAR7cuJS4WJhBE0RtjR544', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc'),
(802, '2025-09-01 12:01:36.000000', b'0', b'0', '1ee3a3dc-a423-4d47-9ef8-30ade9ec2022', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(803, NULL, b'0', b'0', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjRAY29tcGFueS5jb20iLCJpYXQiOjE3NTYxMjMyOTYsImV4cCI6MTc1NjIwOTY5Nn0.5a8OgOF_UJa8j-ft4aMY2jlaUjXsmtLjGeg0Rqic4Vw', 'BEARER', '5b028fae-2103-45d0-96c2-11c19feff86c'),
(804, '2025-09-01 12:02:30.000000', b'0', b'0', '275404c6-2139-40c1-a95b-8ca65b0ed6fa', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(805, NULL, b'0', b'0', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX0FETUlOIl0sInN1YiI6ImJvdWRhbW9oYW1lZDA2MEBnbWFpbC5jb20iLCJpYXQiOjE3NTYxMjMzNTAsImV4cCI6MTc1NjIwOTc1MH0.xyDgU_ZDy9bIVV-KsbCa6WJR0tM_qbKSes3he8xck9M', 'BEARER', '72a06627-6a2d-46b3-8d49-045145038d3d'),
(806, '2025-09-01 12:04:07.000000', b'0', b'0', '1cae6431-a3d7-46f3-a0ba-5441fd58c742', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc'),
(807, NULL, b'0', b'0', 'eyJhbGciOiJIUzI1NiJ9.eyJ1c2VyVHlwZSI6WyJST0xFX1VTRVIiXSwic3ViIjoidXNlcjFAY29tcGFueS5jb20iLCJpYXQiOjE3NTYxMjM0NDcsImV4cCI6MTc1NjIwOTg0N30.jl3Y9dG1_DXMpXrssl5OVU63Jfb_Pp5qJqt8BiW8wmA', 'BEARER', 'f52ceb21-0239-408c-9ff4-906f31bb2fbc');

-- --------------------------------------------------------

--
-- بنية الجدول `token_seq`
--

CREATE TABLE `token_seq` (
  `next_val` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- إرجاع أو استيراد بيانات الجدول `token_seq`
--

INSERT INTO `token_seq` (`next_val`) VALUES
(901);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `audit_log`
--
ALTER TABLE `audit_log`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `certificate_requests`
--
ALTER TABLE `certificate_requests`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKws17un2j97n4nm8n6r9n937q` (`encadrant_id`),
  ADD KEY `FK4ann91kj1mxftqic2wsj80rhf` (`module_id`),
  ADD KEY `FK4pd2fj4l84hcj2eimpay128sf` (`reviewed_by`);

--
-- Indexes for table `chapitre`
--
ALTER TABLE `chapitre`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK6ib8ffx8ctxcsx6xkm5mjci24` (`sous_module_id`);

--
-- Indexes for table `demande_en`
--
ALTER TABLE `demande_en`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKe8kiiwsr8v7gqkgsxnrpobfu` (`renion_id`),
  ADD KEY `FKcgukh4wujb1j1xcclwbd6nq1n` (`module_id`);

--
-- Indexes for table `demande_renion`
--
ALTER TABLE `demande_renion`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `emploi`
--
ALTER TABLE `emploi`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `encadrants`
--
ALTER TABLE `encadrants`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK8ifw2qcqrtuxtiovq08x6c8cp` (`code`),
  ADD UNIQUE KEY `UKdpb7iw0m125093u24qleouldp` (`email`);

--
-- Indexes for table `entity_audit_trail`
--
ALTER TABLE `entity_audit_trail`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `location`
--
ALTER TABLE `location`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `mecanism_suivre`
--
ALTER TABLE `mecanism_suivre`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKollxsffw4li3py6aey9qiksu` (`result_id`);

--
-- Indexes for table `modules`
--
ALTER TABLE `modules`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKrs2od3w3c090tstp53aao2df8` (`user_id`),
  ADD KEY `FKmq0kvc0wagry1wms3repu0wdv` (`project_id`);

--
-- Indexes for table `module_certificates`
--
ALTER TABLE `module_certificates`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKb7mhtata4aksoa1kreqtybtxd` (`request_id`),
  ADD KEY `FKtt2ytv0lfd6v091pmlbjht0h` (`approved_by`),
  ADD KEY `FKa8fpv3uvamkhiwejcbb5mpo4w` (`encadrant_id`),
  ADD KEY `FKh0ksux0019p1dnqgx3sy9apu4` (`module_id`);

--
-- Indexes for table `objectif`
--
ALTER TABLE `objectif`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK4o45g0ddbark66h2pb6i5kpak` (`renion_id`);

--
-- Indexes for table `objectif_renion`
--
ALTER TABLE `objectif_renion`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `participant`
--
ALTER TABLE `participant`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `photo_profil`
--
ALTER TABLE `photo_profil`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `projet`
--
ALTER TABLE `projet`
  ADD PRIMARY KEY (`projectid`),
  ADD UNIQUE KEY `UKpjb7k6eavchfllveq6572yvdc` (`reunion_cloture_id`),
  ADD UNIQUE KEY `UKdv8r0jn6mjhn2ok79hci4xgf6` (`reunion_lancement_id`),
  ADD KEY `FKf1sbgdtqmypw9kwxf6fv1i2jr` (`chef_pro`);

--
-- Indexes for table `projet_audit_trail`
--
ALTER TABLE `projet_audit_trail`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `proposal_section`
--
ALTER TABLE `proposal_section`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `renion`
--
ALTER TABLE `renion`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKcu4aim9kab6ktsyjr3fpnynd` (`projet_id`);

--
-- Indexes for table `resolution`
--
ALTER TABLE `resolution`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKcm916m33xktrxn1915rf4c5x0` (`objectif_id`);

--
-- Indexes for table `resultat_renion`
--
ALTER TABLE `resultat_renion`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK59al9fsgc18ecx7ucdtkkuofa` (`demande_id`);

--
-- Indexes for table `sous_modules`
--
ALTER TABLE `sous_modules`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK93ox0kmu8kwn3nyu9fk1t7ggt` (`module_id`);

--
-- Indexes for table `taches`
--
ALTER TABLE `taches`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKlv75bp3y1kedg0ype9vglr9b6` (`chapitre_id`);

--
-- Indexes for table `token`
--
ALTER TABLE `token`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKpddrhgwxnms2aceeku9s2ewy5` (`token`),
  ADD KEY `FK67n146yqwfpqf0x6hrr71e0se` (`user_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `audit_log`
--
ALTER TABLE `audit_log`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `entity_audit_trail`
--
ALTER TABLE `entity_audit_trail`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `projet_audit_trail`
--
ALTER TABLE `projet_audit_trail`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `proposal_section`
--
ALTER TABLE `proposal_section`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- قيود الجداول المُلقاة.
--

--
-- قيود الجداول `certificate_requests`
--
ALTER TABLE `certificate_requests`
  ADD CONSTRAINT `FK4ann91kj1mxftqic2wsj80rhf` FOREIGN KEY (`module_id`) REFERENCES `modules` (`id`),
  ADD CONSTRAINT `FK4pd2fj4l84hcj2eimpay128sf` FOREIGN KEY (`reviewed_by`) REFERENCES `encadrants` (`id`),
  ADD CONSTRAINT `FKws17un2j97n4nm8n6r9n937q` FOREIGN KEY (`encadrant_id`) REFERENCES `encadrants` (`id`);

--
-- قيود الجداول `chapitre`
--
ALTER TABLE `chapitre`
  ADD CONSTRAINT `FK6ib8ffx8ctxcsx6xkm5mjci24` FOREIGN KEY (`sous_module_id`) REFERENCES `sous_modules` (`id`);

--
-- قيود الجداول `demande_en`
--
ALTER TABLE `demande_en`
  ADD CONSTRAINT `FKcgukh4wujb1j1xcclwbd6nq1n` FOREIGN KEY (`module_id`) REFERENCES `modules` (`id`),
  ADD CONSTRAINT `FKe8kiiwsr8v7gqkgsxnrpobfu` FOREIGN KEY (`renion_id`) REFERENCES `renion` (`id`);

--
-- قيود الجداول `mecanism_suivre`
--
ALTER TABLE `mecanism_suivre`
  ADD CONSTRAINT `FKollxsffw4li3py6aey9qiksu` FOREIGN KEY (`result_id`) REFERENCES `resultat_renion` (`id`);

--
-- قيود الجداول `modules`
--
ALTER TABLE `modules`
  ADD CONSTRAINT `FKmq0kvc0wagry1wms3repu0wdv` FOREIGN KEY (`project_id`) REFERENCES `projet` (`projectid`),
  ADD CONSTRAINT `FKrs2od3w3c090tstp53aao2df8` FOREIGN KEY (`user_id`) REFERENCES `encadrants` (`id`);

--
-- قيود الجداول `module_certificates`
--
ALTER TABLE `module_certificates`
  ADD CONSTRAINT `FKa8fpv3uvamkhiwejcbb5mpo4w` FOREIGN KEY (`encadrant_id`) REFERENCES `encadrants` (`id`),
  ADD CONSTRAINT `FKh0ksux0019p1dnqgx3sy9apu4` FOREIGN KEY (`module_id`) REFERENCES `modules` (`id`),
  ADD CONSTRAINT `FKku1ng0pnpr2pmv5db12b403tc` FOREIGN KEY (`request_id`) REFERENCES `certificate_requests` (`id`),
  ADD CONSTRAINT `FKtt2ytv0lfd6v091pmlbjht0h` FOREIGN KEY (`approved_by`) REFERENCES `encadrants` (`id`);

--
-- قيود الجداول `objectif`
--
ALTER TABLE `objectif`
  ADD CONSTRAINT `FK4o45g0ddbark66h2pb6i5kpak` FOREIGN KEY (`renion_id`) REFERENCES `renion` (`id`);

--
-- قيود الجداول `projet`
--
ALTER TABLE `projet`
  ADD CONSTRAINT `FKec8odlip5n3baesu0ll12auig` FOREIGN KEY (`reunion_cloture_id`) REFERENCES `renion` (`id`),
  ADD CONSTRAINT `FKf1sbgdtqmypw9kwxf6fv1i2jr` FOREIGN KEY (`chef_pro`) REFERENCES `encadrants` (`id`),
  ADD CONSTRAINT `FKfbi51kd09ynbft677me5l77q1` FOREIGN KEY (`reunion_lancement_id`) REFERENCES `renion` (`id`);

--
-- قيود الجداول `renion`
--
ALTER TABLE `renion`
  ADD CONSTRAINT `FKcu4aim9kab6ktsyjr3fpnynd` FOREIGN KEY (`projet_id`) REFERENCES `projet` (`projectid`);

--
-- قيود الجداول `resolution`
--
ALTER TABLE `resolution`
  ADD CONSTRAINT `FKcm916m33xktrxn1915rf4c5x0` FOREIGN KEY (`objectif_id`) REFERENCES `objectif` (`id`);

--
-- قيود الجداول `resultat_renion`
--
ALTER TABLE `resultat_renion`
  ADD CONSTRAINT `FK59al9fsgc18ecx7ucdtkkuofa` FOREIGN KEY (`demande_id`) REFERENCES `demande_en` (`id`);

--
-- قيود الجداول `sous_modules`
--
ALTER TABLE `sous_modules`
  ADD CONSTRAINT `FK93ox0kmu8kwn3nyu9fk1t7ggt` FOREIGN KEY (`module_id`) REFERENCES `modules` (`id`);

--
-- قيود الجداول `taches`
--
ALTER TABLE `taches`
  ADD CONSTRAINT `FKlv75bp3y1kedg0ype9vglr9b6` FOREIGN KEY (`chapitre_id`) REFERENCES `chapitre` (`id`);

--
-- قيود الجداول `token`
--
ALTER TABLE `token`
  ADD CONSTRAINT `FK67n146yqwfpqf0x6hrr71e0se` FOREIGN KEY (`user_id`) REFERENCES `encadrants` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
