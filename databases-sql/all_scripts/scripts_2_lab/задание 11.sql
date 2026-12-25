SELECT 
    S.Fio_stud
FROM Student S
WHERE NOT EXISTS (
    SELECT 1 
    FROM Ozenka O 
    WHERE O.ReGNom = S.Reg_Nom AND O.data = '2022-06-05'
);