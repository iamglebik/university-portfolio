-- 1) Даны числа a и b. Найти и вывести их сумму
DECLARE @a INT, @b INT, @c INT
SET @a = 5
SET @b = 10
SET @c = @a + @b
PRINT @c

-- 2) В таблице Table_uch1 найти разницу между наибольшими баллами
--    среди лицеистов и гимназистов
DECLARE @licey FLOAT, @gimn FLOAT, @diff FLOAT

SET @licey = (SELECT MAX(ball) FROM Table_uch1
              WHERE ush = 'Лицей')

SET @gimn  = (SELECT MAX(ball) FROM Table_uch1
              WHERE ush = 'Гимназия')

SET @diff = ABS(@licey - @gimn)
PRINT @diff

-- 3) Найти разницу между наибольшим и наименьшим баллами
DECLARE @maxp FLOAT, @minp FLOAT, @diff2 FLOAT

SELECT 
    @maxp = MAX(ball),
    @minp = MIN(ball)
FROM Table_uch1

SET @diff2 = @maxp - @minp
PRINT @diff2

-- 4) Дано случайное целое число меньше 1000, вывести его квадрат
DECLARE @a1 INT, @b1 INT
SET @a1 = CAST(RAND() * 1000 AS INT)
SET @b1 = SQUARE(@a1)
PRINT @a1
PRINT @b1

-- 5) Даны 2 случайных целых числа. Найти наибольшее из них
DECLARE @a2 INT = CAST(RAND() * 100 AS INT),
        @b2 INT = CAST(RAND() * 100 AS INT)

IF @a2 > @b2
    PRINT 'a2 = ' + CAST(@a2 AS VARCHAR(3))
ELSE
    PRINT 'b2 = ' + CAST(@b2 AS VARCHAR(3))

-- 6) Дано случайное целое число. Проверить, делится ли оно на 3
DECLARE @a3 INT = CAST(RAND() * 100 AS INT)

IF @a3 % 3 = 0
    PRINT CAST(@a3 AS VARCHAR(3)) + ' делится на 3'
ELSE
    PRINT CAST(@a3 AS VARCHAR(3)) + ' не делится на 3'

-- 7) Дано случайное целое число N (N < 1000).
--    Если оно является степенью числа 5, вывести «Да», иначе «Нет»
DECLARE @a4 INT = CAST(RAND() * 1000 AS INT)

WHILE @a4 % 5 = 0
    SET @a4 = @a4 / 5

IF @a4 = 1
    PRINT 'Да'
ELSE
    PRINT 'Нет'

-- 8) Даны случайные целые числа a и b. Найти НОД
DECLARE @a5 INT = CAST(RAND() * 1000 AS INT),
        @b5 INT = CAST(RAND() * 1000 AS INT)

PRINT 'a5 = ' + CAST(@a5 AS VARCHAR(4))
PRINT 'b5 = ' + CAST(@b5 AS VARCHAR(4))

WHILE @a5 != @b5
BEGIN
    IF @a5 > @b5
        SET @a5 = @a5 - @b5
    ELSE
        SET @b5 = @b5 - @a5
END

PRINT 'НОД = ' + CAST(@a5 AS VARCHAR(4))

-- 9) Даны два целых числа A и B (A < B).
--    Найти сумму всех целых чисел от A до B включительно
DECLARE @a6 INT = 5, @b6 INT = 10, @s INT = 0

WHILE @a6 <= @b6
BEGIN
    SET @s = @s + @a6
    SET @a6 = @a6 + 1
END

PRINT 'Сумма = ' + CAST(@s AS VARCHAR(5))

-- 10) Дано случайное целое число N (N < 100).
--     Найти квадрат числа через сумму нечётных: N^2 = 1 + 3 + ... + (2N-1)
DECLARE @N INT = CAST(RAND() * 100 AS INT)
DECLARE @i INT = 1, @sum_sq INT = 0

WHILE @i <= @N
BEGIN
    SET @sum_sq = @sum_sq + (2 * @i - 1)
    SET @i = @i + 1
END

PRINT 'N = ' + CAST(@N AS VARCHAR(3))
PRINT 'N^2 = ' + CAST(@sum_sq AS VARCHAR(10))

-- 11) Даны случайные целые числа A и B (A < B).
--     Вывести все целые числа от A до B; A — 1 раз, A+1 — 2 раза и т.д.
DECLARE @A7 INT = CAST(RAND() * 5 AS INT), @C7 INT = 1
DECLARE @B7 INT = @A7 + CAST(RAND() * 5 AS INT)

PRINT '@A7 = ' + CAST(@A7 AS CHAR(1)) + ', @B7 = ' + CAST(@B7 AS CHAR(1))

WHILE @A7 <= @B7
BEGIN
    PRINT REPLICATE(CAST(@A7 AS VARCHAR(3)), @C7)
    SET @A7 = @A7 + 1
    SET @C7 = @C7 + 1
END

-- 12) Напечатать те из двузначных чисел, которые делятся на 4,
--     но не делятся на 6
DECLARE @A8 INT = 10

WHILE @A8 < 100
BEGIN
    IF (@A8 % 4 = 0) AND (@A8 % 6 != 0)
        PRINT CAST(@A8 AS VARCHAR(2))
    SET @A8 = @A8 + 1
END

-- 12. Даны два целых числа D (день) и M (месяц), определяющие правильную дату
-- невисокосного года. Вывести значения D и M для даты, следующей за указанной
DECLARE @D INT = 31, @M INT = 12

SET @D = CASE 
    WHEN @M IN (1, 3, 5, 7, 8, 10, 12) AND @D = 31 THEN 1
    WHEN @M IN (4, 6, 9, 11) AND @D = 30 THEN 1
    WHEN @M = 2 AND @D = 29 THEN 1
    ELSE @D + 1
END

SET @M = CASE 
    WHEN @D = 1 AND @M = 12 THEN 1
    WHEN @D = 1 AND @M < 12 THEN @M + 1
    ELSE @M
END

PRINT CAST(@D AS VARCHAR(2)) + '/' + CAST(@M AS VARCHAR(2))

-- 13) Вывести слово «Нижневартовск» на экран столько раз, сколько в нем букв
DECLARE @L INT, @N1 CHAR(13) = 'Нижневартовск'
SET @L = LEN(@N1)
WHILE @L > 0
BEGIN
    PRINT @N1
    SET @L = @L - 1
END
GO


-- 15) Напишите код для вывода на экран с помощью цикла
DECLARE @L2 INT, @M2 INT, @N2 CHAR(13)
SET @N2 = 'Нижневартовск'
SET @L2 = LEN(@N2)
SET @M2 = @L2

WHILE @L2 > 0
BEGIN
    PRINT LEFT(@N2, @L2) + SPACE(2 * (@M2 - @L2)) + RIGHT(REVERSE(@N2), @L2)
    SET @L2 = @L2 - 1
END

SET @L2 = 2
WHILE @L2 <= @M2
BEGIN
    PRINT LEFT(@N2, @L2) + SPACE(2 * (@M2 - @L2)) + RIGHT(REVERSE(@N2), @L2)
    SET @L2 = @L2 + 1
END