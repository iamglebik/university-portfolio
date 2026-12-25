SELECT 
    S.Fio_stud, 
    COUNT(O.Ozenk_a) AS Количество_экзаменов, 
    AVG(O.Ozenk_a) AS Средний_балл
FROM Student S
INNER JOIN Ozenka O ON S.Reg_Nom = O.ReGNom
GROUP BY S.Fio_stud
HAVING AVG(O.Ozenk_a) >= 4;