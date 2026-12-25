USE Ucheb_11
GO

SELECT LEN(Nazvanie) AS LengthOfN, COUNT(*) AS KolStran
FROM Tabl_Kontinent$
GROUP BY LEN(Nazvanie)
ORDER BY KolStran DESC
GO
