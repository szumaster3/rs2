CREATE DATABASE IF NOT EXISTS `global`;

USE `global`;

SET SQL_MODE = 'NO_AUTO_VALUE_ON_ZERO';
START TRANSACTION;
SET time_zone = '+00:00';

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

CREATE TABLE `members` (
  `UID` int(11) UNSIGNED NOT NULL,
  `email` varchar(50) NOT NULL DEFAULT '',
  `username` varchar(15) DEFAULT NULL,
  `password` varchar(100) DEFAULT NULL,
  `salt` varchar(35) DEFAULT NULL,
  `rights` int(1) NOT NULL DEFAULT 0,
  `email_activated` int(1) NOT NULL DEFAULT 0,
  `lastActive` timestamp NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `donatorType` int(2) NOT NULL DEFAULT -1,
  `donationTotal` double(10,2) NOT NULL DEFAULT 0.00,
  `credits` int(5) NOT NULL DEFAULT 0,
  `icon` int(2) NOT NULL DEFAULT 0,
  `perks` varchar(500) NOT NULL DEFAULT '',
  `ip` longtext DEFAULT NULL,
  `mac` longtext DEFAULT NULL,
  `serial` longtext DEFAULT NULL,
  `computerName` varchar(2000) NOT NULL DEFAULT '',
  `monthlyVotes` int(11) NOT NULL DEFAULT 0,
  `netWorth` bigint(200) NOT NULL DEFAULT 0,
  `forumUID` int(11) NOT NULL DEFAULT -1,
  `ironManMode` varchar(15) NOT NULL DEFAULT 'NONE',
  `bank` longtext DEFAULT NULL,
  `inventory` longtext DEFAULT NULL,
  `equipment` longtext DEFAULT NULL,
  `ge` longtext DEFAULT NULL,
  `muteTime` bigint(20) NOT NULL DEFAULT -1,
  `banTime` bigint(20) NOT NULL DEFAULT -1,
  `profileImage` varchar(300) DEFAULT NULL,
  `contacts` longtext DEFAULT NULL,
  `blocked` longtext DEFAULT NULL,
  `clanName` varchar(15) NOT NULL DEFAULT '',
  `currentClan` varchar(15) DEFAULT NULL,
  `clanReqs` varchar(10) NOT NULL DEFAULT '1,0,8,9',
  `disconnectTime` bigint(20) NOT NULL DEFAULT 0,
  `lastWorld` int(3) NOT NULL DEFAULT -1,
  `chatSettings` varchar(10) NOT NULL DEFAULT '0,0,0',
  `timePlayed` bigint(20) DEFAULT 0,
  `lastLogin` bigint(20) NOT NULL DEFAULT 0,
  `lastGameIp` varchar(15) DEFAULT '',
  `countryCode` int(11) NOT NULL DEFAULT 0,
  `birthday` date DEFAULT NULL,
  `online` tinyint(1) NOT NULL DEFAULT 0,
  `signature` longtext DEFAULT NULL,
  `joined_date` timestamp NULL DEFAULT NULL,
  `posts` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

CREATE TABLE `worlds` (
  `world` int(2) UNSIGNED NOT NULL,
  `ip` varchar(20) NOT NULL DEFAULT '127.0.0.1',
  `players` int(5) NOT NULL DEFAULT 0,
  `country` int(1) NOT NULL DEFAULT 0,
  `member` int(11) NOT NULL,
  `revision` int(3) NOT NULL DEFAULT 578,
  `lastResponse` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

INSERT INTO `worlds` (`world`, `ip`, `players`, `country`, `member`, `revision`, `lastResponse`) VALUES
(1, '127.0.0.1', 0, 22, 1, 578, CURRENT_TIMESTAMP);

ALTER TABLE `members`
  ADD PRIMARY KEY (`UID`);

ALTER TABLE `worlds`
  ADD PRIMARY KEY (`world`);

ALTER TABLE `members`
  MODIFY `UID` int(11) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
