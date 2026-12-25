USE Ucheb_11
GO

SELECT predmet, ush, COUNT(fio) as kol
FROM Table_uch
GROUP BY predmet, ush WITH ROLLUP
GO