SELECT 
    S.TabNom, 
    S.FIO, 
    P.TabNom AS TabNom_Ruk, 
    CASE 
        WHEN S.TabNom = S.TabNom_ruk THEN NULL 
        ELSE P.FIO 
    END AS Руководитель
FROM Sotrudnik S
LEFT OUTER JOIN Sotrudnik P ON S.TabNom_ruk = P.TabNom;