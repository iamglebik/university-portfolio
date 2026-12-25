-- ============================================
-- АУДИТОРНОЕ ЗАНЯТИЕ 2
-- Создание, удаление и изменение БД
-- ============================================

-- ============================================
-- Задание 1. Создать TestDatabas с 5 параметрами
-- ============================================
USE master;
GO

CREATE DATABASE TestDatabas
ON
(
    NAME = TestDatabas_data,
    FILENAME = 'C:\BD\test.mdf',
    SIZE = 10MB,
    MAXSIZE = 100MB,
    FILEGROWTH = 5MB
)
LOG ON
(
    NAME = TestDatabas_log,
    FILENAME = 'C:\BD\test.ldf',
    SIZE = 5MB,
    MAXSIZE = 100MB,
    FILEGROWTH = 5%
);
GO

-- ============================================
-- Задание 2. Создать TestDatabas1 с минимальными параметрами
-- ============================================
CREATE DATABASE TestDatabas1
ON
(
    NAME = TestDatabas1_data,
    FILENAME = 'C:\BD\test1.mdf'
)
LOG ON
(
    NAME = TestDatabas1_log,
    FILENAME = 'C:\BD\test1.ldf'
);
GO

-- ============================================
-- Задание 3. Создать Ucheb_4 через USE master
-- ============================================
USE master;
GO

IF DB_ID('Ucheb_4') IS NULL
    CREATE DATABASE Ucheb_4;
GO

SELECT name FROM sys.databases WHERE name = 'Ucheb_4';
GO

-- ============================================
-- Задание 4. Удалить Ucheb_4
-- ============================================
USE master;
GO

IF DB_ID('Ucheb_4') IS NOT NULL
    DROP DATABASE Ucheb_4;
GO

-- ============================================
-- Задание 4.2. Создать заново и отсоединить
-- ============================================
IF DB_ID('Ucheb_4') IS NULL
    CREATE DATABASE Ucheb_4;
GO

EXEC sp_detach_db Ucheb_4;
GO

-- ============================================
-- Задание 5. Присоединить Ucheb_4 обратно
-- ============================================
CREATE DATABASE Ucheb_4
ON PRIMARY (FILENAME = 'C:\Program Files\Microsoft SQL Server\MSSQL16.MSSQLSERVER\MSSQL\DATA\Ucheb_4.mdf')
FOR ATTACH;
GO

-- ============================================
-- Задание 6. Отобразить сведения о БД
-- ============================================
EXEC sp_helpdb Ucheb_4;
GO

EXEC sp_helpdb;
GO

-- ============================================
-- Задание 7. Переименовать Ucheb_4 в Ucheb_5
-- ============================================
USE master;
GO

EXEC sp_renamedb 'Ucheb_4', 'Ucheb_5';
GO

SELECT name FROM sys.databases WHERE name = 'Ucheb_5';
GO

-- ============================================
-- Задание 8. ALTER DATABASE
-- ============================================
-- Добавить файл
ALTER DATABASE Ucheb_5
ADD FILE
(
    NAME = Ucheb_5_data2,
    FILENAME = 'C:\Program Files\Microsoft SQL Server\MSSQL16.MSSQLSERVER\MSSQL\DATA\Ucheb_5_data2.ndf',
    SIZE = 5MB,
    MAXSIZE = 50MB,
    FILEGROWTH = 5MB
);
GO

-- Изменить размер основного файла (имя Ucheb_4!)
ALTER DATABASE Ucheb_5
MODIFY FILE
(
    NAME = Ucheb_4,
    SIZE = 20MB
);
GO

-- Удалить добавленный файл (если возможно)
ALTER DATABASE Ucheb_5
REMOVE FILE Ucheb_5_data2;
GO

-- ============================================
-- Задание 9. Сжатие БД
-- ============================================
DBCC SHRINKDATABASE (Ucheb_5);
GO

USE Ucheb_5;
GO

DBCC SHRINKFILE (Ucheb_4);
GO

DBCC SHRINKFILE (Ucheb_4_log);
GO

SELECT name, size FROM sys.database_files;
GO