-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Hôte : 127.0.0.1
-- Généré le : jeu. 08 jan. 2026 à 14:02
-- Version du serveur : 10.4.32-MariaDB
-- Version de PHP : 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de données : `university`
--

-- --------------------------------------------------------

--
-- Structure de la table `course`
--

CREATE TABLE `course` (
  `id` int(11) NOT NULL,
  `course_id` varchar(100) NOT NULL,
  `name` varchar(255) NOT NULL,
  `level` varchar(100) NOT NULL,
  `class_name` varchar(100) NOT NULL,
  `module` varchar(100) NOT NULL,
  `credit` int(11) NOT NULL,
  `periode` varchar(15) NOT NULL,
  `Heure` varchar(15) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `course`
--

INSERT INTO `course` (`id`, `course_id`, `name`, `level`, `class_name`, `module`, `credit`, `periode`, `Heure`) VALUES
(10, 'CODE-25-0001', 'ANALYSE 1A', '1st year', '3IL', 'MATHEMATIQUES', 3, '1st Semester', '40heures'),
(13, 'CODE-25-0002', 'ALGEBRE', '1st year', '3IL', 'MATHEMATIQUES', 3, '1st Semester', '40heures'),
(14, 'CODE-25-0003', 'MECANIQUE DU POINT', '1st year', '3IL', 'SCIENCE DE L\'INGENIEUR', 3, '1st Semester', '40heures'),
(16, 'CODE-25-0005', 'ELECTRONIQUE', '1st year', '3IL', 'SCIENCE DE L\'INGENIEUR', 2, '1st Semester', '30'),
(18, 'CODE-25-0006', 'THERMODYNAMIQUE', '1st year', '3IL', 'SCIENCE DE L\'INGENIEUR', 2, '1st Semester', '30'),
(19, 'CODE-25-0007', 'CHIMIE GENERALE', '1st year', '3IL', 'SCIENCE DE L\'INGENIEUR', 2, '1st Semester', '30'),
(20, 'CODE-25-0008', 'PROJET CULTUREL', '1st year', '3IL', 'RESSOURCES HUMAINES', 2, '1st Semester', '30'),
(21, 'CODE-25-0009', 'ANGLAIS', '1st year', '3IL', 'RESSOURCES HUMAINES', 2, '1st Semester', '30'),
(22, 'CODE-25-0010', 'PROGRAMMATION C', '1st year', '3IL', 'INFORMATIQUE', 2, '1st Semester', '30');

-- --------------------------------------------------------

--
-- Structure de la table `etudiants`
--

CREATE TABLE `etudiants` (
  `id` varchar(50) NOT NULL,
  `matricule` varchar(50) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `scan_count` int(11) DEFAULT 0,
  `expire` tinyint(1) DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `grades`
--

CREATE TABLE `grades` (
  `grade_id` int(11) NOT NULL,
  `student_id` varchar(255) NOT NULL,
  `teacher_id` varchar(250) NOT NULL,
  `course_id` varchar(100) NOT NULL,
  `level` varchar(100) DEFAULT NULL,
  `class_name` varchar(100) DEFAULT NULL,
  `semester` int(11) NOT NULL,
  `cc1` double DEFAULT NULL,
  `cc2` double DEFAULT NULL,
  `sn1` double DEFAULT NULL,
  `cc3` double DEFAULT NULL,
  `cc4` double DEFAULT NULL,
  `sn2` double DEFAULT NULL,
  `date_recorded` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `grades`
--

INSERT INTO `grades` (`grade_id`, `student_id`, `teacher_id`, `course_id`, `level`, `class_name`, `semester`, `cc1`, `cc2`, `sn1`, `cc3`, `cc4`, `sn2`, `date_recorded`) VALUES
(2, 'TIENOVA-2025-0001', 'TIENO-2025-0001', 'CODE-25-0002', '1st year', '3IL', 1, 12, 14, 15, NULL, NULL, NULL, '2025-06-21 23:02:20'),
(3, 'TIENOVA-2025-0003', 'TIENO-2025-0001', 'CODE-25-0002', '2nd year', 'ISTDI', 1, 11, 0, 0, NULL, NULL, NULL, '2025-06-21 23:46:20'),
(5, 'TIENOVA-2025-0003', 'TIENO-2025-0001', 'CODE-25-0001', '2nd year', 'ISTDI', 1, 12, 15, 0, NULL, NULL, NULL, '2025-06-23 19:32:57'),
(6, 'TIENOVA-2025-0004', 'TIENO-2025-0002', 'CODE-25-0003', '3rd year', 'ICIA', 1, 17, 0, 0, NULL, NULL, NULL, '2025-06-23 19:49:41'),
(7, 'TIENOVA-2025-0001', 'TIENO-2025-0002', 'CODE-25-0003', '1st year', '3IL', 1, 14, 0, 0, NULL, NULL, NULL, '2025-06-23 19:53:01'),
(11, 'TIENOVA-2025-0001', 'TIENO-2025-0001', 'CODE-25-0001', '1st year', '3IL', 1, 13, 14, 14, NULL, NULL, NULL, '2025-06-24 21:50:30'),
(12, 'TIENOVA-2025-0002', 'TIENO-2025-0001', 'CODE-25-0001', '1st year', '3IL', 1, 12, 18, 11, NULL, NULL, NULL, '2025-06-24 21:50:45'),
(13, 'TIENOVA-2025-0006', 'TIENO-2025-0001', 'CODE-25-0001', '1st year', '3IL', 1, 10, 9, 11, NULL, NULL, NULL, '2025-06-26 18:57:00'),
(14, 'TIENOVA-2025-0006', 'TIENO-2025-0001', 'CODE-25-0002', '1st year', '3IL', 1, 15, 8, 12, NULL, NULL, NULL, '2025-06-26 18:58:32'),
(15, 'TIENOVA-2025-0006', 'TIENO-2025-0002', 'CODE-25-0003', '1st year', '3IL', 1, 3, 5, 8, NULL, NULL, NULL, '2025-06-26 19:00:27'),
(16, 'TIENOVA-2025-0006', 'TIENO-2025-0003', 'CODE-25-0005', '1st year', '3IL', 1, 8, 10, 13, NULL, NULL, NULL, '2025-06-26 19:01:21'),
(17, 'TIENOVA-2025-0006', 'TIENO-2025-0004', 'CODE-25-0006', '1st year', '3IL', 1, 5, 4, 13, NULL, NULL, NULL, '2025-06-26 19:02:50'),
(18, 'TIENOVA-2025-0006', 'TIENO-2025-0005', 'CODE-25-0007', '1st year', '3IL', 1, 14, 15, 12, NULL, NULL, NULL, '2025-06-26 19:04:03'),
(19, 'TIENOVA-2025-0006', 'TIENO-2025-0006', 'CODE-25-0008', '1st year', '3IL', 1, 16, 15, 18, NULL, NULL, NULL, '2025-06-26 19:04:39'),
(20, 'TIENOVA-2025-0006', 'TIENO-2025-0007', 'CODE-25-0009', '1st year', '3IL', 1, 13, 15, 16, NULL, NULL, NULL, '2025-06-26 19:06:10');

-- --------------------------------------------------------

--
-- Structure de la table `grade_request`
--

CREATE TABLE `grade_request` (
  `id` int(11) NOT NULL,
  `student_id` varchar(50) DEFAULT NULL,
  `teacher_id` varchar(50) DEFAULT NULL,
  `course_id` varchar(50) DEFAULT NULL,
  `message` text DEFAULT NULL,
  `photo_path` varchar(255) DEFAULT NULL,
  `date_sent` datetime DEFAULT current_timestamp(),
  `status` enum('en attente','acceptée','refusée') DEFAULT 'en attente'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `grade_request`
--

INSERT INTO `grade_request` (`id`, `student_id`, `teacher_id`, `course_id`, `message`, `photo_path`, `date_sent`, `status`) VALUES
(1, 'TIENOVA-2025-0001', 'TIENO-2025-0001', 'CODE-25-0002', 'Bonsoir', 'C:\\Users\\user\\Documents\\NetBeansProjects\\Universitys\\images\\supports\\Capture d’écran 2024-12-09 050606.png', '2025-06-25 21:24:27', 'refusée'),
(2, 'TIENOVA-2025-0006', 'TIENO-2025-0002', 'CODE-25-0003', 'ERREUR DE CALCULE ', 'C:\\Users\\user\\Documents\\NetBeansProjects\\Universitys\\images\\supports\\6a572e4f-9fa7-4466-b808-7068dfd3cc4a.jpeg', '2025-06-27 14:00:53', 'refusée'),
(3, 'TIENOVA-2025-0001', 'TIENO-2025-0002', 'CODE-25-0003', '<html dir=\"ltr\"><head></head><body contenteditable=\"true\"><p style=\"text-align: left;\"><font face=\"Algerian\" color=\"#1a0068\">Bonjour Monsieur&nbsp;</font></p></body></html>', 'C:\\Users\\user\\Documents\\NetBeansProjects\\Universitys\\images\\supports\\Capture d’écran 2025-01-16 203813.png', '2025-07-01 21:29:31', 'en attente'),
(4, 'TIENOVA-2025-0006', 'TIENO-2025-0002', 'CODE-25-0003', 'FUCK YOU', 'C:\\Users\\user\\Documents\\NetBeansProjects\\Universitys\\images\\supports\\téléchargé.jpeg', '2025-07-03 14:52:40', 'en attente'),
(5, 'TIENOVA-2025-0001', 'TIENO-2025-0002', 'CODE-25-0003', 'TGFGF', 'C:\\Users\\user\\Documents\\NetBeansProjects\\Universitys\\images\\supports\\Capture d’écran 2025-01-16 203813.png', '2025-07-04 14:17:00', 'en attente');

-- --------------------------------------------------------

--
-- Structure de la table `promotion_log`
--

CREATE TABLE `promotion_log` (
  `id` int(11) NOT NULL,
  `student_id` text NOT NULL,
  `old_level` text NOT NULL,
  `new_level` text NOT NULL,
  `promotion_date` text DEFAULT curdate(),
  `missing_s1_credits` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `settings`
--

CREATE TABLE `settings` (
  `id` int(11) NOT NULL,
  `lock_grades` tinyint(1) DEFAULT 0,
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `settings`
--

INSERT INTO `settings` (`id`, `lock_grades`, `start_date`, `end_date`) VALUES
(1, 0, '2025-07-02', '2025-07-02');

-- --------------------------------------------------------

--
-- Structure de la table `student`
--

CREATE TABLE `student` (
  `id` int(11) NOT NULL,
  `student_id` varchar(255) DEFAULT NULL,
  `First_name` varchar(250) DEFAULT NULL,
  `Last_Name` varchar(250) DEFAULT NULL,
  `gender` varchar(250) DEFAULT NULL,
  `birth_date` date DEFAULT NULL,
  `Year` varchar(11) DEFAULT NULL,
  `Level` varchar(250) DEFAULT NULL,
  `Class` varchar(250) DEFAULT NULL,
  `image` varchar(600) DEFAULT NULL,
  `date_insert` date DEFAULT NULL,
  `date_update` date DEFAULT NULL,
  `date_delete` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `student`
--

INSERT INTO `student` (`id`, `student_id`, `First_name`, `Last_Name`, `gender`, `birth_date`, `Year`, `Level`, `Class`, `image`, `date_insert`, `date_update`, `date_delete`) VALUES
(30, 'TIENOVA-2025-0001', 'ROBBEN', 'ZANGUE', 'Male', '2025-05-26', '1st year', '1st year', '3IL', 'C:\\\\Users\\\\user\\\\Pictures\\\\téléchargé.jpg', '2025-06-15', NULL, NULL),
(31, 'TIENOVA-2025-0002', 'RICKNEL', 'TSAGUE', 'Male', '2025-02-05', NULL, '1st year', '3IL', 'C:\\\\Users\\\\user\\\\Pictures\\\\téléchargé (1).jpg', '2025-06-15', NULL, NULL),
(37, 'TIENOVA-2025-0003', 'DARRYL', 'DONBOU', 'Female', '2008-06-11', '2008', '2nd year', 'ISTDI', 'C:\\\\Users\\\\user\\\\Pictures\\\\téléchargé.jpeg', '2025-06-17', '2025-06-17', NULL),
(39, 'TIENOVA-2025-0004', 'PATRICK', 'DONGO', 'Male', '2016-06-09', NULL, '3rd year', 'ICIA', 'C:\\\\Users\\\\user\\\\Pictures\\\\zit sql3.png', '2025-06-20', NULL, NULL),
(40, 'TIENOVA-2025-0005', 'JOSEPH', 'DUCOBU', 'Male', '2003-06-10', NULL, '4th year', '3IL', 'C:\\\\Users\\\\user\\\\Desktop\\\\DUCOBU.jpg', '2025-06-24', NULL, NULL),
(41, 'TIENOVA-2025-0006', 'MARTIAL', 'FOUOTSA', 'Male', '1990-09-12', NULL, '1st year', '3IL', 'C:\\\\Users\\\\user\\\\Pictures\\\\téléchargé (1).jpg', '2025-06-26', NULL, NULL),
(43, 'TIENOVA-2025-0008', 'RER', 'UG', 'Male', '2025-10-20', NULL, '3rd year', 'ICIA', 'C:\\\\Users\\\\user\\\\Pictures\\\\6a572e4f-9fa7-4466-b808-7068dfd3cc4a.jpeg', '2025-10-04', NULL, NULL);

-- --------------------------------------------------------

--
-- Structure de la table `teacher`
--

CREATE TABLE `teacher` (
  `id` int(11) NOT NULL,
  `teacher_id` varchar(250) DEFAULT NULL,
  `First_name` varchar(250) DEFAULT NULL,
  `Last_Name` varchar(100) NOT NULL,
  `gender` varchar(250) DEFAULT NULL,
  `Course` varchar(250) DEFAULT NULL,
  `Class` varchar(100) DEFAULT NULL,
  `Level` varchar(100) DEFAULT NULL,
  `year_experience` varchar(250) DEFAULT NULL,
  `image` varchar(600) DEFAULT NULL,
  `date_insert` date DEFAULT NULL,
  `date_update` date DEFAULT NULL,
  `date_delete` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `teacher`
--

INSERT INTO `teacher` (`id`, `teacher_id`, `First_name`, `Last_Name`, `gender`, `Course`, `Class`, `Level`, `year_experience`, `image`, `date_insert`, `date_update`, `date_delete`) VALUES
(20, 'TIENO-2025-0001', 'ROGER', 'TIOMENA', 'Male', 'ANALYSE 1A, ALGEBRE', '3IL, ISTDI', '1st year, 2nd year', '6', 'src\\Teacher_Directory\\TIENO-2025-0001.jpg', '2025-06-21', '2025-06-21', NULL),
(21, 'TIENO-2025-0002', 'CHRISTIAN', 'KAZE', 'Male', 'MECANIQUE DU POINT', 'ICIA, 3IL', '4th year, 1st year', '12', 'src\\Teacher_Directory\\TIENO-2025-0002.jpg', '2025-06-23', '2025-06-23', NULL),
(22, 'TIENO-2025-0003', 'PAUL', 'TIENOU', 'Male', 'ELECTRONIQUE', '3IL', '1st year', '10', 'src\\Teacher_Directory\\TIENO-2025-0003.jpg', '2025-06-26', NULL, NULL),
(23, 'TIENO-2025-0004', 'LISE', 'TIENDEU', 'Female', 'THERMODYNAMIQUE', '3IL', '1st year', '10', 'src\\Teacher_Directory\\TIENO-2025-0004.jpg', '2025-06-26', NULL, NULL),
(24, 'TIENO-2025-0005', 'LISETTE', 'TIENDEU', 'Female', 'CHIMIE GENERALE', '3IL', '1st year', '10', 'src\\Teacher_Directory\\TIENO-2025-0005.jpg', '2025-06-26', NULL, NULL),
(25, 'TIENO-2025-0006', 'HENRY', 'WAFO', 'Male', 'PROJET CULTUREL', '3IL', '1st year', '10', 'src\\Teacher_Directory\\TIENO-2025-0006.jpg', '2025-06-26', NULL, NULL),
(26, 'TIENO-2025-0007', 'HENRIETTE', 'NWAFO', 'Female', 'ANGLAIS', '3IL, ISTDI', '1st year, 2nd year', '10', 'src\\Teacher_Directory\\TIENO-2025-0007.jpg', '2025-06-26', '2025-06-26', NULL);

-- --------------------------------------------------------

--
-- Structure de la table `timetable`
--

CREATE TABLE `timetable` (
  `id` int(11) NOT NULL,
  `day` varchar(10) DEFAULT NULL,
  `time_slot` varchar(20) DEFAULT NULL,
  `subject` varchar(100) DEFAULT NULL,
  `teacher_id` int(11) DEFAULT NULL,
  `class_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Structure de la table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `username` varchar(100) DEFAULT NULL,
  `password` varchar(100) DEFAULT NULL,
  `role` varchar(100) DEFAULT NULL,
  `student_id` varchar(250) DEFAULT NULL,
  `teacher_id` varchar(250) DEFAULT NULL,
  `date` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Déchargement des données de la table `users`
--

INSERT INTO `users` (`id`, `email`, `username`, `password`, `role`, `student_id`, `teacher_id`, `date`) VALUES
(28, NULL, 'admin', 'admin123', 'Admin', NULL, NULL, '2025-06-07'),
(51, 'jnhsf@gmail.com', 'ROBBEN_ZANGUE', 'AZERTYU', 'Student', 'TIENOVA-2025-0001', NULL, '2025-06-15'),
(52, 'azz@gmail.com', 'RICKNEL_TSAGUE', '12345678', 'Student', 'TIENOVA-2025-0002', NULL, '2025-06-15'),
(56, 'FD@gmail.com', 'PATRICK_DONGO', 'WXCVBN?N', 'Student', 'TIENOVA-2025-0004', NULL, '2025-06-20'),
(59, 'ERH@gmail.com', 'ROGERTIOMENA', 'AZERTYUI', 'Teacher', NULL, 'TIENO-2025-0001', '2025-06-20'),
(62, 'az@gmail.com', 'CHRISTIAN_KAZE', 'azertyui', 'Teacher', NULL, 'TIENO-2025-0002', '2025-06-23'),
(63, 'duco@gmail.com', 'JOSEPH_DUCOBU', '12345678', 'Student', 'TIENOVA-2025-0005', NULL, '2025-06-24'),
(64, 'JF@gmail.com', 'PAUL_TIENOU', 'AZERTYUI', 'Teacher', NULL, 'TIENO-2025-0003', '2025-06-26'),
(65, 'JF@gmail.com', 'LISE_TIENDEU', 'AZERTYUI', 'Teacher', NULL, 'TIENO-2025-0004', '2025-06-26'),
(66, 'JF@gmail.com', 'LISETTE_TIENDEU', 'AZERTYUI', 'Teacher', NULL, 'TIENO-2025-0005', '2025-06-26'),
(67, 'JF@gmail.com', 'HENRY_WAFO', 'AZERTYUI', 'Teacher', NULL, 'TIENO-2025-0006', '2025-06-26'),
(68, 'JF@gmail.com', 'HENRIETTE_NWAFO', 'AZERTYUI', 'Teacher', NULL, 'TIENO-2025-0007', '2025-06-26'),
(69, 'JNFD@gmail.com', 'MARTIAL_FOUOTSA', 'AZERTYUI', 'Student', 'TIENOVA-2025-0006', NULL, '2025-06-26'),
(70, 'RUE123', 'MARTIAL_POKWAT', 'leonieblanche123', 'Student', 'TIENOVA-2025-0007', NULL, '2025-07-04'),
(71, '', 'RER_UG', '', 'Student', 'TIENOVA-2025-0008', NULL, '2025-10-04');

--
-- Index pour les tables déchargées
--

--
-- Index pour la table `course`
--
ALTER TABLE `course`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `course_id` (`course_id`);

--
-- Index pour la table `etudiants`
--
ALTER TABLE `etudiants`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `matricule` (`matricule`);

--
-- Index pour la table `grades`
--
ALTER TABLE `grades`
  ADD PRIMARY KEY (`grade_id`),
  ADD KEY `fk_student` (`student_id`),
  ADD KEY `fk_teacher` (`teacher_id`),
  ADD KEY `fk_course` (`course_id`);

--
-- Index pour la table `grade_request`
--
ALTER TABLE `grade_request`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `promotion_log`
--
ALTER TABLE `promotion_log`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `settings`
--
ALTER TABLE `settings`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `student`
--
ALTER TABLE `student`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `student_id` (`student_id`);

--
-- Index pour la table `teacher`
--
ALTER TABLE `teacher`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `teacher_id` (`teacher_id`);

--
-- Index pour la table `timetable`
--
ALTER TABLE `timetable`
  ADD PRIMARY KEY (`id`);

--
-- Index pour la table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT pour les tables déchargées
--

--
-- AUTO_INCREMENT pour la table `course`
--
ALTER TABLE `course`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=23;

--
-- AUTO_INCREMENT pour la table `grades`
--
ALTER TABLE `grades`
  MODIFY `grade_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=21;

--
-- AUTO_INCREMENT pour la table `grade_request`
--
ALTER TABLE `grade_request`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT pour la table `promotion_log`
--
ALTER TABLE `promotion_log`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `settings`
--
ALTER TABLE `settings`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT pour la table `student`
--
ALTER TABLE `student`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=44;

--
-- AUTO_INCREMENT pour la table `teacher`
--
ALTER TABLE `teacher`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=27;

--
-- AUTO_INCREMENT pour la table `timetable`
--
ALTER TABLE `timetable`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT pour la table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=72;

--
-- Contraintes pour les tables déchargées
--

--
-- Contraintes pour la table `grades`
--
ALTER TABLE `grades`
  ADD CONSTRAINT `fk_course` FOREIGN KEY (`course_id`) REFERENCES `course` (`course_id`),
  ADD CONSTRAINT `fk_student` FOREIGN KEY (`student_id`) REFERENCES `student` (`student_id`),
  ADD CONSTRAINT `fk_teacher` FOREIGN KEY (`teacher_id`) REFERENCES `teacher` (`teacher_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
