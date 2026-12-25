-- ============================================
-- АУДИТОРНОЕ ЗАНЯТИЕ 1
-- Основные понятия T-SQL. Конструктор таблиц SSMS
-- ============================================

-- ============================================
-- Задание 1. Создать БД TestDB_Lab1
-- ============================================
CREATE DATABASE TestDB_Lab1;
GO

USE TestDB_Lab1;
GO

-- ============================================
-- Задание 2. Создать таблицу Klient
-- ============================================
CREATE TABLE Klient
(
    Id INT PRIMARY KEY,
    Age INT,
    NName NVARCHAR(20),
    Fio NVARCHAR(20),
    Email VARCHAR(30),
    Phone VARCHAR(20),
    Adress NVARCHAR(50)
);
GO

-- ============================================
-- Задание 3. Создать таблицу Klient_ID с IDENTITY
-- ============================================
CREATE TABLE Klient_ID
(
    Id INT IDENTITY(1,1) PRIMARY KEY,
    Fio NVARCHAR(50) NOT NULL,
    Age INT NULL
);
GO

-- ============================================
-- Проверка
-- ============================================
SELECT name AS Таблица FROM sys.tables ORDER BY name;
GO