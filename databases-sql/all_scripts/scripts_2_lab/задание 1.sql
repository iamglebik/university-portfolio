SELECT 
    S.Fio_stud, 
    K.NKaf AS Kafedra, 
    F.Nfak AS Fakultet
FROM Student S
INNER JOIN Spezialn P ON S.Nom_Spez_St = P.NSpez
INNER JOIN Kafedra K ON P.Shifr_Spez = K.ShifrKaf
INNER JOIN Fakultet F ON K.AbFaK_Kaf = F.ABfak
WHERE F.ABfak = 'ИТ';