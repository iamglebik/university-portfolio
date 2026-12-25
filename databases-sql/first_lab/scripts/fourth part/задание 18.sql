USE Ucheb_11
GO

SELECT MAX(KolNas)
FROM Tabl_Kontinent$
WHERE Kontinent = 'Северная Америка' OR Kontinent = 'Южная Америка'
GO