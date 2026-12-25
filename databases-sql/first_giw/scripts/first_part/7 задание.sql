USE Ucheb_11
GO

SELECT CASE GROUPING_ID(predmet, ush)
WHEN 1 THEN 'Итого по предметам'
WHEN 3 THEN 'Итого'
END AS Итого
,ISNULL(predmet, '') AS predmet
,ISNULL(ush, '') AS ush
,COUNT(fio) AS kol
FROM Table_uch
GROUP BY ROLLUP(predmet, ush)
GO