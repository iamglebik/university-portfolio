-- ============================================
-- АУДИТОРНОЕ ЗАНЯТИЕ 4
-- Изменение таблиц. Команда ALTER TABLE
-- ============================================

USE TestDatabas;
GO

-- ============================================
-- Задание 1. Создать Klient_alt
-- ============================================
IF OBJECT_ID('dbo.Klient_alt','U') IS NOT NULL
    DROP TABLE dbo.Klient_alt;
GO

CREATE TABLE Klient_alt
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
-- Задание 2. Добавить столбец Adress
-- ============================================
ALTER TABLE Klient_alt
ADD Adress NVARCHAR(50) NULL;
GO

-- ============================================
-- Задание 3. Удалить столбец Adress
-- ============================================
ALTER TABLE dbo.Klient_alt DROP COLUMN Adress;
GO

-- ============================================
-- Задание 4. Удалить столбец Phone
-- ============================================
ALTER TABLE dbo.Klient_alt DROP COLUMN Phone;
GO

-- ============================================
-- Задание 5. Вернуть столбец Phone
-- ============================================
ALTER TABLE dbo.Klient_alt
ADD Phone VARCHAR(20) NOT NULL DEFAULT '';
GO

-- ============================================
-- Задание 6. Изменить тип NName
-- ============================================
ALTER TABLE dbo.Klient_alt
ALTER COLUMN NName NVARCHAR(200);
GO

-- ============================================
-- Задание 7.1. Добавить CHECK
-- ============================================
ALTER TABLE dbo.Klient_alt WITH NOCHECK 
ADD CHECK (Age > 21);
GO

-- ============================================
-- Задание 7.2. Добавить PRIMARY KEY и FOREIGN KEY
-- ============================================
IF OBJECT_ID('dbo.Zakaz','U') IS NOT NULL
    DROP TABLE dbo.Zakaz;
GO

CREATE TABLE Zakaz
(
    Id INT IDENTITY,
    KlientId INT,
    CreatedA DATE
);
GO

ALTER TABLE dbo.Zakaz 
ADD CONSTRAINT PK_Zakaz_Id PRIMARY KEY (Id);
GO

ALTER TABLE dbo.Zakaz 
ADD CONSTRAINT FK_Zakaz_TO_Klient_Alt
FOREIGN KEY (KlientId) REFERENCES Klient_alt(Id);
GO

-- ============================================
-- Задание 7.5. Удаление ограничений
-- ============================================
EXEC sp_help 'Zakaz';
GO

ALTER TABLE dbo.Zakaz 
DROP CONSTRAINT FK_Zakaz_TO_Klient_Alt;
GO

-- ============================================
-- Задание 8. Переименование
-- ============================================
EXEC sp_rename 'Klient_alt.Fio', 'FI', 'COLUMN';
GO

EXEC sp_rename 'Klient_alt', 'Klient_alt_new';
GO