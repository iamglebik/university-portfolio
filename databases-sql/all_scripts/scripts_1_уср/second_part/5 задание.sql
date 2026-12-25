SELECT 
    predmet,
    [лицей],
    [гимназия]
FROM 
    (
        SELECT 
            predmet, 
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