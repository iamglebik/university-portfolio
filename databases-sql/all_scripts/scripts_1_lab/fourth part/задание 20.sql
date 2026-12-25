USE Ucheb_11
GO

SELECT COUNT(Nazvanie)
FROM Tabl_Kontinent$
WHERE RIGHT(Nazvanie, 2) = 'ан' AND RIGHT(Nazvanie, 4) != 'стан'
GO