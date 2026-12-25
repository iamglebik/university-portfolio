USE Ucheb_11
GO

SELECT Kontinent, COUNT(Nazvanie) AS Kol_Stran
FROM Tabl_Kontinent$
WHERE KolNas > 100000000
GROUP BY Kontinent
ORDER BY Kol_Stran
GO
