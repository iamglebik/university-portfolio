SELECT Kontinent
FROM [Tabl_Kontinent$]
GROUP BY Kontinent
HAVING AVG(CAST(KolNas AS FLOAT) / PL) > 100;
GO