SELECT Kontinent
FROM [Tabl_Kontinent$]
GROUP BY Kontinent
HAVING MAX(PL) <= 10000 * CAST(MIN(PL) AS BIGINT);