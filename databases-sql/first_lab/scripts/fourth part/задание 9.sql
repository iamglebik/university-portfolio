SELECT Kontinent,
       COUNT(Nazvanie) AS Kol_Stran
FROM [Tabl_Kontinent$]
GROUP BY Kontinent
ORDER BY Kol_Stran DESC;
GO