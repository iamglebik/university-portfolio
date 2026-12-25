--хранимую процедуру для вывода информации о сервере, о базе данных
--и о текущем пользователе, и вызовите ее
GO
CREATE PROC PROC1
AS
BEGIN
    SELECT
         @@Servername AS Сервер,@@Version AS ВерсияСУБД
         ,Db_Name() AS БазаДанных
         ,User AS ПользовательБД
         ,System_User AS СистемныйПользователь
END
GO

--вызов процедуры
EXEC PROC1
GO

--хранимая процедура, которая возвращает количество стран
--содержащих в названии заданную букву,
GO
CREATE PROC PROC2
    @Буква AS CHAR(1),
    @Количество AS INT OUTPUT
AS
BEGIN
    SELECT
        @Количество = COUNT(*)
    FROM
        Tabl_Kontinent$
    WHERE
        CHARINDEX(@Буква, Nazvanie) > 0
END
GO

--вызов процедуры PROC2
DECLARE @K AS INT
DECLARE @Б AS CHAR(1)
SET @Б = 'у'
EXECUTE PROC2 @Б, @K OUTPUT
SELECT
    @K AS [Количество стран]
GO

--Напишите хранимую процедуру для вывода трех стран
--с наименьшей площадью в заданной части света= Европа
GO
CREATE PROC PROC3
    @КОНТ AS VARCHAR(50) = 'Европа'
AS
BEGIN
    SELECT TOP 3
         Nazvanie
         ,Stolica
         ,PL
         ,KolNas
         ,Kontinent
    FROM
        Tabl_Kontinent$
    WHERE
        Kontinent = @КОНТ
    ORDER BY
        PL
END
GO

--вызов процедуры PROC3
EXECUTE PROC3 DEFAULT
GO

--функция для вывода списка стран с площадью в интервале заданных значений
GO
Create Function Fun1
(
    @A1 AS FLOAT,
    @B1 AS FLOAT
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
        PL BETWEEN @A1 AND @B1
)
GO

--вызов функции Fun1
SELECT *
FROM dbo.Fun1(100, 1000)
GO

--Напишите функцию для вывода столицы данной страны, и вызовите ее
GO
CREATE FUNCTION Fun2
(
    @Название AS VARCHAR(100)
)
RETURNS VARCHAR(100)
AS
BEGIN
    DECLARE @Столица AS VARCHAR(100)
    SELECT
        @Столица = Stolica
    FROM
        Tabl_Kontinent$
    WHERE
        Nazvanie = @Название
    RETURN @Столица
END
GO

--вызов функции Fun2
SELECT dbo.Fun2('Белоруссия') AS [Столица]
GO

--Напишите функцию для вычисления плотности населения
GO
CREATE FUNCTION Fun3
(
    @Население AS INT,
    @Площадь AS FLOAT
)
RETURNS FLOAT
AS
BEGIN
    DECLARE @P AS FLOAT
    SET @P = ROUND(CAST(@Население AS FLOAT) / @Площадь, 2)
    RETURN @P
END
GO

--вызов функции Fun3
SELECT
     Nazvanie
     ,Stolica
     ,PL
     ,KolNas
     ,Kontinent
     ,dbo.Fun3(KolNas, PL) AS Плотность
FROM
    Tabl_Kontinent$
GO