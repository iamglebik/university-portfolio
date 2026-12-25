
-- 1. Представление: африканские страны с населением > 10 млн
--    и площадью > 500 тыс. кв. км

USE Ucheb_11_Sinyakov;
GO

CREATE VIEW SA1
AS
SELECT
     Nazvanie
    ,Stolica
    ,PL
    ,KolNas
    ,Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = 'Африка'
  AND KolNas > 10000000
  AND PL > 500000;
GO

SELECT * FROM SA1;
GO


-- 2. Представление: по континентам средняя площадь, средняя
--    плотность населения

CREATE VIEW SA2
AS
SELECT
     Kontinent
    ,AVG(PL)                              AS [Средняя площадь]
    ,AVG(CAST(KolNas AS FLOAT) / PL)      AS [Средняя плотность населения]
FROM Tabl_Kontinent$
GROUP BY Kontinent;
GO

SELECT * FROM SA2;
GO


-- 3. Представление: фамилия преподавателя, должность, звание,
--    степень, место работы, количество экзаменов

USE vuz;
GO

CREATE VIEW SA3
AS
SELECT
     S.FIO          AS Фамилия
    ,S.Dolgn        AS Должность
    ,P.Zvanie       AS Звание
    ,P.Stepen       AS Степень
    ,K.NKaf         AS [Место работы]
    ,COUNT(O.Kod)   AS [Количество экзаменов]
FROM Sotrudnik S
    INNER JOIN Prepodavatel P ON S.TabNom = P.TabNom_Pr
    INNER JOIN Kafedra K      ON S.ShifrKaf_Sotr = K.ShifrKaf
    LEFT JOIN Ozenka O        ON S.TabNom = O.Tab_Nom
GROUP BY S.FIO, S.Dolgn, P.Zvanie, P.Stepen, K.NKaf;
GO

SELECT * FROM SA3;
GO


-- 4. Табличная переменная: номер месяца, название месяца,
--    количество дней (для текущего года)

DECLARE @SA4 TABLE
(
     [Номер месяца]   INT
    ,[Название месяца] NVARCHAR(20)
    ,[Количество дней] INT
);

DECLARE @M INT = 1;
DECLARE @Y INT = YEAR(GETDATE());

WHILE @M <= 12
BEGIN
    INSERT INTO @SA4
    VALUES
    (
         @M
        ,DATENAME(MONTH, DATEFROMPARTS(@Y, @M, 1))
        ,DAY(EOMONTH(DATEFROMPARTS(@Y, @M, 1)))
    );

    SET @M = @M + 1;
END

SELECT * FROM @SA4;
GO


-- 5. Табличная переменная: страны, площадь которых в 100 раз
--    меньше средней площади стран на их континенте

USE Ucheb_11_Sinyakov;
GO

DECLARE @SA5 TABLE
(
     Название   VARCHAR(50)
    ,Столица    VARCHAR(50)
    ,Площадь    FLOAT
    ,Население  BIGINT
    ,Континент  VARCHAR(50)
);

INSERT INTO @SA5
SELECT
     T.Nazvanie
    ,T.Stolica
    ,T.PL
    ,T.KolNas
    ,T.Kontinent
FROM Tabl_Kontinent$ T
WHERE T.PL * 100 <
(
    SELECT AVG(T2.PL)
    FROM Tabl_Kontinent$ T2
    WHERE T2.Kontinent = T.Kontinent
);

SELECT * FROM @SA5;
GO


-- 6. Локальная временная таблица: номер недели, количество
--    экзаменов, количество студентов

USE vuz;
GO

SELECT
     DATEPART(WEEK, data)    AS [Номер недели]
    ,COUNT(DISTINCT Kod)     AS [Количество экзаменов]
    ,COUNT(DISTINCT ReGNom)  AS [Количество студентов]
INTO #SA6
FROM Ozenka
GROUP BY DATEPART(WEEK, data);
GO

SELECT * FROM #SA6;
GO


-- 7. Глобальная временная таблица: континент, наибольшая и
--    наименьшая площадь стран на нём

USE Ucheb_11_Sinyakov;
GO

CREATE TABLE ##SA7
(
     Континент        VARCHAR(50)
    ,[Наибольшая площадь] FLOAT
    ,[Наименьшая площадь] FLOAT
);

INSERT INTO ##SA7
SELECT
     Kontinent
    ,MAX(PL)
    ,MIN(PL)
FROM Tabl_Kontinent$
GROUP BY Kontinent;

SELECT * FROM ##SA7;
GO


-- 8. CTE: сотрудники, чья зарплата меньше средней по факультету
--    (факультет берём через Kafedra.AbFak_Kaf -> условно)

USE vuz;
GO

;WITH СЗФ AS
(
    SELECT
         K.AbFak_Kaf AS Факультет
        ,AVG(S.Zarplata) AS [Средняя зарплата по факультету]
    FROM Sotrudnik S
        INNER JOIN Kafedra K ON S.ShifrKaf_Sotr = K.ShifrKaf
    GROUP BY K.AbFak_Kaf
)
SELECT
     S.FIO          AS Фамилия
    ,S.Zarplata     AS Зарплата
    ,Ф.Факультет
    ,Ф.[Средняя зарплата по факультету]
FROM Sotrudnik S
    INNER JOIN Kafedra K ON S.ShifrKaf_Sotr = K.ShifrKaf
    INNER JOIN СЗФ Ф     ON K.AbFak_Kaf = Ф.Факультет
WHERE S.Zarplata < Ф.[Средняя зарплата по факультету];
GO


-- 9. Удаление всех созданных представлений

USE Ucheb_11_Sinyakov;
GO

DROP VIEW IF EXISTS SA1;
DROP VIEW IF EXISTS SA2;
GO

USE vuz;
GO

DROP VIEW IF EXISTS SA3;
DROP VIEW IF EXISTS PR1;
DROP VIEW IF EXISTS PR2;
DROP VIEW IF EXISTS PR3;
GO