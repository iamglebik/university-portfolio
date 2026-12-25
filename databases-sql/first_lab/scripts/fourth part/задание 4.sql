SELECT SUM(KolNas) AS sum_KolNas
FROM [Tabl_Kontinent$]
WHERE Kontinent = 'Северная Америка'
   OR Kontinent = 'Южная Америка';
GO