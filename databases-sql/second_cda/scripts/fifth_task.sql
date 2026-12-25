-- ============================================
-- АУДИТОРНОЕ ЗАНЯТИЕ 5
-- Обеспечение целостности данных
-- ============================================

USE TestBD1;
GO

-- ============================================
-- Задание 2.1. DEFAULT + CHECK
-- ============================================
IF OBJECT_ID('dbo.TestTable1','U') IS NOT NULL
    DROP TABLE dbo.TestTable1;
GO

CREATE TABLE TestTable1
(
    iID INT DEFAULT 1,
    CONSTRAINT check_iID CHECK (iID IS NOT NULL)
);
GO

INSERT INTO TestTable1 VALUES (10);
GO

SELECT * FROM TestTable1;
GO

-- ============================================
-- Задание 2.2. Проверка CHECK при UPDATE
-- ============================================
UPDATE TestTable1
SET iID = NULL;
GO

-- ============================================
-- Задание 2.3. CHECK для даты рождения
-- ============================================
IF OBJECT_ID('dbo.TestTable2','U') IS NOT NULL
    DROP TABLE dbo.TestTable2;
GO

CREATE TABLE TestTable2
(
    id INT DEFAULT 1 NOT NULL,
    vcName VARCHAR(50) NOT NULL,
    dBirthDate DATETIME,
    CONSTRAINT CK_birthdate 
        CHECK (dBirthDate > '01-01-1900' AND dBirthDate < GETDATE())
);
GO

INSERT INTO TestTable2 (vcName, dBirthDate) VALUES ('Иванов', '1990-05-15');
GO

INSERT INTO TestTable2 (vcName, dBirthDate) VALUES ('Петров', '1850-01-01');
GO

-- ============================================
-- Задание 2.4. CHECK для двух дат
-- ============================================
IF OBJECT_ID('dbo.TestTable4','U') IS NOT NULL
    DROP TABLE dbo.TestTable4;
GO

CREATE TABLE TestTable4
(
    id INT DEFAULT 1 NOT NULL,
    vcName VARCHAR(50) NOT NULL,
    dBirthDate DATETIME,
    dDocDate DATETIME,
    CONSTRAINT CK_birthdate 
        CHECK (dDocDate > dBirthDate AND dBirthDate < GETDATE())
);
GO

INSERT INTO TestTable4 (vcName, dBirthDate, dDocDate) 
VALUES ('Иванов', '1990-05-15', '2010-06-20');
GO

INSERT INTO TestTable4 (vcName, dBirthDate, dDocDate) 
VALUES ('Петров', '1990-05-15', '1985-01-01');
GO

-- ============================================
-- Задание 2.5. UNIQUE + CHECK
-- ============================================
IF OBJECT_ID('dbo.TestTable5','U') IS NOT NULL
    DROP TABLE dbo.TestTable5;
GO

CREATE TABLE TestTable5
(
    iID INT DEFAULT 1,
    CONSTRAINT check_iID2 CHECK (iID IS NOT NULL),
    CONSTRAINT u_iID UNIQUE NONCLUSTERED (iID)
);
GO