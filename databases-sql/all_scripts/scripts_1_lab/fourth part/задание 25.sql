SELECT Kontinent,
       FLOOR(SUM(KolNas) * 1.1) AS Prognoz_Nas
FROM [Tabl_Kontinent$]
GROUP BY Kontinent;