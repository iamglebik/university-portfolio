USE Ucheb_11
GO

SELECT IIF(GROUPING(predmet)=1, 'ИТОГО', predmet) AS predmet
, IIF(GROUPING(ush)=1, 'Итого', ush) AS ush
, COUNT(fio) as kol
FROM Table_uch
GROUP BY CUBE (predmet, ush)
GO