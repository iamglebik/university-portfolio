SELECT ROUND(AVG(CAST(LEN(Nazvanie) AS FLOAT)), 2) AS Avg_Length
FROM [Tabl_Kontinent$]
WHERE Kontinent = 'Африка';