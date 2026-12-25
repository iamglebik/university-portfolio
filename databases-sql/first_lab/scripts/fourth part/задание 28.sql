SELECT Kontinent,
       AVG(CAST(KolNas AS FLOAT) / PL) AS Plotn
FROM [Tabl_Kontinent$]
WHERE KolNas > 1000000
GROUP BY Kontinent
HAVING AVG(CAST(KolNas AS FLOAT) / PL) > 30
ORDER BY Plotn DESC;