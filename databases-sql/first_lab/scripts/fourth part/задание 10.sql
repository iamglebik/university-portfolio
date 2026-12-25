SELECT LEFT(Nazvanie, 1) AS PerV_BV,
       COUNT(Nazvanie) AS Kol_Stran
FROM [Tabl_Kontinent$]
GROUP BY LEFT(Nazvanie, 1)
ORDER BY PerV_BV;
GO