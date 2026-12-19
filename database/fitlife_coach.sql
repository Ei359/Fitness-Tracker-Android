-- FitLifeCoach database schema (MySQL 8.4)
-- Structure only; no sample or personal records.

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS `fitlife_coach` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `fitlife_coach`;

CREATE TABLE `password_reset_otps` (
  `id` int NOT NULL,
  `user_id` int NOT NULL,
  `otp_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `otp_expires_at` datetime NOT NULL,
  `reset_token_hash` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `reset_token_expires_at` datetime DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `step_history` (
  `step_id` int NOT NULL,
  `user_id` int NOT NULL,
  `steps` int NOT NULL,
  `step_date` date NOT NULL,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `users` (
  `id` int NOT NULL,
  `full_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `height_cm` decimal(5,2) DEFAULT NULL,
  `weight_kg` decimal(5,2) DEFAULT NULL,
  `fitness_goal` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `weight_history` (
  `weight_id` int NOT NULL,
  `user_id` int NOT NULL,
  `weight_kg` decimal(5,2) NOT NULL,
  `client_timestamp` bigint NOT NULL,
  `recorded_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `workout_sessions` (
  `session_id` int NOT NULL,
  `user_id` int NOT NULL,
  `workout_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `workout_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `duration_minutes` int NOT NULL,
  `calories_burned` int NOT NULL,
  `difficulty` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `distance_km` decimal(8,2) NOT NULL DEFAULT '0.00',
  `completed_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE `password_reset_otps`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

ALTER TABLE `step_history`
  ADD PRIMARY KEY (`step_id`),
  ADD UNIQUE KEY `uq_step_user_date` (`user_id`,`step_date`),
  ADD KEY `idx_step_user_date` (`user_id`,`step_date`);

ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

ALTER TABLE `weight_history`
  ADD PRIMARY KEY (`weight_id`),
  ADD UNIQUE KEY `uq_weight_user_timestamp` (`user_id`,`client_timestamp`),
  ADD KEY `idx_weight_user_date` (`user_id`,`recorded_at`);

ALTER TABLE `workout_sessions`
  ADD PRIMARY KEY (`session_id`),
  ADD KEY `idx_workout_user_date` (`user_id`,`completed_at`);

ALTER TABLE `password_reset_otps`
  MODIFY `id` int NOT NULL AUTO_INCREMENT;

ALTER TABLE `step_history`
  MODIFY `step_id` int NOT NULL AUTO_INCREMENT;

ALTER TABLE `users`
  MODIFY `id` int NOT NULL AUTO_INCREMENT;

ALTER TABLE `weight_history`
  MODIFY `weight_id` int NOT NULL AUTO_INCREMENT;

ALTER TABLE `workout_sessions`
  MODIFY `session_id` int NOT NULL AUTO_INCREMENT;

ALTER TABLE `step_history`
  ADD CONSTRAINT `fk_step_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `weight_history`
  ADD CONSTRAINT `fk_weight_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

ALTER TABLE `workout_sessions`
  ADD CONSTRAINT `fk_workout_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;
