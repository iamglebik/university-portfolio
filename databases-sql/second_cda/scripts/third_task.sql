-- ============================================
-- АУДИТОРНОЕ ЗАНЯТИЕ 3
-- Создание таблиц и обеспечение целостности данных
-- ============================================

-- ============================================
-- Задание 1. Создать БД TestBD1
-- ============================================
CREATE DATABASE TestBD1;
GO

USE TestBD1;
GO

-- ============================================
-- Задание 2. Таблица Klient (без ограничений)
-- ============================================
CREATE TABLE Klient
(
    Id INT,
    Age INT,
    NName NVARCHAR(20),
    Fio NVARCHAR(20),
    Email VARCHAR(30),
    Phone VARCHAR(20)
);
GO

-- ============================================
-- Задание 3. PRIMARY KEY на уровне столбца
-- ============================================
CREATE TABLE Klient_PR_K1
(
    Id INT PRIMARY KEY,
    Age INT,
    NName NVARCHAR(20),
    Fio NVARCHAR(20),
    Email VARCHAR(30),
    Phone VARCHAR(20)
);
GO

-- ============================================
-- Задание 4. PRIMARY KEY на уровне таблицы
-- ============================================
CREATE TABLE Klient_PR_K_T
(
    Id INT,
    Age INT,
    NName NVARCHAR(20),
    Fio NVARCHAR(20),
    Email VARCHAR(30),
    Phone VARCHAR(20),
    PRIMARY KEY (Id)
);
GO

-- ============================================
-- Задание 5. Составной PRIMARY KEY
-- ============================================
CREATE TABLE Zakaz_L
(
    Id INT,
    KlientId INT,
    CreatedA DATE,
    PRIMARY KEY (Id, KlientId)
);
GO

-- ============================================
-- Задание 6. IDENTITY
-- ============================================
CREATE TABLE Klient_PR_K_ID
(
    Id INT PRIMARY KEY IDENTITY,
    Age INT,
    NName NVARCHAR(20),
    Fio NVARCHAR(20),
    Email VARCHAR(30),
    Phone VARCHAR(20)
);
GO

-- ============================================
-- Задание 7. UNIQUE на уровне столбцов
-- ============================================
CREATE TABLE Klient_PR_K_ID_UN
(
    Id INT PRIMARY KEY IDENTITY,
    Age INT,
    NName NVARCHAR(20),
    Fio NVARCHAR(20),
    Email NVARCHAR(30) UNIQUE,
    Phone NVARCHAR(20) UNIQUE
);
GO

-- ============================================
-- Задание 8. UNIQUE на уровне таблицы
-- ============================================
CREATE TABLE Klient_PR_K_ID_UN1
(
    Id INT PRIMARY KEY IDENTITY,
    Age INT,
    NName NVARCHAR(20),
    Fio NVARCHAR(20),
    Email NVARCHAR(30),
    Phone NVARCHAR(20),
    UNIQUE (Email, Phone)
);
GO

-- ============================================
-- Задание 9. DEFAULT
-- ============================================
CREATE TABLE Klient_PR_K_ID_UN_Def
(
    Id INT PRIMARY KEY IDENTITY,
    Age INT DEFAULT 18,
    NName NVARCHAR(20) NOT NULL,
    Fio NVARCHAR(20) NOT NULL,
    Email VARCHAR(30) UNIQUE,
    Phone VARCHAR(20) UNIQUE
);
GO

-- ============================================
-- Задание 10. CHECK на уровне таблицы
-- ============================================
CREATE TABLE Klient_PR_K_ID_UN_Def_CH
(
    Id INT PRIMARY KEY IDENTITY,
    Age INT DEFAULT 18,
    NName NVARCHAR(20) NOT NULL,
    Fio NVARCHAR(20) NOT NULL,
    Email VARCHAR(30) UNIQUE,
    Phone VARCHAR(20) UNIQUE,
    CHECK (Age > 0 AND Age < 100 AND Email <> '' AND Phone <> '')
);
GO

-- ============================================
-- Задание 11. Именованные ограничения (уровень столбца)
-- ============================================
CREATE TABLE Klient_im_ogr
(
    Id INT CONSTRAINT PK_Klient_Id PRIMARY KEY IDENTITY,
    Age INT CONSTRAINT DF_Klient_Age DEFAULT 18,
    CONSTRAINT CK_Klient_Age CHECK (Age > 0 AND Age < 100),
    NName NVARCHAR(20) NOT NULL,
    Fio NVARCHAR(20) NOT NULL,
    Email VARCHAR(30) CONSTRAINT UQ_Klient_Email UNIQUE,
    Phone VARCHAR(20) CONSTRAINT UQ_Klient_Phone UNIQUE
);
GO

-- ============================================
-- Задание 12. Именованные ограничения (уровень таблицы)
-- ============================================
CREATE TABLE Klient_im_ogr1
(
    Id INT IDENTITY,
    Age INT CONSTRAINT DF_Klient_Age1 DEFAULT 18,
    NName NVARCHAR(20) NOT NULL,
    Fio NVARCHAR(20) NOT NULL,
    Email VARCHAR(30),
    Phone VARCHAR(20),
    CONSTRAINT CK_Klient_Age1 CHECK (Age > 0 AND Age < 100),
    CONSTRAINT PK_Klient_Id1 PRIMARY KEY (Id),
    CONSTRAINT UQ_Klient_Email1 UNIQUE (Email),
    CONSTRAINT UQ_Klient_Phone1 UNIQUE (Phone)
);
GO

-- ============================================
-- Задание 13. FOREIGN KEY на уровне столбца
-- ============================================
CREATE TABLE Klient_VKK
(
    Id INT PRIMARY KEY IDENTITY,
    Age INT DEFAULT 18,
    NName NVARCHAR(20) NOT NULL,
    Fio NVARCHAR(20) NOT NULL,
    Email VARCHAR(30) UNIQUE,
    Phone VARCHAR(20) UNIQUE
);
GO

CREATE TABLE Zakaz_VKK
(
    Id INT PRIMARY KEY IDENTITY,
    KlientId INT REFERENCES Klient_VKK(Id),
    CreatedA DATE
);
GO

-- ============================================
-- Задание 14. FOREIGN KEY на уровне таблицы
-- ============================================
CREATE TABLE Zakaz_VKK2
(
    Id INT PRIMARY KEY IDENTITY,
    KlientId INT,
    CreatedA DATE,
    FOREIGN KEY (KlientId) REFERENCES Klient_VKK(Id)
);
GO

-- ============================================
-- Задание 15. FOREIGN KEY с именем и CASCADE
-- ============================================
CREATE TABLE Zakaz_VKK3
(
    Id INT PRIMARY KEY IDENTITY,
    KlientId INT,
    CreatedA DATE,
    CONSTRAINT FK_Zakaz_Klient FOREIGN KEY (KlientId) 
        REFERENCES Klient_VKK(Id)
        ON DELETE CASCADE
);
GO

-- ============================================
-- Задание 16. Проверка FK
-- ============================================
SELECT 
    fk.name AS FK_Name,
    OBJECT_NAME(fk.parent_object_id) AS Child_Table,
    COL_NAME(fkc.parent_object_id, fkc.parent_column_id) AS Child_Column,
    OBJECT_NAME(fk.referenced_object_id) AS Parent_Table,
    COL_NAME(fkc.referenced_object_id, fkc.referenced_column_id) AS Parent_Column,
    fk.delete_referential_action_desc AS On_Delete
FROM sys.foreign_keys fk
JOIN sys.foreign_key_columns fkc ON fk.object_id = fkc.constraint_object_id
WHERE OBJECT_NAME(fk.parent_object_id) LIKE '%VKK%'
ORDER BY Child_Table;
GO