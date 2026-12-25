SELECT 
    ush,
    [Математика],
    [Физика],
    [Химия]
FROM 
    (
        SELECT 
            ush, 
            predmet, 
            fio
        FROM 
            Table_uch
    ) AS SOURCE_TABLE
PIVOT 
    (
        COUNT(fio)
        FOR predmet IN ([Математика], [Физика], [Химия])
    ) AS PIVOT_TABLE;