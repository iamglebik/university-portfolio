-- 1) Список студентов, отсортированный по количеству символов в ФИО
SELECT FIO, LEN(FIO) AS Длина
FROM Student
ORDER BY LEN(FIO)

-- 2) Убрать лишние пробелы в ФИО
SELECT TRIM(FIO) AS ФИО, Data, spez, godpost
FROM Student

-- 3) Позиции «ов» в ФИО каждого студента
SELECT FIO, CHARINDEX('ов', FIO) AS Позиция_ов
FROM Student

-- 4) ФИО и последние две буквы специализации
SELECT FIO, RIGHT(spez, 2) AS Последние_2
FROM Student

-- 5) ФИО в формате «Фамилия И.О.»
SELECT 
    SUBSTRING(FIO, 1, CHARINDEX(' ', FIO) - 1) + ' ' +
    LEFT(SUBSTRING(FIO, CHARINDEX(' ', FIO) + 1, LEN(FIO)), 1) + '. ' +
    LEFT(SUBSTRING(FIO, CHARINDEX(' ', FIO, CHARINDEX(' ', FIO) + 1) + 1, LEN(FIO)), 1) + '.'
    AS ФИО_Инициалы
FROM Student

-- 6) Специализации в правильном и обратном виде, без дубликатов
SELECT DISTINCT 
    spez AS Спец_Прямой,
    REVERSE(spez) AS Спец_Обратный
FROM Student

-- 7) Фамилия в одной строке столько раз, сколько лет
DECLARE @fam VARCHAR(50) = 'Иванов'
DECLARE @age INT = 20

SELECT REPLICATE(@fam + ' ', @age) AS Фамилия_Повтор

-- 8) |sin²(π/2) − cos(3π/2)| с точностью 2 знака
SELECT ROUND(ABS(SQUARE(SIN(PI() / 2)) - COS(3 * PI() / 2)), 2) AS Результат

-- 9) Количество дней до конца семестра (до 30 июня текущего года)
SELECT DATEDIFF(DAY, GETDATE(), DATEFROMPARTS(YEAR(GETDATE()), 6, 30)) AS Дней_до_конца_семестра

-- 10) Количество месяцев от рождения
DECLARE @birth DATE = '2006-07-25'
SELECT DATEDIFF(MONTH, @birth, GETDATE()) AS Месяцев_от_рождения

-- 11) Специализации без повторений: «длинный» или «короткий»
SELECT DISTINCT 
    spez,
    IIF(LEN(spez) > 10, 'длинный', 'короткий') AS Длина_спец
FROM Student