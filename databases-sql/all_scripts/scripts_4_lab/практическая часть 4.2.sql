-- 1) Вывести ФИО студентов и длину ФИО
SELECT FIO, LEN(FIO) AS Количество_символов
FROM Student

-- 2) Вывести список студентов, убрать лишние пробелы в ФИО
SELECT TRIM(FIO) AS ФИО, Data, spez, godpost
FROM Student

-- 3) Найти позиции буквы «о» в ФИО каждого студента
SELECT FIO, CHARINDEX('о', FIO) AS Позиция_о
FROM Student

-- 4) Вывести ФИО и первые три буквы специализации
SELECT FIO, LEFT(spez, 3) AS Спец_3
FROM Student

-- 5) Заменить специализацию «математика» на «прикладная математика»
SELECT FIO, Data,
       REPLACE(spez, 'математика', 'прикладная математика') AS Спец,
       godpost
FROM Student

-- 6) Вывести специализацию на верхнем регистре
SELECT FIO, Data, UPPER(spez) AS Спец, godpost
FROM Student

-- 7) Вывести ФИО в правильном и обратном виде
SELECT FIO, REVERSE(FIO) AS ФИО_Обр
FROM Student

-- 8) Вывести каждую специализацию 4 раза в одной строке, убрать дубликаты
SELECT DISTINCT REPLICATE(spez, 4) AS Спец_4
FROM Student

-- 9) Абсолютное значение тригонометрических функций на точке π
SELECT 
    ABS(COS(PI())) AS Косинус_Пи,
    ABS(SIN(PI())) AS Синус_Пи,
    ABS(TAN(PI())) AS Тангенс_Пи,
    ABS(COT(PI())) AS Котангенс_Пи

-- 10) Округлить 123.456 с точностью от 3 до -3
SELECT 
    ROUND(123.456, 3)  AS Окр3,
    ROUND(123.456, 2)  AS Окр2,
    ROUND(123.456, 1)  AS Окр1,
    ROUND(123.456, 0)  AS Окр0,
    ROUND(123.456, -1) AS Окр_1,
    ROUND(123.456, -2) AS Окр_2,
    ROUND(123.456, -3) AS Окр_3

-- 11) Наименьшее целое ≥ 123.456 и наибольшее целое ≤ 123.456
SELECT 
    CEILING(123.456) AS Больше,
    FLOOR(123.456)   AS Меньше

-- 12) Квадратный корень, квадрат и куб числа 25
SELECT 
    SQRT(25)      AS Корень,
    SQUARE(25)    AS Квадрат,
    POWER(25, 3)  AS Куб

-- 13) Текущая дата и время
SELECT GETDATE() AS Сейчас

-- 14) День, месяц, год, час, минута, секунда, квартал, неделя,
--     день года, день недели для текущей даты
SELECT 
    DAY(GETDATE())                     AS День,
    MONTH(GETDATE())                   AS Месяц,
    YEAR(GETDATE())                    AS Год,
    DATEPART(HOUR, GETDATE())          AS Час,
    DATEPART(MINUTE, GETDATE())        AS Минута,
    DATEPART(SECOND, GETDATE())        AS Секунда,
    DATEPART(QUARTER, GETDATE())       AS Квартал,
    DATEPART(WEEK, GETDATE())          AS Неделя,
    DATEPART(DAYOFYEAR, GETDATE())     AS День_года,
    DATEPART(WEEKDAY, GETDATE())       AS День_недели

-- 15) Дата 100 дней назад от текущей
SELECT DATEADD(DAY, -100, GETDATE()) AS День_100_Назад

-- 16) Иванов И.И. родился 8 июля 1895, умер 12 апреля 1971.
--     Количество прожитых дней
SELECT DATEDIFF(DAY, '18950708', '19710412') AS Количество_прожитых_дней

-- 17) ФИО и время года рождения каждого студента
SELECT 
    FIO,
    CASE MONTH(Data)
        WHEN 3  THEN 'Весна'
        WHEN 4  THEN 'Весна'
        WHEN 5  THEN 'Весна'
        WHEN 6  THEN 'Лето'
        WHEN 7  THEN 'Лето'
        WHEN 8  THEN 'Лето'
        WHEN 9  THEN 'Осень'
        WHEN 10 THEN 'Осень'
        WHEN 11 THEN 'Осень'
        ELSE 'Зима'
    END AS Время_года
FROM Student

-- 18) «Молодой» или «старше» при поступлении
SELECT 
    FIO, Data, spez, godpost,
    IIF(godpost - YEAR(Data) <= 18, 'Молодой', 'старше') AS Возраст_при_поступлении
FROM Student

-- 19) Вывести ФИО, дату рождения и знак зодиака каждого студента
SELECT 
    FIO,
    Data,
    CASE 
        WHEN (MONTH(Data) = 1  AND DAY(Data) >= 20) OR (MONTH(Data) = 2  AND DAY(Data) <= 18) THEN 'Водолей'
        WHEN (MONTH(Data) = 2  AND DAY(Data) >= 19) OR (MONTH(Data) = 3  AND DAY(Data) <= 20) THEN 'Рыбы'
        WHEN (MONTH(Data) = 3  AND DAY(Data) >= 21) OR (MONTH(Data) = 4  AND DAY(Data) <= 19) THEN 'Овен'
        WHEN (MONTH(Data) = 4  AND DAY(Data) >= 20) OR (MONTH(Data) = 5  AND DAY(Data) <= 20) THEN 'Телец'
        WHEN (MONTH(Data) = 5  AND DAY(Data) >= 21) OR (MONTH(Data) = 6  AND DAY(Data) <= 20) THEN 'Близнецы'
        WHEN (MONTH(Data) = 6  AND DAY(Data) >= 21) OR (MONTH(Data) = 7  AND DAY(Data) <= 22) THEN 'Рак'
        WHEN (MONTH(Data) = 7  AND DAY(Data) >= 23) OR (MONTH(Data) = 8  AND DAY(Data) <= 22) THEN 'Лев'
        WHEN (MONTH(Data) = 8  AND DAY(Data) >= 23) OR (MONTH(Data) = 9  AND DAY(Data) <= 22) THEN 'Дева'
        WHEN (MONTH(Data) = 9  AND DAY(Data) >= 23) OR (MONTH(Data) = 10 AND DAY(Data) <= 22) THEN 'Весы'
        WHEN (MONTH(Data) = 10 AND DAY(Data) >= 23) OR (MONTH(Data) = 11 AND DAY(Data) <= 21) THEN 'Скорпион'
        WHEN (MONTH(Data) = 11 AND DAY(Data) >= 22) OR (MONTH(Data) = 12 AND DAY(Data) <= 21) THEN 'Стрелец'
        ELSE 'Козерог'
    END AS Знак_зодиака
FROM Student