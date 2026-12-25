USE Ucheb_11_Sinyakov
GO

--Напишите хранимую процедуру, которая выводит данные всех стран
GO
CREATE PROC PROC_AllCountries
AS
BEGIN
    SELECT *
    FROM
        Tabl_Kontinent$
END
GO

--вызов процедуры
EXEC PROC_AllCountries
GO

--Напишите хранимую процедуру, которая принимает число,
--и возвращает количество цифр в нем через параметр OUTPUT
GO
CREATE PROC PROC_CountDigits
    @Число AS BIGINT,
    @Количество AS INT OUTPUT
AS
BEGIN
    SET @Количество = LEN(ABS(@Число))
    IF @Количество = 0 SET @Количество = 1
END
GO

--вызов процедуры
DECLARE @N AS BIGINT
DECLARE @C AS INT
SET @N = -123456
EXECUTE PROC_CountDigits @N, @C OUTPUT
SELECT
    @N AS [Число]
    ,@C AS [Количество цифр]
GO

--Напишите хранимую процедуру, которая создает таблицу «TestTabl»,
--заполняет ее странами, названия которых начинаются
--с первой буквой вашей фамилии
GO
CREATE PROC PROC_CreateTestTabl
    @Буква AS CHAR(1) = 'С'
AS
BEGIN
    IF OBJECT_ID('dbo.TestTabl', 'U') IS NOT NULL
        DROP TABLE dbo.TestTabl

    CREATE TABLE dbo.TestTabl
    (
        Nazvanie  VARCHAR(100),
        Stolica   VARCHAR(100),
        PL        FLOAT,
        KolNas    INT,
        Kontinent VARCHAR(50)
    )

    INSERT INTO dbo.TestTabl (Nazvanie, Stolica, PL, KolNas, Kontinent)
    SELECT
        Nazvanie, Stolica, PL, KolNas, Kontinent
    FROM
        Tabl_Kontinent$
    WHERE
        Nazvanie LIKE @Буква + '%'

    SELECT * FROM dbo.TestTabl
END
GO

--вызов процедуры
EXEC PROC_CreateTestTabl 'С'
GO

--Напишите функцию для возврата списка стран с площадью меньше заданного числа и вызовите ее.
GO
CREATE FUNCTION Fun_AreaLessThan
(
    @MaxArea AS FLOAT
)
RETURNS TABLE
AS
RETURN (
    SELECT
         Nazvanie
         ,Stolica
         ,PL
         ,KolNas
         ,Kontinent
    FROM
        Tabl_Kontinent$
    WHERE
        PL < @MaxArea
)
GO

--вызов функции
SELECT *
FROM dbo.Fun_AreaLessThan(100000)
GO

--Напишите функцию для возврата таблицы с названием страны и плотностью населения, и вызовите ее
GO
CREATE FUNCTION Fun_CountryDensity()
RETURNS TABLE
AS
RETURN (
    SELECT
         Nazvanie
         ,ROUND(CAST(KolNas AS FLOAT) / NULLIF(PL, 0), 2) AS Плотность
    FROM
        Tabl_Kontinent$
)
GO

--вызов функции
SELECT *
FROM dbo.Fun_CountryDensity()
GO