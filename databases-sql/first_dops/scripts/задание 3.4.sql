SELECT DISTINCT 
    категория_код,
    цена,
    цена * 0.9 AS цена_со_скидкой
FROM Блюдо
ORDER BY категория_код;
GO