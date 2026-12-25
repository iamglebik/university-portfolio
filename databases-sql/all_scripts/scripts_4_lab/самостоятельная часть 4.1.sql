-- 1) Даны числа A и B. Найти и вывести их произведение
DECLARE @A INT = 6, @B INT = 7
DECLARE @prod INT
SET @prod = @A * @B
PRINT 'Произведение = ' + CAST(@prod AS VARCHAR(10))

-- 2) В таблице «Ученики» найти разницу между средними баллами
--    лицеистов и гимназистов
DECLARE @avg_licey FLOAT, @avg_gimn FLOAT, @diff FLOAT

SET @avg_licey = (SELECT AVG(ball) FROM Table_uch1 WHERE ush = 'Лицей')
SET @avg_gimn  = (SELECT AVG(ball) FROM Table_uch1 WHERE ush = 'Гимназия')

SET @diff = ABS(@avg_licey - @avg_gimn)
PRINT 'Разница средних баллов = ' + CAST(@diff AS VARCHAR(10))

-- 3) В таблице «Ученики» проверить на чётность количество строк
DECLARE @cnt INT
SELECT @cnt = COUNT(*) FROM Table_uch1

IF @cnt % 2 = 0
    PRINT 'Количество строк чётное: ' + CAST(@cnt AS VARCHAR(10))
ELSE
    PRINT 'Количество строк нечётное: ' + CAST(@cnt AS VARCHAR(10))

-- 4) Дано четырёхзначное число. Вывести сумму его цифр
DECLARE @num INT = 1234
DECLARE @sum_digits INT

SET @sum_digits = (@num / 1000) 
                + ((@num % 1000) / 100) 
                + ((@num % 100) / 10) 
                + (@num % 10)

PRINT 'Сумма цифр числа ' + CAST(@num AS VARCHAR(4)) 
      + ' = ' + CAST(@sum_digits AS VARCHAR(10))

-- 5) Даны случайные целые числа a, b и c. Найти наименьшее из них
DECLARE @a INT = CAST(RAND() * 100 AS INT),
        @b INT = CAST(RAND() * 100 AS INT),
        @c INT = CAST(RAND() * 100 AS INT)

DECLARE @min INT = @a

IF @b < @min SET @min = @b
IF @c < @min SET @min = @c

PRINT 'a = ' + CAST(@a AS VARCHAR(3)) 
    + ', b = ' + CAST(@b AS VARCHAR(3)) 
    + ', c = ' + CAST(@c AS VARCHAR(3))
PRINT 'Минимальное = ' + CAST(@min AS VARCHAR(3))

-- 6) Дано случайное целое число a. Проверить, делится ли оно на 11
DECLARE @a11 INT = CAST(RAND() * 1000 AS INT)

IF @a11 % 11 = 0
    PRINT CAST(@a11 AS VARCHAR(4)) + ' делится на 11'
ELSE
    PRINT CAST(@a11 AS VARCHAR(4)) + ' не делится на 11'

-- 7) Дано случайное целое число N (N < 1000).
--    Если оно является степенью числа 3, вывести «Да», иначе «Нет»
DECLARE @N3 INT = CAST(RAND() * 1000 AS INT)
DECLARE @temp3 INT = @N3

WHILE @temp3 % 3 = 0 AND @temp3 > 1
    SET @temp3 = @temp3 / 3

IF @temp3 = 1
    PRINT 'Да'
ELSE
    PRINT 'Нет'

-- 8) Даны случайные целые числа a и b. Найти НОК
DECLARE @a8 INT = CAST(RAND() * 100 AS INT),
        @b8 INT = CAST(RAND() * 100 AS INT)

DECLARE @x INT = @a8, @y INT = @b8, @tmp INT

WHILE @y != 0
BEGIN
    SET @tmp = @y
    SET @y = @x % @y
    SET @x = @tmp
END

DECLARE @gcd INT = @x
DECLARE @lcm INT = (@a8 * @b8) / @gcd

PRINT 'НОК(' + CAST(@a8 AS VARCHAR(4)) + ', ' 
      + CAST(@b8 AS VARCHAR(4)) + ') = ' + CAST(@lcm AS VARCHAR(10))

-- 9) Даны два целых числа A и B (A < B).
--    Найти сумму квадратов всех целых чисел от A до B включительно
DECLARE @A9 INT = 2, @B9 INT = 5
DECLARE @sum_sq INT = 0
DECLARE @i9 INT = @A9

WHILE @i9 <= @B9
BEGIN
    SET @sum_sq = @sum_sq + @i9 * @i9
    SET @i9 = @i9 + 1
END

PRINT 'Сумма квадратов = ' + CAST(@sum_sq AS VARCHAR(10))

-- 10) Найти первое натуральное число, которое при делении на 2, 3, 4, 5, 6
--     даёт остаток 1, но делится на 7
DECLARE @n10 INT = 1

WHILE 1 = 1
BEGIN
    IF (@n10 % 2 = 1) AND (@n10 % 3 = 1) 
       AND (@n10 % 4 = 1) AND (@n10 % 5 = 1) 
       AND (@n10 % 6 = 1) AND (@n10 % 7 = 0)
    BEGIN
        PRINT 'Искомое число: ' + CAST(@n10 AS VARCHAR(10))
        BREAK
    END
    SET @n10 = @n10 + 1
END

-- 11) Вывести свою фамилию на экран столько раз, сколько в ней букв
DECLARE @fam VARCHAR(50) = 'Иванов'
DECLARE @len INT = LEN(@fam)
DECLARE @i11 INT = 1

WHILE @i11 <= @len
BEGIN
    PRINT @fam
    SET @i11 = @i11 + 1
END