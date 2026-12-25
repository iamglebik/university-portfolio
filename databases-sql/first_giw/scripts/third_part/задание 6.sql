SELECT 
    otdel,
    god,
    SUM(summa) AS itog
FROM 
    test_table_3
GROUP BY 
    GROUPING SETS(otdel, god)
ORDER BY 
    otdel, god;