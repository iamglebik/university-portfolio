SELECT 
    S.FIO, 
    S.Zarplata, 
    P.Stepen
FROM Sotrudnik S
INNER JOIN ZavKaf Z ON S.TabNom = Z.TabNom_K
INNER JOIN Prepodavatel P ON S.TabNom = P.TabNom_Pr;