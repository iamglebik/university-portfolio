SELECT
    код_блюда,
    название,
    цена
FROM Блюдо
ORDER BY цена DESC
OFFSET 3 ROWS FETCH NEXT 4 ROWS ONLY
GO