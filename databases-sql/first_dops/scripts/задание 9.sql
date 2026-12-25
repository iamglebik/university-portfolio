SELECT 
    кухня_код,
    COUNT(*) AS Количество_блюд
FROM Блюдо
GROUP BY кухня_код
ORDER BY Количество_блюд DESC;
GO
SELECT 
    категория_код,
    AVG(цена) AS Средняя_цена,
    COUNT(*) AS Количество
FROM Блюдо
GROUP BY категория_код
ORDER BY Средняя_цена DESC;
GO