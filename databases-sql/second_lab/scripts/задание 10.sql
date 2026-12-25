SELECT 
    S.FIO, 
    COUNT(O.data) AS Количество_экзаменов
FROM Ozenka O
INNER JOIN Sotrudnik S ON O.Tab_Nom = S.TabNom
GROUP BY S.FIO
HAVING COUNT(O.data) > 3;