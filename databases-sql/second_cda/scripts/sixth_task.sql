-- ============================================
-- АУДИТОРНОЕ ЗАНЯТИЕ 6
-- Добавление записей (INSERT)
-- ============================================

-- ============================================
-- Задание 1. Создать БД productsdb и таблицу Product
-- ============================================
USE master;
GO

IF DB_ID('productsdb') IS NULL
    CREATE DATABASE productsdb
    ON
    (
        NAME = productsdb,
        FILENAME = 'D:\Important\Labs\DMandDMS_labs\second_cda\productsdb.mdf'
    )
    LOG ON
    (
        NAME = productsdb_log,
        FILENAME = 'D:\Important\Labs\DMandDMS_labs\second_cda\productsdb.ldf'
    );
GO

USE productsdb;
GO

IF OBJECT_ID('dbo.Product','U') IS NOT NULL
    DROP TABLE dbo.Product;
GO

CREATE TABLE Product
(
    Id INT IDENTITY PRIMARY KEY,
    PName NVARCHAR(30) NOT NULL,
    Proizvod NVARCHAR(20) NOT NULL,
    ProductCount INT DEFAULT 0,
    Price MONEY NOT NULL
);
GO

INSERT INTO Product VALUES ('iPhone 7', 'Apple', 5, 5100);
GO

SELECT * FROM Product;
GO

-- ============================================
-- Задание 2. INSERT с указанием столбцов
-- ============================================
INSERT INTO Product (PName, Price, Proizvod)
VALUES ('iPhone 8', 6100, 'Apple');
GO

SELECT * FROM Product;
GO

-- ============================================
-- Задание 3. INSERT нескольких строк
-- ============================================
INSERT INTO Product VALUES 
('iPhone 6', 'Apple', 3, 36000),
('Galaxy S8', 'Samsung', 2, 46000),
('Galaxy S8 Plus', 'Samsung', 1, 56000);
GO

SELECT * FROM Product;
GO

-- ============================================
-- Задание 4. INSERT с DEFAULT
-- ============================================
INSERT INTO Product (PName, Proizvod, ProductCount, Price) 
VALUES ('Mi6', 'Xiaomi', DEFAULT, 28000);
GO

SELECT * FROM Product;
GO