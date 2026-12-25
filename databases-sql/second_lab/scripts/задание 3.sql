SELECT 
    S.Fio_stud, 
    COUNT(O.Ozenk_a) AS Количество_экзаменов
FROM Student S
INNER JOIN Ozenka O ON S.Reg_Nom = O.ReGNom
GROUP BY S.Fio_stud
HAVING COUNT(O.Ozenk_a) >= 2;