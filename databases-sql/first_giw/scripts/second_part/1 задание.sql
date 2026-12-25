USE Ucheb_11
GO

SELECT 
    'Количество' AS [Количество учеников по предметам],
    [Математика],
    [Физика],
    [Химия]
FROM 
    (
        SELECT 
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