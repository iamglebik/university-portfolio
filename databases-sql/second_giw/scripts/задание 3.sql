USE Ucheb_11;
GO

SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = 'Европа' 
  AND CAST(KolNas AS FLOAT) / PL > 400

UNION

SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = 'Азия' 
  AND CAST(KolNas AS FLOAT) / PL > 300

UNION

SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = 'Африка' 
  AND CAST(KolNas AS FLOAT) / PL > 200

ORDER BY Kontinent;