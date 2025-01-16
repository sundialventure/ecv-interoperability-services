CREATE DATABASE ecv_instantpymt;

CREATE TABLE `account` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
  `account_no` varchar(255) DEFAULT NULL,
  `customerId` varchar(255) DEFAULT NULL,
  `accttype` varchar(20) DEFAULT NULL,
  `current_balance` decimal(20,2) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL COMMENT 'Create Time',
  `acct_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `customer` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
  `fname` varchar(255) DEFAULT NULL,
  `lname` varchar(255) DEFAULT NULL,
  `mname` varchar(255) DEFAULT NULL,
  `phonenum` varchar(20) DEFAULT NULL,
  `customerId` varchar(255) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL COMMENT 'Create Time',
  `name` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `dfsps` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'Primary Key',
  `dfsp_id` varchar(20) DEFAULT NULL COMMENT 'SENDING OR RECEVING',
  `dfsp_name` varchar(20) DEFAULT NULL,
  `create_time` datetime DEFAULT NULL COMMENT 'Create Time',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `ecv_api_users` (
  `ID` int NOT NULL AUTO_INCREMENT,
  `USER_NAME` varchar(200) NOT NULL,
  `SALT` varchar(200) DEFAULT (uuid()),
  `ENC_PASS` longtext NOT NULL,
  `STATUS` int DEFAULT '0',
  `LAST_ACCESS` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`ID`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;