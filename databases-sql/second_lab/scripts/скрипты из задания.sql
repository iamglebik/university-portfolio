USE vuz;
GO

-- Задание 1. Неявное соединение
SELECT 
    F.Nfak AS Fakultet, 
    K.NKaf AS Kafedra 
FROM Fakultet F, Kafedra K 
WHERE F.ABfak = K.AbFaK_Kaf
ORDER BY Fakultet, Kafedra;

-- Задание 2. Явное соединение (INNER JOIN)
SELECT 
    F.Nfak AS Fakultet, 
    K.NKaf AS Kafedra
FROM Fakultet F
INNER JOIN Kafedra K ON F.ABfak = K.AbFaK_Kaf
ORDER BY Fakultet, Kafedra;

-- Задание 3. Левое внешнее соединение 
-- (LEFT OUTER JOIN)
SELECT 
    F.Nfak AS Fakultet, 
    K.NKaf AS Kafedra
FROM Fakultet F
LEFT OUTER JOIN Kafedra K ON 
F.ABfak = K.AbFaK_Kaf
ORDER BY Fakultet, Kafedra;

-- Задание 4. Соединение трех таблиц
SELECT 
    S.Fio_stud, 
    P.NaprSpez, 
    K.NKaf AS Kafedra
FROM Student S
INNER JOIN Spezialn P 
ON S.Nom_Spez_St = P.NSpez
INNER JOIN Kafedra K 
ON P.Shifr_Spez = K.ShifrKaf;

-- Задание 5. Соединение таблицы с самой собой (Self Join)
SELECT 
    S.FIO, 
    S.Dolgn, 
    S.Zarplata, 
    P.FIO AS Руководитель
FROM Sotrudnik S
INNER JOIN Sotrudnik P 
ON S.TabNom_ruk = P.TabNom;

-- Задание 6. Студенты, сдавшие хотя бы 
-- один экзамен
SELECT 
    S.Fio_stud
FROM Student S
INNER JOIN Ozenka O ON S.Reg_Nom = O.ReGNom
GROUP BY S.Fio_stud;

-- Задание 7. Количество экзаменов и 
-- средний балл
SELECT 
    S.Fio_stud, 
    COUNT(O.Ozenk_a) AS [Количество экзаменов], 
    AVG(O.Ozenk_a) AS [Средний балл]
FROM Student S
INNER JOIN Ozenka O ON S.Reg_Nom = O.ReGNom
GROUP BY S.Fio_stud;

-- Задание 8. Заведующие кафедрами, их зарплаты 
-- и стаж
SELECT 
    S.FIO, 
    S.Zarplata, 
    Z.St_K
FROM Sotrudnik S
INNER JOIN ZavKaf Z ON S.TabNom = Z.TabNom_K;

-- Задание 9. Кандидаты и доктора физ-мат наук
SELECT 
    S.FIO, 
    P.Stepen
FROM Sotrudnik S
INNER JOIN Prepodavatel P 
ON S.TabNom = P.TabNom_Pr
WHERE P.Stepen IN ('к.ф.-м.н.', 'д.ф.-м.н.');

-- Задание 10. Дисциплина, преподаватель, 
-- дата и место экзамена (в хронологическом порядке)
SELECT DISTINCT
    PR.Predmet AS Дисциплина, 
    S.FIO, 
    S.Dolgn, 
    P.Stepen, 
    O.data, 
    O.Auditoria
FROM Ozenka O
INNER JOIN Predmet PR ON O.Kod = PR.Kod
INNER JOIN Sotrudnik S ON O.Tab_Nom = S.TabNom
INNER JOIN Prepodavatel P ON O.Tab_Nom = P.TabNom_Pr
ORDER BY O.data;

-- Задание 11. Преподаватели и количество их экзаменов
SELECT 
    S.FIO, 
    COUNT(O.data) AS [Количество экзаменов]
FROM Ozenka O
INNER JOIN Sotrudnik S ON O.Tab_Nom = S.TabNom
GROUP BY S.FIO;

-- Задание 12. Студенты, не сдавшие ни одного экзамена
SELECT 
    S.Fio_stud
FROM Student S
LEFT OUTER JOIN Ozenka O ON S.Reg_Nom = O.ReGNom
WHERE O.ReGNom IS NULL;
GO