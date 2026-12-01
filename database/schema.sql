-- MySQL dump 10.13  Distrib 8.4.13, for Win64 (x86_64)
--
-- Host: localhost    Database: smart_community_garden
-- ------------------------------------------------------
-- Server version	8.4.13

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `smart_community_garden`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `smart_community_garden` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `smart_community_garden`;

--
-- Table structure for table `gardeningtools`
--

DROP TABLE IF EXISTS `gardeningtools`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gardeningtools` (
  `tool_id` varchar(4) NOT NULL,
  `name` varchar(100) NOT NULL,
  `tool_type` varchar(50) NOT NULL,
  `borrowed` tinyint(1) NOT NULL DEFAULT '0',
  `under_maintenance` tinyint(1) NOT NULL DEFAULT '0',
  `usage_count` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`tool_id`),
  CONSTRAINT `chk_tool_id` CHECK (regexp_like(`tool_id`,_utf8mb4'^T[0-9]{3}$')),
  CONSTRAINT `chk_tool_usage` CHECK ((`usage_count` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gardeningtools`
--

LOCK TABLES `gardeningtools` WRITE;
/*!40000 ALTER TABLE `gardeningtools` DISABLE KEYS */;
/*!40000 ALTER TABLE `gardeningtools` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `gardenplots`
--

DROP TABLE IF EXISTS `gardenplots`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gardenplots` (
  `plot_id` varchar(4) NOT NULL,
  `name` varchar(100) NOT NULL,
  `size` decimal(10,2) NOT NULL,
  `crop_type` varchar(50) NOT NULL,
  `under_maintenance` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`plot_id`),
  CONSTRAINT `chk_plot_id` CHECK (regexp_like(`plot_id`,_utf8mb4'^G[0-9]{3}$')),
  CONSTRAINT `chk_plot_size` CHECK ((`size` > 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `gardenplots`
--

LOCK TABLES `gardenplots` WRITE;
/*!40000 ALTER TABLE `gardenplots` DISABLE KEYS */;
/*!40000 ALTER TABLE `gardenplots` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `loans`
--

DROP TABLE IF EXISTS `loans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `loans` (
  `loan_id` int NOT NULL AUTO_INCREMENT,
  `member_id` varchar(4) NOT NULL,
  `tool_id` varchar(4) NOT NULL,
  `loan_date` date NOT NULL,
  `due_date` date NOT NULL,
  `return_date` date DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'Active',
  PRIMARY KEY (`loan_id`),
  KEY `member_id` (`member_id`),
  KEY `tool_id` (`tool_id`),
  CONSTRAINT `loans_ibfk_1` FOREIGN KEY (`member_id`) REFERENCES `members` (`member_id`),
  CONSTRAINT `loans_ibfk_2` FOREIGN KEY (`tool_id`) REFERENCES `gardeningtools` (`tool_id`),
  CONSTRAINT `chk_loan_dates` CHECK ((`due_date` >= `loan_date`)),
  CONSTRAINT `chk_loan_status` CHECK ((`status` in (_utf8mb4'Active',_utf8mb4'Returned'))),
  CONSTRAINT `chk_return_date` CHECK (((`return_date` is null) or (`return_date` >= `loan_date`)))
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `loans`
--

LOCK TABLES `loans` WRITE;
/*!40000 ALTER TABLE `loans` DISABLE KEYS */;
/*!40000 ALTER TABLE `loans` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `maintenance`
--

DROP TABLE IF EXISTS `maintenance`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `maintenance` (
  `maintenance_id` int NOT NULL AUTO_INCREMENT,
  `resource_type` varchar(10) NOT NULL,
  `resource_id` varchar(4) NOT NULL,
  `issue_description` varchar(255) NOT NULL,
  `reported_date` date NOT NULL,
  `completion_date` date DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'Open',
  PRIMARY KEY (`maintenance_id`),
  CONSTRAINT `chk_maintenance_status` CHECK ((`status` in (_utf8mb4'Open',_utf8mb4'In Progress',_utf8mb4'Completed'))),
  CONSTRAINT `chk_maintenance_type` CHECK ((`resource_type` in (_utf8mb4'Plot',_utf8mb4'Tool')))
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `maintenance`
--

LOCK TABLES `maintenance` WRITE;
/*!40000 ALTER TABLE `maintenance` DISABLE KEYS */;
/*!40000 ALTER TABLE `maintenance` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `members`
--

DROP TABLE IF EXISTS `members`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `members` (
  `member_id` varchar(4) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `phone_number` varchar(16) NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`member_id`),
  CONSTRAINT `chk_member_id` CHECK (regexp_like(`member_id`,_utf8mb4'^M[0-9]{3}$'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `members`
--

LOCK TABLES `members` WRITE;
/*!40000 ALTER TABLE `members` DISABLE KEYS */;
/*!40000 ALTER TABLE `members` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reservations`
--

DROP TABLE IF EXISTS `reservations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reservations` (
  `reservation_id` int NOT NULL AUTO_INCREMENT,
  `member_id` varchar(4) NOT NULL,
  `plot_id` varchar(4) NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'Active',
  PRIMARY KEY (`reservation_id`),
  KEY `member_id` (`member_id`),
  KEY `idx_plot_dates` (`plot_id`,`start_date`,`end_date`),
  CONSTRAINT `reservations_ibfk_1` FOREIGN KEY (`member_id`) REFERENCES `members` (`member_id`),
  CONSTRAINT `reservations_ibfk_2` FOREIGN KEY (`plot_id`) REFERENCES `gardenplots` (`plot_id`),
  CONSTRAINT `chk_reservation_dates` CHECK ((`end_date` >= `start_date`)),
  CONSTRAINT `chk_reservation_status` CHECK ((`status` in (_utf8mb4'Active',_utf8mb4'Cancelled',_utf8mb4'Completed')))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reservations`
--

LOCK TABLES `reservations` WRITE;
/*!40000 ALTER TABLE `reservations` DISABLE KEYS */;
/*!40000 ALTER TABLE `reservations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `waterusage`
--

DROP TABLE IF EXISTS `waterusage`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `waterusage` (
  `usage_id` int NOT NULL AUTO_INCREMENT,
  `plot_id` varchar(4) NOT NULL,
  `record_date` date NOT NULL,
  `litres` decimal(10,2) NOT NULL,
  PRIMARY KEY (`usage_id`),
  KEY `plot_id` (`plot_id`),
  CONSTRAINT `waterusage_ibfk_1` FOREIGN KEY (`plot_id`) REFERENCES `gardenplots` (`plot_id`),
  CONSTRAINT `chk_water_litres` CHECK ((`litres` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `waterusage`
--

LOCK TABLES `waterusage` WRITE;
/*!40000 ALTER TABLE `waterusage` DISABLE KEYS */;
/*!40000 ALTER TABLE `waterusage` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'smart_community_garden'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-17 15:58:38
