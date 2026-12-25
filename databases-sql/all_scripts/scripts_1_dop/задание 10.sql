SELECT 
    кухня_код,
    COUNT(*) AS Количество_блюд
FROM Блюдо
GROUP BY кухня_код
HAVING COUNT(*) > 1
ORDER BY Количество_блюд DESC;
GO

SELECT 
    категория_код,
    AVG(цена) AS Средняя_цена
FROM Блюдо
GROUP BY категория_код
HAVING AVG(цена) > 25
ORDER BY Средняя_цена DESC;
GO