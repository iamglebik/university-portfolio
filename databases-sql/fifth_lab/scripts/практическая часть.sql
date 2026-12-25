

-- 1. Представление: страны с населением < 5 млн и площадью > 100 тыс.

USE Ucheb_11_Sinyakov;
GO

CREATE VIEW PR1
AS
SELECT
     Nazvanie
    ,Stolica
    ,PL
    ,KolNas
    ,Kontinent
FROM Tabl_Kontinent$
WHERE KolNas < 5000000
  AND PL > 100000;
GO

SELECT
     Nazvanie
    ,Stolica
    ,PL
    ,KolNas
    ,Kontinent
FROM PR1;
GO


-- 2. Представление: по континентам суммарная площадь и суммарное население

CREATE VIEW PR2
(
     Kontinent
    ,PL
    ,KolNas
)
AS
SELECT
     Kontinent
    ,SUM(PL)
    ,SUM(KolNas)
FROM Tabl_Kontinent$
GROUP BY Kontinent;
GO

SELECT
     Kontinent
    ,PL
    ,KolNas
FROM PR2;
GO


-- 3. Представление: фамилия, должность, звание, степень,
--    место работы (кафедра), зарплата преподавателей

USE vuz;
GO

CREATE VIEW PR3
(
     Фамилия
    ,Должность
    ,Звание
    ,Степень
    ,Кафедра
    ,Зарплата
)
AS
SELECT
     FIO
    ,Dolgn
    ,Zvanie
    ,Stepen
    ,NKaf
    ,Zarplata
FROM Sotrudnik C
    INNER JOIN Prepodavatel P ON C.TabNom = P.TabNom_Pr
    INNER JOIN Kafedra K    ON C.ShifrKaf_Sotr = K.ShifrKaf;
GO

SELECT
     Фамилия
    ,Должность
    ,Звание
    ,Степень
    ,Кафедра
    ,Зарплата
FROM PR3;
GO


-- 4. Табличная переменная: номер недели, дата начала, дата конца
--    (для текущего года)

DECLARE @PR4 TABLE
(
     [Номер недели] INT
    ,[Дата начала]  DATE
    ,[Дата конца]   DATE
);

DECLARE @T AS DATE, @N INT = 1;

SET @T = CAST(YEAR(GETDATE()) AS CHAR(4)) + '0101';

-- сдвигаем на начало недели (понедельник)
WHILE DATEPART(WEEKDAY, @T) > 1
    SET @T = DATEADD(DAY, -1, @T);

WHILE YEAR(@T) < YEAR(DATEADD(YEAR, 1, GETDATE()))
BEGIN
    INSERT INTO @PR4
    VALUES (@N, @T, DATEADD(DAY, 6, @T));

    SET @T = DATEADD(DAY, 7, @T);
    SET @N = @N + 1;
END

SELECT
     [Номер недели]
    ,[Дата начала]
    ,[Дата конца]
FROM @PR4;
GO


-- 5. Табличная переменная: страны, площадь которых в 1000 раз
--    меньше средней площади стран в мире

USE Ucheb_11_Sinyakov;
GO

DECLARE @PR5 TABLE
(
     Название   VARCHAR(50)
    ,Столица    VARCHAR(50)
    ,Площадь    FLOAT
    ,Население  BIGINT
    ,Континент  VARCHAR(50)
);

INSERT INTO @PR5
SELECT
     Nazvanie
    ,Stolica
    ,PL
    ,KolNas
    ,Kontinent
FROM Tabl_Kontinent$
WHERE CAST(PL AS FLOAT) * 1000 < (SELECT AVG(PL) FROM Tabl_Kontinent$);

SELECT
     Название
    ,Столица
    ,Площадь
    ,Население
    ,Континент
FROM @PR5;
GO


-- 6. Локальная временная таблица: месяц, кол-во экзаменов,
--    кол-во студентов

USE vuz;
GO

SELECT
     DATENAME(MONTH, data)        AS [Название месяца]
    ,COUNT(DISTINCT Kod)          AS [Количество экзаменов]
    ,COUNT(DISTINCT ReGNom)       AS [Количество студентов]
INTO #PR6
FROM Ozenka
GROUP BY DATENAME(MONTH, data);
GO

SELECT * FROM #PR6;
GO


-- 7. Глобальная временная таблица: название страны и плотность
--    населения
USE Ucheb_11_Sinyakov;
GO

CREATE TABLE ##PR7
(
     Название  VARCHAR(50)
    ,Плотность FLOAT
);

INSERT INTO ##PR7 (Название, Плотность)
SELECT
     Nazvanie
    ,ROUND(KolNas / PL, 0) AS Плотность
FROM Tabl_Kontinent$;

SELECT * FROM ##PR7;
GO


-- 8. CTE: сотрудники, чья зарплата меньше средней по кафедре

USE vuz;
GO

;WITH СЗК AS
(
    SELECT
         K.NKaf AS Кафедра
        ,K.ShifrKaf
        ,AVG(C.Zarplata) AS [Средняя зарплата по кафедре]
    FROM Sotrudnik C
        INNER JOIN Kafedra K ON C.ShifrKaf_Sotr = K.ShifrKaf
    GROUP BY K.NKaf, K.ShifrKaf
)
SELECT
     C.FIO
    ,C.Zarplata
    ,З.Кафедра
    ,З.[Средняя зарплата по кафедре]
FROM Sotrudnik C
    INNER JOIN СЗК З ON C.ShifrKaf_Sotr = З.ShifrKaf
WHERE C.Zarplata < З.[Средняя зарплата по кафедре];
GO