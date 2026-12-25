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
WHERE O.data BETWEEN '2022-06-05' AND '2022-06-10'
ORDER BY O.data;