-- 1
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent,
ROUND(CAST(PL AS FLOAT) * 100 / (SELECT SUM(PL) FROM Tabl_Kontinent$), 3) AS Процент
FROM Tabl_Kontinent$
ORDER BY Процент DESC;

-- 2
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE CAST(KolNas AS FLOAT) / PL > (SELECT AVG(CAST(KolNas AS FLOAT) / PL) FROM Tabl_Kontinent$);

-- 3
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM (SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = 'Европа') A
WHERE KolNas < 5000000;

-- 4
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent,
ROUND(CAST(PL AS FLOAT) * 100 / (SELECT SUM(PL) FROM Tabl_Kontinent$ B WHERE A.Kontinent = B.Kontinent), 3) AS Процент
FROM Tabl_Kontinent$ A
ORDER BY Процент DESC;

-- 5
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$ A
WHERE PL > (SELECT AVG(PL) FROM Tabl_Kontinent$ B WHERE B.Kontinent = A.Kontinent);

-- 6
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent IN (SELECT Kontinent FROM Tabl_Kontinent$
GROUP BY Kontinent
HAVING AVG(CAST(KolNas AS FLOAT) / PL) > (SELECT AVG(CAST(KolNas AS FLOAT) / PL) FROM Tabl_Kontinent$));

-- 7
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = 'Южная Америка'
AND KolNas > ALL (SELECT KolNas FROM Tabl_Kontinent$ WHERE Kontinent = 'Африка');

-- 8
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = 'Африка'
AND KolNas > ANY (SELECT KolNas FROM Tabl_Kontinent$ WHERE Kontinent = 'Южная Америка');

-- 9
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = 'Африка'
AND EXISTS (SELECT * FROM Tabl_Kontinent$
WHERE Kontinent = 'Африка' AND PL > 2000000);

-- 10
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE Kontinent = (SELECT Kontinent FROM Tabl_Kontinent$ WHERE Nazvanie = 'Белоруссия');

-- 11
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE KolNas <= (SELECT KolNas FROM Tabl_Kontinent$ WHERE Nazvanie = 'Белоруссия');

-- 12
SELECT Nazvanie, Stolica, PL, KolNas, Kontinent
FROM Tabl_Kontinent$
WHERE KolNas = (SELECT MAX(Мин_KolNas) FROM
(SELECT MIN(KolNas) AS Мин_KolNas FROM Tabl_Kontinent$
WHERE PL = (SELECT MIN(PL) FROM Tabl_Kontinent$ B WHERE B.Kontinent = Tabl_Kontinent$.Kontinent)
GROUP BY Kontinent) A);