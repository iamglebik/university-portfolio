SELECT 
    S.FIO, 
    S.Zarplata, 
    I.Spez
FROM Sotrudnik S
INNER JOIN Ingener I ON S.TabNom = I.TabNom_IN
WHERE S.Zarplata < 2000;