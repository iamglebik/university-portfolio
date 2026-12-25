SELECT Kontinent
FROM [Tabl_Kontinent$]
GROUP BY Kontinent
HAVING MAX(KolNas) <= 1000 * CAST(MIN(KolNas) AS BIGINT);
GO