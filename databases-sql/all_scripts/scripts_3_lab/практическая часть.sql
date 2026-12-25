-- 1
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent,
ROUND(CAST(KolNas AS FLOAT) * 100 / (SELECT SUM(KolNas) FROM Tabl_Kontinent$), 3) AS Процент
FROM Tabl_Kontinent$
ORDER BY Процент DESC;

-- 2
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE KolNas > (SELECT AVG(KolNas) FROM Tabl_Kontinent$);

-- 3
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM (SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Nazvanie = 'Африка') A
WHERE KolNas > 50000000;

-- 4
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent,
ROUND(CAST(KolNas AS FLOAT) * 100 / (SELECT SUM(KolNas) FROM Tabl_Kontinent$ B WHERE A.Kontinent = B.Kontinent), 3) AS Процент
FROM Tabl_Kontinent$ A
ORDER BY Процент DESC;

-- 5
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$ A
WHERE KolNas > (SELECT AVG(KolNas) FROM Tabl_Kontinent$ B WHERE B.Kontinent = A.Kontinent);

-- 6
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent IN (SELECT Kontinent FROM Tabl_Kontinent$
GROUP BY Kontinent
HAVING AVG(KolNas) > (SELECT AVG(KolNas) FROM Tabl_Kontinent$));

-- 7
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = 'Азия'
AND KolNas > ALL (SELECT KolNas FROM Tabl_Kontinent$ WHERE Kontinent = 'Европа');

-- 8
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = 'Европа'
AND KolNas > ANY (SELECT KolNas FROM Tabl_Kontinent$ WHERE Kontinent = 'Южная Америка');

-- 9
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = 'Африка'
AND EXISTS (SELECT * FROM Tabl_Kontinent$
WHERE Kontinent = 'Африка' AND KolNas > 100000000);

-- 10
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = (SELECT Kontinent FROM Tabl_Kontinent$ WHERE Nazvanie = 'Ангола');

-- 11
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE KolNas != (SELECT KolNas FROM Tabl_Kontinent$ WHERE Nazvanie = 'Ангола');

-- 12
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE KolNas = (SELECT MAX(Мин_Nas) FROM
(SELECT MIN(KolNas) AS Мин_Nas FROM Tabl_Kontinent$ GROUP BY Kontinent) A);