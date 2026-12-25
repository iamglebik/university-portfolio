USE Ucheb_11
GO

SELECT * FROM test_table_pivot

SELECT 
    fio,
    [2011],
    [2012],
    [2013],
    [2014],
    [2015]
FROM 
    test_table_pivot
PIVOT 
    (
        SUM(summa)
        FOR god IN ([2011], [2012], [2013], [2014], [2015])
    ) AS test_pivot;