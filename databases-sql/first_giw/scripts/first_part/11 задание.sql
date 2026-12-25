USE Ucheb_11
GO

SELECT 
ISNULL(ush, 'Общий итог') AS ush, 
ISNULL(predmet, 'Итого по школе') AS predmet, 
COUNT(fio) AS kol
FROM Table_uch
GROUP BY ROLLUP(ush, predmet)