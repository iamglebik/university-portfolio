SELECT 
    S.Fio_stud, 
    O.Auditoria
FROM Student S
INNER JOIN Ozenka O ON S.Reg_Nom = O.ReGNom
WHERE O.Auditoria = 'r505';