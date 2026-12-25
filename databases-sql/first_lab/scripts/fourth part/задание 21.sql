USE Ucheb_11
GO

SELECT COUNT(Distinct Kontinent)
FROM Tabl_Kontinent$
WHERE LEFT(Nazvanie, 1) = 'Р'
GO