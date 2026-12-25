USE Ucheb_11
GO

SELECT COALESCE(predmet, 'ИТОГО') AS predmet, COALESCE(ush, 'Итого') AS ush, COUNT(fio) as kol
FROM Table_uch
GROUP BY ROLLUP(predmet, ush)
GO