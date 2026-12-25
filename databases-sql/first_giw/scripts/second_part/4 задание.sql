SELECT 
    'Средний балл' AS [Средний балл по школам],
    [лицей],
    [гимназия]
FROM 
    (
        SELECT 
            ush, 
            ball
        FROM 
            Table_uch
    ) AS SOURCE_TABLE
PIVOT 
    (
        AVG(ball)
        FOR ush IN ([лицей], [гимназия])
    ) AS PIVOT_TABLE;