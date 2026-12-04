CREATE DATABASE IF NOT EXISTS pharmacy
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE pharmacy;

CREATE TABLE IF NOT EXISTS appuser (
    appuser_pk INT AUTO_INCREMENT PRIMARY KEY,
    userRole VARCHAR(50) NOT NULL,
    name VARCHAR(200) NOT NULL,
    dob VARCHAR(50),
    mobileNumber VARCHAR(20),
    email VARCHAR(200),
    username VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    address VARCHAR(255),
    CONSTRAINT uq_appuser_username UNIQUE (username)
    );

CREATE TABLE IF NOT EXISTS medicine (
                                        medicine_pk INT AUTO_INCREMENT PRIMARY KEY,
                                        uniqueID VARCHAR(100) NOT NULL,
    name VARCHAR(200) NOT NULL,
    companyName VARCHAR(200) NOT NULL,
    quantity BIGINT NOT NULL DEFAULT 0,
    price BIGINT NOT NULL DEFAULT 0,
    expdate VARCHAR(50),
    CONSTRAINT uq_medicine_uniqueID UNIQUE (uniqueID),
    CONSTRAINT chk_medicine_quantity CHECK (quantity >= 0),
    CONSTRAINT chk_medicine_price CHECK (price >= 0)
    );

CREATE TABLE IF NOT EXISTS bill (
                                    bill_pk INT AUTO_INCREMENT PRIMARY KEY,
                                    billId VARCHAR(100) NOT NULL,
    billDate VARCHAR(50) NOT NULL,
    totalPaid BIGINT NOT NULL DEFAULT 0,
    generatedBy VARCHAR(100) NOT NULL,
    paymentMode VARCHAR(50) NOT NULL,
    transactionId VARCHAR(150),
    CONSTRAINT uq_bill_billId UNIQUE (billId)
    );

INSERT INTO appuser (userRole, name, dob, mobileNumber, email, username, password, address)
VALUES (
           'Admin',
           'Administrator',
           '1990-01-01',
           '0000000000',
           'admin@pharmacy.local',
           'Admin',
           'admin',
           'Head Office'
       )
    ON DUPLICATE KEY UPDATE username = username;