SELECT 
    кухня_код,
    [SL-MYA] AS Салат_Мясной,
    [SL-RYB] AS Салат_Рыбный,
    [SP-MYA] AS Суп_Мясной,
    [GR-MYA] AS Горячее_Мясное
FROM 
    (SELECT кухня_код, категория_код FROM Блюдо) AS SourceTable
PIVOT
    (COUNT(категория_код) FOR категория_код IN 
        ([SL-MYA], [SL-RYB], [SP-MYA], [GR-MYA])
    ) AS PivotTable
ORDER BY кухня_код;
GO

SELECT 
    кухня_код,
    Категория,
    Количество
FROM 
    (SELECT 
        кухня_код,
        [SL-MYA] AS Салат_Мясной,
        [SL-RYB] AS Салат_Рыбный,
        [SP-MYA] AS Суп_Мясной,
        [GR-MYA] AS Горячее_Мясное
    FROM 
        (SELECT кухня_код, категория_код FROM Блюдо) AS Src
    PIVOT
        (COUNT(категория_код) FOR категория_код IN 
            ([SL-MYA], [SL-RYB], [SP-MYA], [GR-MYA])
        ) AS Pvt
    ) AS PivotedTable
UNPIVOT
    (Количество FOR Категория IN 
        (Салат_Мясной, Салат_Рыбный, Суп_Мясной, Горячее_Мясное)
    ) AS UnpivotTable
ORDER BY кухня_код, Категория;
GO