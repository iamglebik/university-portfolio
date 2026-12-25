SELECT 
    кухня_код,
    категория_код,
    COUNT(*) AS Количество,
    SUM(цена) AS Сумма
FROM Блюдо
GROUP BY ROLLUP (кухня_код, категория_код)
ORDER BY кухня_код, категория_код;
GO

SELECT 
    кухня_код,
    категория_код,
    COUNT(*) AS Количество
FROM Блюдо
GROUP BY CUBE (кухня_код, категория_код)
ORDER BY кухня_код, категория_код;
GO

SELECT 
    кухня_код,
    COUNT(*) AS Количество
FROM Блюдо
GROUP BY GROUPING SETS ((кухня_код), ())
ORDER BY кухня_код;
GO

SELECT 
    код_блюда,
    название,
    кухня_код,
    цена,
    ROW_NUMBER() OVER (PARTITION BY кухня_код ORDER BY цена DESC) AS Рейтинг
FROM Блюдо
ORDER BY кухня_код, Рейтинг;
GO