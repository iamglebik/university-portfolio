SELECT 
    S.FIO, 
    S.Dolgn, 
    P.Zvanie
FROM Sotrudnik S
INNER JOIN Prepodavatel P ON S.TabNom = P.TabNom_Pr
WHERE P.Zvanie = 'профессор';